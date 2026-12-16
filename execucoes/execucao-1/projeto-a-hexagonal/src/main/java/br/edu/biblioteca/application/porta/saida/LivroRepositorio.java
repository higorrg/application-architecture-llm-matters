package br.edu.biblioteca.application.porta.saida;

import br.edu.biblioteca.domain.livro.Livro;

import java.util.List;
import java.util.Optional;

/** Porta de saída: persistência de livros. */
public interface LivroRepositorio {

    Livro salvar(Livro livro);

    Optional<Livro> buscarPorId(Long id);

    Optional<Livro> buscarPorIsbn(String isbn);

    List<Livro> listar();

    void excluir(Long id);
}
