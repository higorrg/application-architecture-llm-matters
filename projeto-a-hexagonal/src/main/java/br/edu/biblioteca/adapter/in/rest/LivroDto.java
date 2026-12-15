package br.edu.biblioteca.adapter.in.rest;

import br.edu.biblioteca.application.port.in.DadosLivro;
import br.edu.biblioteca.domain.Livro;

public final class LivroDto {

    private LivroDto() {
    }

    public record Requisicao(String titulo, String autor, String isbn, int totalExemplares) {
        DadosLivro paraDados() {
            return new DadosLivro(titulo, autor, isbn, totalExemplares);
        }
    }

    public record Resposta(Long id, String titulo, String autor, String isbn,
                           int totalExemplares, int exemplaresDisponiveis) {
        static Resposta de(Livro livro) {
            return new Resposta(livro.getId(), livro.getTitulo(), livro.getAutor(), livro.getIsbn(),
                    livro.getTotalExemplares(), livro.getExemplaresDisponiveis());
        }
    }

    static DadosLivro dados(Requisicao requisicao) {
        return requisicao.paraDados();
    }
}
