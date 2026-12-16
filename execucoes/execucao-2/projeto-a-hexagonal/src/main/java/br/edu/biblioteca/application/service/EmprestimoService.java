package br.edu.biblioteca.application.service;

import br.edu.biblioteca.application.port.in.GerenciarEmprestimosUseCase;
import br.edu.biblioteca.application.port.out.EmprestimoRepositorio;
import br.edu.biblioteca.application.port.out.LivroRepositorio;
import br.edu.biblioteca.application.port.out.MembroRepositorio;
import br.edu.biblioteca.application.port.out.Relogio;
import br.edu.biblioteca.domain.exception.ErroDeNegocio;
import br.edu.biblioteca.domain.model.Emprestimo;
import br.edu.biblioteca.domain.model.Livro;
import br.edu.biblioteca.domain.model.PoliticaEmprestimo;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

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
        Livro livro = livros.buscarPorId(livroId)
                .orElseThrow(() -> ErroDeNegocio.naoEncontrado("Livro " + livroId + " não encontrado."));
        membros.buscarPorId(membroId)
                .orElseThrow(() -> ErroDeNegocio.naoEncontrado("Membro " + membroId + " não encontrado."));

        LocalDate hoje = relogio.hoje();
        PoliticaEmprestimo.validarNovoEmprestimo(emprestimos.buscarAtivosPorMembro(membroId), hoje);

        livro.emprestarExemplar();
        livros.salvar(livro);
        return emprestimos.salvar(Emprestimo.novo(livroId, membroId, hoje));
    }

    /** Regras 4 e 5: registra a devolução, devolve o exemplar ao acervo e calcula a multa. */
    @Override
    @Transactional
    public Emprestimo devolver(Long emprestimoId) {
        Emprestimo emprestimo = emprestimos.buscarPorId(emprestimoId)
                .orElseThrow(() -> ErroDeNegocio.naoEncontrado("Empréstimo " + emprestimoId + " não encontrado."));
        Livro livro = livros.buscarPorId(emprestimo.getLivroId())
                .orElseThrow(() -> ErroDeNegocio.naoEncontrado("Livro " + emprestimo.getLivroId() + " não encontrado."));

        emprestimo.registrarDevolucao(relogio.hoje());
        livro.devolverExemplar();
        livros.salvar(livro);
        return emprestimos.salvar(emprestimo);
    }

    @Override
    public List<Emprestimo> listar() {
        return emprestimos.listar();
    }
}
