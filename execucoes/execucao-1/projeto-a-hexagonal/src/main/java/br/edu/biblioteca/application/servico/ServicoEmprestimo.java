package br.edu.biblioteca.application.servico;

import br.edu.biblioteca.application.porta.entrada.GerenciarEmprestimos;
import br.edu.biblioteca.application.porta.saida.EmprestimoRepositorio;
import br.edu.biblioteca.application.porta.saida.LivroRepositorio;
import br.edu.biblioteca.application.porta.saida.MembroRepositorio;
import br.edu.biblioteca.application.porta.saida.Relogio;
import br.edu.biblioteca.domain.emprestimo.Emprestimo;
import br.edu.biblioteca.domain.emprestimo.PoliticaEmprestimo;
import br.edu.biblioteca.domain.excecao.DadosInvalidosException;
import br.edu.biblioteca.domain.excecao.RecursoNaoEncontradoException;
import br.edu.biblioteca.domain.livro.Livro;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.time.LocalDate;
import java.util.List;

@ApplicationScoped
@Transactional
public class ServicoEmprestimo implements GerenciarEmprestimos {

    private final EmprestimoRepositorio emprestimos;
    private final LivroRepositorio livros;
    private final MembroRepositorio membros;
    private final Relogio relogio;

    @Inject
    public ServicoEmprestimo(EmprestimoRepositorio emprestimos, LivroRepositorio livros,
                             MembroRepositorio membros, Relogio relogio) {
        this.emprestimos = emprestimos;
        this.livros = livros;
        this.membros = membros;
        this.relogio = relogio;
    }

    @Override
    public Emprestimo emprestar(Long livroId, Long membroId) {
        if (livroId == null || membroId == null) {
            throw new DadosInvalidosException("livroId e membroId são obrigatórios");
        }
        Livro livro = livros.buscarPorId(livroId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Livro " + livroId + " não encontrado"));
        membros.buscarPorId(membroId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Membro " + membroId + " não encontrado"));

        Livro livroEmprestado = livro.emprestarExemplar();
        LocalDate hoje = relogio.hoje();
        PoliticaEmprestimo.verificarElegibilidade(emprestimos.listarPorMembro(membroId), hoje);

        livros.salvar(livroEmprestado);
        return emprestimos.salvar(Emprestimo.abrir(livroId, membroId, hoje));
    }

    @Override
    public Emprestimo devolver(Long emprestimoId) {
        Emprestimo emprestimo = buscarEmprestimo(emprestimoId);
        Livro livro = livros.buscarPorId(emprestimo.getLivroId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Livro do empréstimo não encontrado"));

        Emprestimo devolvido = emprestimo.devolver(relogio.hoje());
        livros.salvar(livro.devolverExemplar());
        return emprestimos.salvar(devolvido);
    }

    @Override
    public List<Emprestimo> listar() {
        return emprestimos.listar();
    }

    private Emprestimo buscarEmprestimo(Long id) {
        return emprestimos.buscarPorId(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Empréstimo " + id + " não encontrado"));
    }
}
