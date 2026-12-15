package br.edu.biblioteca.application.port.out;

import br.edu.biblioteca.domain.Livro;
import java.util.List;
import java.util.Optional;

public interface LivroRepositorio {
    Livro salvar(Livro livro);
    Optional<Livro> buscarPorId(Long id);
    Optional<Livro> buscarPorIsbn(String isbn);
    List<Livro> listarTodos();
    void excluir(Long id);
}
