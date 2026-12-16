package br.edu.biblioteca.adapter.in.rest.dto;

import br.edu.biblioteca.domain.model.Livro;

public record LivroResponse(
        Long id,
        String titulo,
        String autor,
        String isbn,
        int totalExemplares,
        int exemplaresDisponiveis) {

    public static LivroResponse de(Livro livro) {
        return new LivroResponse(livro.getId(), livro.getTitulo(), livro.getAutor(), livro.getIsbn(),
                livro.getTotalExemplares(), livro.getExemplaresDisponiveis());
    }
}
