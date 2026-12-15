package br.edu.biblioteca.application.service;

import br.edu.biblioteca.application.port.in.DadosLivro;
import br.edu.biblioteca.application.port.in.GerenciarLivrosUseCase;
import br.edu.biblioteca.application.port.out.EmprestimoRepositorio;
import br.edu.biblioteca.application.port.out.LivroRepositorio;
import br.edu.biblioteca.domain.ErroNegocio;
import br.edu.biblioteca.domain.Livro;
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
    public Livro criar(DadosLivro dados) {
        Livro.validarDados(dados.titulo(), dados.autor(), dados.isbn(), dados.totalExemplares());
        if (livros.buscarPorIsbn(dados.isbn()).isPresent()) {
            throw ErroNegocio.conflito("ISBN duplicado");
        }
        return livros.salvar(Livro.novo(dados.titulo(), dados.autor(), dados.isbn(), dados.totalExemplares()));
    }

    @Override
    public List<Livro> listar() {
        return livros.listarTodos();
    }

    @Override
    public Livro buscar(Long id) {
        return buscarOuFalhar(id);
    }

    @Override
    @Transactional
    public Livro atualizar(Long id, DadosLivro dados) {
        Livro livro = buscarOuFalhar(id);
        Livro.validarDados(dados.titulo(), dados.autor(), dados.isbn(), dados.totalExemplares());
        boolean isbnDeOutroLivro = livros.buscarPorIsbn(dados.isbn())
                .filter(outro -> !outro.getId().equals(id))
                .isPresent();
        if (isbnDeOutroLivro) {
            throw ErroNegocio.conflito("ISBN duplicado");
        }
        long ativos = emprestimos.contarAtivosPorLivro(id);
        livro.alterar(dados.titulo(), dados.autor(), dados.isbn(), dados.totalExemplares(), (int) ativos);
        return livros.salvar(livro);
    }

    @Override
    @Transactional
    public void excluir(Long id) {
        buscarOuFalhar(id);
        if (emprestimos.contarAtivosPorLivro(id) > 0) {
            throw ErroNegocio.conflito("livro possui empréstimo ativo");
        }
        livros.excluir(id);
    }

    private Livro buscarOuFalhar(Long id) {
        return livros.buscarPorId(id)
                .orElseThrow(() -> ErroNegocio.naoEncontrado("livro não encontrado"));
    }
}
