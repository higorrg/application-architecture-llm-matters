package br.edu.biblioteca.domain.model;

import br.edu.biblioteca.domain.exception.ErroDeNegocio;

public final class Livro {

    private static final int MINIMO_EXEMPLARES = 1;

    private final Long id;
    private String titulo;
    private String autor;
    private String isbn;
    private int totalExemplares;
    private int exemplaresDisponiveis;

    private Livro(Long id, String titulo, String autor, String isbn,
                  int totalExemplares, int exemplaresDisponiveis) {
        this.id = id;
        this.titulo = Validacoes.textoObrigatorio(titulo, "titulo");
        this.autor = Validacoes.textoObrigatorio(autor, "autor");
        this.isbn = Validacoes.textoObrigatorio(isbn, "isbn");
        this.totalExemplares = Validacoes.minimo(totalExemplares, MINIMO_EXEMPLARES, "totalExemplares");
        this.exemplaresDisponiveis = exemplaresDisponiveis;
    }

    public static Livro novo(String titulo, String autor, String isbn, int totalExemplares) {
        return new Livro(null, titulo, autor, isbn, totalExemplares, totalExemplares);
    }

    public static Livro reconstituir(Long id, String titulo, String autor, String isbn,
                                     int totalExemplares, int exemplaresDisponiveis) {
        return new Livro(id, titulo, autor, isbn, totalExemplares, exemplaresDisponiveis);
    }

    /**
     * Regra 9: o total não pode ficar abaixo dos empréstimos ativos.
     * Os exemplares disponíveis são recalculados a partir do novo total.
     */
    public void atualizar(String titulo, String autor, String isbn, int novoTotal, long emprestimosAtivos) {
        Validacoes.textoObrigatorio(titulo, "titulo");
        Validacoes.textoObrigatorio(autor, "autor");
        Validacoes.textoObrigatorio(isbn, "isbn");
        Validacoes.minimo(novoTotal, MINIMO_EXEMPLARES, "totalExemplares");
        if (novoTotal < emprestimosAtivos) {
            throw ErroDeNegocio.conflito("O total de exemplares não pode ser menor que o número de empréstimos ativos ("
                    + emprestimosAtivos + ").");
        }
        this.titulo = titulo;
        this.autor = autor;
        this.isbn = isbn;
        this.totalExemplares = novoTotal;
        this.exemplaresDisponiveis = novoTotal - (int) emprestimosAtivos;
    }

    /** Regra 1: só empresta com pelo menos um exemplar disponível. */
    public void emprestarExemplar() {
        if (exemplaresDisponiveis < 1) {
            throw ErroDeNegocio.conflito("Não há exemplares disponíveis do livro " + id + ".");
        }
        exemplaresDisponiveis--;
    }

    /** Regra 4 (parte do estoque): devolução aumenta os disponíveis em 1. */
    public void devolverExemplar() {
        exemplaresDisponiveis++;
    }

    public boolean possuiExemplarDisponivel() {
        return exemplaresDisponiveis > 0;
    }

    public Long getId() {
        return id;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getAutor() {
        return autor;
    }

    public String getIsbn() {
        return isbn;
    }

    public int getTotalExemplares() {
        return totalExemplares;
    }

    public int getExemplaresDisponiveis() {
        return exemplaresDisponiveis;
    }
}
