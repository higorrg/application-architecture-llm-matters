package br.edu.biblioteca.application.service;

import br.edu.biblioteca.application.port.in.DadosMembro;
import br.edu.biblioteca.application.port.in.GerenciarMembrosUseCase;
import br.edu.biblioteca.application.port.out.EmprestimoRepositorio;
import br.edu.biblioteca.application.port.out.MembroRepositorio;
import br.edu.biblioteca.domain.ErroNegocio;
import br.edu.biblioteca.domain.Membro;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.util.List;

@ApplicationScoped
public class MembroService implements GerenciarMembrosUseCase {

    private final MembroRepositorio membros;
    private final EmprestimoRepositorio emprestimos;

    @Inject
    public MembroService(MembroRepositorio membros, EmprestimoRepositorio emprestimos) {
        this.membros = membros;
        this.emprestimos = emprestimos;
    }

    @Override
    @Transactional
    public Membro criar(DadosMembro dados) {
        Membro.validarDados(dados.nome(), dados.email());
        if (membros.buscarPorEmail(dados.email()).isPresent()) {
            throw ErroNegocio.conflito("e-mail duplicado");
        }
        return membros.salvar(Membro.novo(dados.nome(), dados.email()));
    }

    @Override
    public List<Membro> listar() {
        return membros.listarTodos();
    }

    @Override
    public Membro buscar(Long id) {
        return buscarOuFalhar(id);
    }

    @Override
    @Transactional
    public Membro atualizar(Long id, DadosMembro dados) {
        Membro membro = buscarOuFalhar(id);
        Membro.validarDados(dados.nome(), dados.email());
        boolean emailDeOutroMembro = membros.buscarPorEmail(dados.email())
                .filter(outro -> !outro.getId().equals(id))
                .isPresent();
        if (emailDeOutroMembro) {
            throw ErroNegocio.conflito("e-mail duplicado");
        }
        membro.alterar(dados.nome(), dados.email());
        return membros.salvar(membro);
    }

    @Override
    @Transactional
    public void excluir(Long id) {
        buscarOuFalhar(id);
        if (!emprestimos.listarAtivosPorMembro(id).isEmpty()) {
            throw ErroNegocio.conflito("membro possui empréstimo ativo");
        }
        membros.excluir(id);
    }

    private Membro buscarOuFalhar(Long id) {
        return membros.buscarPorId(id)
                .orElseThrow(() -> ErroNegocio.naoEncontrado("membro não encontrado"));
    }
}
