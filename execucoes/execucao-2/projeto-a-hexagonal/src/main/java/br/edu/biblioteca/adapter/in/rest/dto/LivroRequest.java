package br.edu.biblioteca.adapter.in.rest.dto;

import br.edu.biblioteca.application.port.in.DadosLivro;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record LivroRequest(
        @NotBlank(message = "O campo 'titulo' é obrigatório.") String titulo,
        @NotBlank(message = "O campo 'autor' é obrigatório.") String autor,
        @NotBlank(message = "O campo 'isbn' é obrigatório.") String isbn,
        @NotNull(message = "O campo 'totalExemplares' é obrigatório.") @Min(value = 1, message = "O campo 'totalExemplares' deve ser no mínimo 1.") Integer totalExemplares) {

    public DadosLivro paraDados() {
        return new DadosLivro(titulo, autor, isbn, totalExemplares);
    }
}
