package br.edu.biblioteca.domain.model;

import br.edu.biblioteca.domain.exception.ConflitoException;

/**
 * Livro do acervo. Invariante: exemplaresDisponiveis = totalExemplares - empréstimos ativos.
 */
public final class Livro {

    private static final int MINIMO_EXEMPLARES = 1;

    private final Long id;
    private String titulo;
    private String autor;
    private String isbn;
    private int totalExemplares;
    private int exemplaresDisponiveis;

    private Livro(Long id, String titulo, String autor, String isbn, int totalExemplares, int exemplaresDisponiveis) {
        this.id = id;
        this.titulo = titulo;
        this.autor = autor;
        this.isbn = isbn;
        this.totalExemplares = totalExemplares;
        this.exemplaresDisponiveis = exemplaresDisponiveis;
    }

    public static Livro novo(String titulo, String autor, String isbn, int totalExemplares) {
        int total = Validacao.minimo(totalExemplares, MINIMO_EXEMPLARES, "totalExemplares");
        return new Livro(null, validarTitulo(titulo), validarAutor(autor), validarIsbn(isbn), total, total);
    }

    public static Livro reconstituir(Long id, String titulo, String autor, String isbn,
                                     int totalExemplares, int exemplaresDisponiveis) {
        return new Livro(id, titulo, autor, isbn, totalExemplares, exemplaresDisponiveis);
    }

    /**
     * Atualiza os dados cadastrais. Regra 9: o total não pode ficar abaixo
     * do número de empréstimos ativos.
     */
    public void atualizar(String titulo, String autor, String isbn, int novoTotal, long emprestimosAtivos) {
        int total = Validacao.minimo(novoTotal, MINIMO_EXEMPLARES, "totalExemplares");
        if (total < emprestimosAtivos) {
            throw new ConflitoException("O total de exemplares (" + total
                    + ") não pode ser menor que os empréstimos ativos (" + emprestimosAtivos + ")");
        }
        this.titulo = validarTitulo(titulo);
        this.autor = validarAutor(autor);
        this.isbn = validarIsbn(isbn);
        this.totalExemplares = total;
        this.exemplaresDisponiveis = total - (int) emprestimosAtivos;
    }

    /** Regra 1: só é possível emprestar com ao menos um exemplar disponível. */
    public void registrarEmprestimo() {
        if (exemplaresDisponiveis < 1) {
            throw new ConflitoException("Não há exemplares disponíveis do livro: " + titulo);
        }
        exemplaresDisponiveis--;
    }

    /** Regra 4: a devolução libera um exemplar. */
    public void registrarDevolucao() {
        exemplaresDisponiveis = Math.min(exemplaresDisponiveis + 1, totalExemplares);
    }

    /** Regra 8: livro com empréstimo ativo não pode ser excluído. */
    public void garantirExcluivel(long emprestimosAtivos) {
        if (emprestimosAtivos > 0) {
            throw new ConflitoException("O livro possui " + emprestimosAtivos + " empréstimo(s) ativo(s)");
        }
    }

    private static String validarTitulo(String titulo) {
        return Validacao.textoObrigatorio(titulo, "titulo");
    }

    private static String validarAutor(String autor) {
        return Validacao.textoObrigatorio(autor, "autor");
    }

    private static String validarIsbn(String isbn) {
        return Validacao.textoObrigatorio(isbn, "isbn");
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
