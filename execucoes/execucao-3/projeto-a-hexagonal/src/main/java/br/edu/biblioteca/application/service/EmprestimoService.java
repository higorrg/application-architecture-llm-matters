package br.edu.biblioteca.application.service;

import br.edu.biblioteca.application.port.in.GerenciarEmprestimosUseCase;
import br.edu.biblioteca.application.port.out.EmprestimoRepositorio;
import br.edu.biblioteca.application.port.out.LivroRepositorio;
import br.edu.biblioteca.application.port.out.MembroRepositorio;
import br.edu.biblioteca.application.port.out.RelogioPort;
import br.edu.biblioteca.domain.exception.ConflitoException;
import br.edu.biblioteca.domain.exception.RecursoNaoEncontradoException;
import br.edu.biblioteca.domain.model.Emprestimo;
import br.edu.biblioteca.domain.model.Livro;
import br.edu.biblioteca.domain.model.Membro;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

import java.time.LocalDate;
import java.util.List;

@ApplicationScoped
public class EmprestimoService implements GerenciarEmprestimosUseCase {

    private final LivroRepositorio livros;
    private final MembroRepositorio membros;
    private final EmprestimoRepositorio emprestimos;
    private final RelogioPort relogio;

    public EmprestimoService(LivroRepositorio livros, MembroRepositorio membros,
                             EmprestimoRepositorio emprestimos, RelogioPort relogio) {
        this.livros = livros;
        this.membros = membros;
        this.emprestimos = emprestimos;
        this.relogio = relogio;
    }

    @Override
    @Transactional
    public Emprestimo emprestar(Long livroId, Long membroId) {
        Livro livro = livros.buscarPorId(livroId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Livro", livroId));
        Membro membro = membros.buscarPorId(membroId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Membro", membroId));
        LocalDate hoje = relogio.hoje();

        livro.registrarEmprestimo();                       // regra 1
        List<Emprestimo> doMembro = emprestimos.listarPorMembro(membro.getId());
        garantirLimiteDeEmprestimos(doMembro);              // regra 2
        garantirSemAtrasos(doMembro, hoje);                 // regra 3
        garantirSemMultaPendente(doMembro);                 // regra 6

        livros.salvar(livro);
        return emprestimos.salvar(Emprestimo.abrir(livro.getId(), membro.getId(), hoje));
    }

    @Override
    @Transactional
    public List<Emprestimo> listar() {
        return emprestimos.listar();
    }

    @Override
    @Transactional
    public Emprestimo devolver(Long emprestimoId) {
        Emprestimo emprestimo = emprestimos.buscarPorId(emprestimoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Empréstimo", emprestimoId));
        emprestimo.devolver(relogio.hoje());                // regras 4 e 5

        Livro livro = livros.buscarPorId(emprestimo.getLivroId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Livro", emprestimo.getLivroId()));
        livro.registrarDevolucao();                         // regra 4

        livros.salvar(livro);
        return emprestimos.salvar(emprestimo);
    }

    private void garantirLimiteDeEmprestimos(List<Emprestimo> doMembro) {
        long ativos = doMembro.stream().filter(Emprestimo::estaAtivo).count();
        if (ativos >= Emprestimo.LIMITE_ATIVOS_POR_MEMBRO) {
            throw new ConflitoException("O membro já possui " + Emprestimo.LIMITE_ATIVOS_POR_MEMBRO
                    + " empréstimos ativos");
        }
    }

    private void garantirSemMultaPendente(List<Emprestimo> doMembro) {
        boolean temMultaPendente = doMembro.stream().anyMatch(Emprestimo::temMultaPendente);
        if (temMultaPendente) {
            throw new ConflitoException("membro possui multa pendente");
        }
    }

    private void garantirSemAtrasos(List<Emprestimo> doMembro, LocalDate hoje) {
        boolean temAtraso = doMembro.stream().anyMatch(e -> e.estaAtrasadoEm(hoje));
        if (temAtraso) {
            throw new ConflitoException("O membro possui empréstimo em atraso e não pode emprestar");
        }
    }
}
