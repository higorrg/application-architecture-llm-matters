package br.edu.biblioteca.adapter.in.rest.dto;

import br.edu.biblioteca.application.port.in.GerenciarLivrosUseCase.DadosLivro;
import br.edu.biblioteca.domain.model.Livro;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public final class LivroDto {

    private LivroDto() {
    }

    public record Requisicao(
            @NotBlank String titulo,
            @NotBlank String autor,
            @NotBlank String isbn,
            @NotNull @Min(1) Integer totalExemplares) {

        public DadosLivro paraDados() {
            return new DadosLivro(titulo, autor, isbn, totalExemplares);
        }
    }

    public record Resposta(Long id, String titulo, String autor, String isbn,
                           int totalExemplares, int exemplaresDisponiveis) {

        public static Resposta de(Livro livro) {
            return new Resposta(livro.getId(), livro.getTitulo(), livro.getAutor(), livro.getIsbn(),
                    livro.getTotalExemplares(), livro.getExemplaresDisponiveis());
        }
    }
}
