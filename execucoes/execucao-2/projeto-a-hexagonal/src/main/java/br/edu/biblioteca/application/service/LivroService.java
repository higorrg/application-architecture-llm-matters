package br.edu.biblioteca.application.service;

import br.edu.biblioteca.application.port.in.DadosLivro;
import br.edu.biblioteca.application.port.in.GerenciarLivrosUseCase;
import br.edu.biblioteca.application.port.out.EmprestimoRepositorio;
import br.edu.biblioteca.application.port.out.LivroRepositorio;
import br.edu.biblioteca.domain.exception.ErroDeNegocio;
import br.edu.biblioteca.domain.model.Livro;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.util.List;

@ApplicationScoped
public class LivroService implements GerenciarLivrosUseCase {

    private final LivroRepositorio livros;
    private final EmprestimoRepositorio emprestimos;

    @Inject
    public LivroService(LivroRepositorio livros, EmprestimoRepositorio emprestimos) {
        this.livros = livros;
        this.emprestimos = emprestimos;
    }

    @Override
    @Transactional
    public Livro cadastrar(DadosLivro dados) {
        Livro novo = Livro.novo(dados.titulo(), dados.autor(), dados.isbn(), dados.totalExemplares());
        verificarIsbnDisponivel(novo.getIsbn(), null);
        return livros.salvar(novo);
    }

    @Override
    public List<Livro> listar() {
        return livros.listar();
    }

    @Override
    public Livro buscar(Long id) {
        return buscarOuFalhar(id);
    }

    @Override
    @Transactional
    public Livro atualizar(Long id, DadosLivro dados) {
        Livro livro = buscarOuFalhar(id);
        verificarIsbnDisponivel(dados.isbn(), id);
        long ativos = emprestimos.contarAtivosPorLivro(id);
        livro.atualizar(dados.titulo(), dados.autor(), dados.isbn(), dados.totalExemplares(), ativos);
        return livros.salvar(livro);
    }

    /** Regra 8: livro com empréstimo ativo não pode ser excluído. */
    @Override
    @Transactional
    public void excluir(Long id) {
        buscarOuFalhar(id);
        if (emprestimos.contarAtivosPorLivro(id) > 0) {
            throw ErroDeNegocio.conflito("O livro possui empréstimo ativo e não pode ser excluído.");
        }
        livros.excluir(id);
    }

    private Livro buscarOuFalhar(Long id) {
        return livros.buscarPorId(id)
                .orElseThrow(() -> ErroDeNegocio.naoEncontrado("Livro " + id + " não encontrado."));
    }

    private void verificarIsbnDisponivel(String isbn, Long idIgnorado) {
        if (livros.existeIsbnEmOutroLivro(isbn, idIgnorado)) {
            throw ErroDeNegocio.conflito("Já existe um livro cadastrado com o ISBN " + isbn + ".");
        }
    }
}
