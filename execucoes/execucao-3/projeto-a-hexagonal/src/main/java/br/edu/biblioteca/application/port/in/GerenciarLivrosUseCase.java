package br.edu.biblioteca.application.port.in;

import br.edu.biblioteca.domain.model.Livro;

import java.util.List;

public interface GerenciarLivrosUseCase {

    Livro cadastrar(DadosLivro dados);

    List<Livro> listar();

    Livro buscar(Long id);

    Livro atualizar(Long id, DadosLivro dados);

    void excluir(Long id);

    record DadosLivro(String titulo, String autor, String isbn, int totalExemplares) {
    }
}
