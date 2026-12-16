package br.edu.biblioteca.application.servico;

import br.edu.biblioteca.application.porta.entrada.DadosMembro;
import br.edu.biblioteca.application.porta.entrada.GerenciarMembros;
import br.edu.biblioteca.application.porta.saida.EmprestimoRepositorio;
import br.edu.biblioteca.application.porta.saida.MembroRepositorio;
import br.edu.biblioteca.domain.excecao.ConflitoException;
import br.edu.biblioteca.domain.excecao.RecursoNaoEncontradoException;
import br.edu.biblioteca.domain.membro.Membro;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.util.List;

@ApplicationScoped
@Transactional
public class ServicoMembro implements GerenciarMembros {

    private final MembroRepositorio membros;
    private final EmprestimoRepositorio emprestimos;

    @Inject
    public ServicoMembro(MembroRepositorio membros, EmprestimoRepositorio emprestimos) {
        this.membros = membros;
        this.emprestimos = emprestimos;
    }

    @Override
    public Membro criar(DadosMembro dados) {
        Membro novo = Membro.novo(dados.nome(), dados.email());
        garantirEmailDisponivel(novo.getEmail(), null);
        return membros.salvar(novo);
    }

    @Override
    public List<Membro> listar() {
        return membros.listar();
    }

    @Override
    public Membro buscar(Long id) {
        return membros.buscarPorId(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Membro " + id + " não encontrado"));
    }

    @Override
    public Membro atualizar(Long id, DadosMembro dados) {
        Membro atualizado = buscar(id).atualizarDados(dados.nome(), dados.email());
        garantirEmailDisponivel(atualizado.getEmail(), id);
        return membros.salvar(atualizado);
    }

    @Override
    public void excluir(Long id) {
        buscar(id);
        if (emprestimos.contarAtivosPorMembro(id) > 0) {
            throw new ConflitoException("Membro possui empréstimo ativo e não pode ser excluído");
        }
        membros.excluir(id);
    }

    private void garantirEmailDisponivel(String email, Long idAtual) {
        membros.buscarPorEmail(email)
                .filter(outro -> !outro.getId().equals(idAtual))
                .ifPresent(outro -> {
                    throw new ConflitoException("E-mail " + email + " já cadastrado");
                });
    }
}
