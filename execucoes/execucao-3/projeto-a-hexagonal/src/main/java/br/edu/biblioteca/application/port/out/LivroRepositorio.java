package br.edu.biblioteca.application.port.out;

import br.edu.biblioteca.domain.model.Livro;

import java.util.List;
import java.util.Optional;

public interface LivroRepositorio {

    Livro salvar(Livro livro);

    Optional<Livro> buscarPorId(Long id);

    List<Livro> listar();

    boolean existeIsbnEmOutroLivro(String isbn, Long idIgnorado);

    void excluir(Long id);
}
