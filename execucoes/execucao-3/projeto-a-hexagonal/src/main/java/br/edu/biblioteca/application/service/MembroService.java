package br.edu.biblioteca.application.service;

import br.edu.biblioteca.application.port.in.GerenciarMembrosUseCase;
import br.edu.biblioteca.application.port.out.EmprestimoRepositorio;
import br.edu.biblioteca.application.port.out.MembroRepositorio;
import br.edu.biblioteca.domain.exception.ConflitoException;
import br.edu.biblioteca.domain.exception.RecursoNaoEncontradoException;
import br.edu.biblioteca.domain.model.Membro;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

import java.util.List;

@ApplicationScoped
public class MembroService implements GerenciarMembrosUseCase {

    private final MembroRepositorio membros;
    private final EmprestimoRepositorio emprestimos;

    public MembroService(MembroRepositorio membros, EmprestimoRepositorio emprestimos) {
        this.membros = membros;
        this.emprestimos = emprestimos;
    }

    @Override
    @Transactional
    public Membro cadastrar(DadosMembro dados) {
        garantirEmailDisponivel(dados.email(), null);
        return membros.salvar(Membro.novo(dados.nome(), dados.email()));
    }

    @Override
    @Transactional
    public List<Membro> listar() {
        return membros.listar();
    }

    @Override
    @Transactional
    public Membro buscar(Long id) {
        return carregar(id);
    }

    @Override
    @Transactional
    public Membro atualizar(Long id, DadosMembro dados) {
        Membro membro = carregar(id);
        garantirEmailDisponivel(dados.email(), id);
        membro.atualizar(dados.nome(), dados.email());
        return membros.salvar(membro);
    }

    @Override
    @Transactional
    public void excluir(Long id) {
        Membro membro = carregar(id);
        boolean temEmprestimoAtivo = emprestimos.listarPorMembro(membro.getId()).stream()
                .anyMatch(e -> e.estaAtivo());
        if (temEmprestimoAtivo) {
            throw new ConflitoException("O membro possui empréstimo ativo e não pode ser excluído");
        }
        membros.excluir(membro.getId());
    }

    private Membro carregar(Long id) {
        return membros.buscarPorId(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Membro", id));
    }

    private void garantirEmailDisponivel(String email, Long idIgnorado) {
        if (email != null && membros.existeEmailEmOutroMembro(email.strip(), idIgnorado)) {
            throw new ConflitoException("Já existe um membro com o e-mail " + email);
        }
    }
}
