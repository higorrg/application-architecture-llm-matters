package br.edu.biblioteca.application.service;

import br.edu.biblioteca.application.port.in.GerenciarLivrosUseCase;
import br.edu.biblioteca.application.port.out.EmprestimoRepositorio;
import br.edu.biblioteca.application.port.out.LivroRepositorio;
import br.edu.biblioteca.domain.exception.ConflitoException;
import br.edu.biblioteca.domain.exception.RecursoNaoEncontradoException;
import br.edu.biblioteca.domain.model.Livro;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

import java.util.List;

@ApplicationScoped
public class LivroService implements GerenciarLivrosUseCase {

    private final LivroRepositorio livros;
    private final EmprestimoRepositorio emprestimos;

    public LivroService(LivroRepositorio livros, EmprestimoRepositorio emprestimos) {
        this.livros = livros;
        this.emprestimos = emprestimos;
    }

    @Override
    @Transactional
    public Livro cadastrar(DadosLivro dados) {
        garantirIsbnDisponivel(dados.isbn(), null);
        Livro livro = Livro.novo(dados.titulo(), dados.autor(), dados.isbn(), dados.totalExemplares());
        return livros.salvar(livro);
    }

    @Override
    @Transactional
    public List<Livro> listar() {
        return livros.listar();
    }

    @Override
    @Transactional
    public Livro buscar(Long id) {
        return carregar(id);
    }

    @Override
    @Transactional
    public Livro atualizar(Long id, DadosLivro dados) {
        Livro livro = carregar(id);
        garantirIsbnDisponivel(dados.isbn(), id);
        long ativos = contarEmprestimosAtivos(id);
        livro.atualizar(dados.titulo(), dados.autor(), dados.isbn(), dados.totalExemplares(), ativos);
        return livros.salvar(livro);
    }

    @Override
    @Transactional
    public void excluir(Long id) {
        Livro livro = carregar(id);
        livro.garantirExcluivel(contarEmprestimosAtivos(id));
        livros.excluir(livro.getId());
    }

    private Livro carregar(Long id) {
        return livros.buscarPorId(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Livro", id));
    }

    private void garantirIsbnDisponivel(String isbn, Long idIgnorado) {
        if (isbn != null && livros.existeIsbnEmOutroLivro(isbn.strip(), idIgnorado)) {
            throw new ConflitoException("Já existe um livro com o ISBN " + isbn);
        }
    }

    private long contarEmprestimosAtivos(Long livroId) {
        return emprestimos.listarPorLivro(livroId).stream()
                .filter(e -> e.estaAtivo())
                .count();
    }
}
