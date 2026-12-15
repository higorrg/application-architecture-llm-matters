package br.edu.biblioteca.application.service;

import br.edu.biblioteca.application.port.in.GerenciarEmprestimosUseCase;
import br.edu.biblioteca.application.port.out.EmprestimoRepositorio;
import br.edu.biblioteca.application.port.out.LivroRepositorio;
import br.edu.biblioteca.application.port.out.MembroRepositorio;
import br.edu.biblioteca.application.port.out.Relogio;
import br.edu.biblioteca.domain.ErroNegocio;
import br.edu.biblioteca.domain.Emprestimo;
import br.edu.biblioteca.domain.Livro;
import br.edu.biblioteca.domain.Membro;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@ApplicationScoped
public class EmprestimoService implements GerenciarEmprestimosUseCase {

    private final LivroRepositorio livros;
    private final MembroRepositorio membros;
    private final EmprestimoRepositorio emprestimos;
    private final Relogio relogio;

    @Inject
    public EmprestimoService(LivroRepositorio livros, MembroRepositorio membros,
                             EmprestimoRepositorio emprestimos, Relogio relogio) {
        this.livros = livros;
        this.membros = membros;
        this.emprestimos = emprestimos;
        this.relogio = relogio;
    }

    @Override
    @Transactional
    public Emprestimo emprestar(Long livroId, Long membroId) {
        if (livroId == null || membroId == null) {
            throw ErroNegocio.invalido("dados inválidos");
        }
        Livro livro = livros.buscarPorId(livroId)
                .orElseThrow(() -> ErroNegocio.naoEncontrado("livro não encontrado"));
        Membro membro = membros.buscarPorId(membroId)
                .orElseThrow(() -> ErroNegocio.naoEncontrado("membro não encontrado"));

        livro.reservarExemplar();
        LocalDate hoje = relogio.hoje();
        Emprestimo.validarNovoEmprestimo(
                emprestimos.listarAtivosPorMembro(membro.getId()),
                emprestimos.listarComMultaPendentePorMembro(membro.getId()),
                hoje);

        livros.salvar(livro);
        return emprestimos.salvar(Emprestimo.abrir(livro.getId(), membro.getId(), hoje));
    }

    @Override
    public List<Emprestimo> listar() {
        return emprestimos.listarTodos();
    }

    @Override
    @Transactional
    public Emprestimo devolver(Long emprestimoId) {
        Emprestimo emprestimo = emprestimos.buscarPorId(emprestimoId)
                .orElseThrow(() -> ErroNegocio.naoEncontrado("empréstimo não encontrado"));
        emprestimo.devolver(relogio.hoje());
        Livro livro = livros.buscarPorId(emprestimo.getLivroId())
                .orElseThrow(() -> ErroNegocio.naoEncontrado("livro não encontrado"));
        livro.liberarExemplar();
        livros.salvar(livro);
        return emprestimos.salvar(emprestimo);
    }

    @Override
    @Transactional
    public BigDecimal pagarMultas(Long membroId) {
        membros.buscarPorId(membroId)
                .orElseThrow(() -> ErroNegocio.naoEncontrado("membro não encontrado"));
        BigDecimal total = BigDecimal.ZERO;
        for (Emprestimo emprestimo : emprestimos.listarComMultaPendentePorMembro(membroId)) {
            total = total.add(emprestimo.multaPendente());
            emprestimo.pagarMulta();
            emprestimos.salvar(emprestimo);
        }
        return total;
    }
}
