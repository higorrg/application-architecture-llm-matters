package br.edu.biblioteca.application.servico;

import br.edu.biblioteca.application.porta.entrada.DadosLivro;
import br.edu.biblioteca.application.porta.entrada.GerenciarLivros;
import br.edu.biblioteca.application.porta.saida.EmprestimoRepositorio;
import br.edu.biblioteca.application.porta.saida.LivroRepositorio;
import br.edu.biblioteca.domain.excecao.ConflitoException;
import br.edu.biblioteca.domain.excecao.RecursoNaoEncontradoException;
import br.edu.biblioteca.domain.livro.Livro;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.util.List;

@ApplicationScoped
@Transactional
public class ServicoLivro implements GerenciarLivros {

    private final LivroRepositorio livros;
    private final EmprestimoRepositorio emprestimos;

    @Inject
    public ServicoLivro(LivroRepositorio livros, EmprestimoRepositorio emprestimos) {
        this.livros = livros;
        this.emprestimos = emprestimos;
    }

    @Override
    public Livro criar(DadosLivro dados) {
        Livro novo = Livro.novo(dados.titulo(), dados.autor(), dados.isbn(), dados.totalExemplares());
        garantirIsbnDisponivel(novo.getIsbn(), null);
        return livros.salvar(novo);
    }

    @Override
    public List<Livro> listar() {
        return livros.listar();
    }

    @Override
    public Livro buscar(Long id) {
        return livros.buscarPorId(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Livro " + id + " não encontrado"));
    }

    @Override
    public Livro atualizar(Long id, DadosLivro dados) {
        Livro atual = buscar(id);
        long ativos = emprestimos.contarAtivosPorLivro(id);
        Livro atualizado = atual.atualizarDados(
                dados.titulo(), dados.autor(), dados.isbn(), dados.totalExemplares(), ativos);
        garantirIsbnDisponivel(atualizado.getIsbn(), id);
        return livros.salvar(atualizado);
    }

    /** Regra 8: livro com empréstimo ativo não pode ser excluído. */
    @Override
    public void excluir(Long id) {
        buscar(id);
        if (emprestimos.contarAtivosPorLivro(id) > 0) {
            throw new ConflitoException("Livro possui empréstimo ativo e não pode ser excluído");
        }
        livros.excluir(id);
    }

    private void garantirIsbnDisponivel(String isbn, Long idAtual) {
        livros.buscarPorIsbn(isbn)
                .filter(outro -> !outro.getId().equals(idAtual))
                .ifPresent(outro -> {
                    throw new ConflitoException("ISBN " + isbn + " já cadastrado");
                });
    }
}
