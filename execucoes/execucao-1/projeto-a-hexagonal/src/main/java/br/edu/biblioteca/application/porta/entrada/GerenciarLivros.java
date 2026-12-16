package br.edu.biblioteca.application.porta.entrada;

import br.edu.biblioteca.domain.livro.Livro;

import java.util.List;

/** Porta de entrada: casos de uso do catálogo de livros. */
public interface GerenciarLivros {

    Livro criar(DadosLivro dados);

    List<Livro> listar();

    Livro buscar(Long id);

    Livro atualizar(Long id, DadosLivro dados);

    void excluir(Long id);
}
