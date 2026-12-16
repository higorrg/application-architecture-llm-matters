package br.edu.biblioteca.adaptador.entrada.rest.dto;

import br.edu.biblioteca.domain.livro.Livro;

public record LivroResposta(
        Long id,
        String titulo,
        String autor,
        String isbn,
        int totalExemplares,
        int exemplaresDisponiveis) {

    public static LivroResposta de(Livro livro) {
        return new LivroResposta(livro.getId(), livro.getTitulo(), livro.getAutor(), livro.getIsbn(),
                livro.getTotalExemplares(), livro.getExemplaresDisponiveis());
    }
}
