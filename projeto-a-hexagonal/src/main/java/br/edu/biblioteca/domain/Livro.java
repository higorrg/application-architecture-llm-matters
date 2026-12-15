package br.edu.biblioteca.domain;

public class Livro {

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
        validarDados(titulo, autor, isbn, totalExemplares);
        return new Livro(null, titulo, autor, isbn, totalExemplares, totalExemplares);
    }

    public static Livro reconstituir(Long id, String titulo, String autor, String isbn,
                                     int totalExemplares, int exemplaresDisponiveis) {
        return new Livro(id, titulo, autor, isbn, totalExemplares, exemplaresDisponiveis);
    }

    public static void validarDados(String titulo, String autor, String isbn, int totalExemplares) {
        if (estaVazio(titulo) || estaVazio(autor) || estaVazio(isbn) || totalExemplares < 1) {
            throw ErroNegocio.invalido("dados inválidos");
        }
    }

    /** Regra 1: empréstimo consome um exemplar disponível. */
    public void reservarExemplar() {
        if (exemplaresDisponiveis < 1) {
            throw ErroNegocio.conflito("não há exemplares disponíveis");
        }
        exemplaresDisponiveis--;
    }

    /** Regra 4: devolução devolve um exemplar ao acervo. */
    public void liberarExemplar() {
        exemplaresDisponiveis++;
    }

    /** Regra 9: o total não pode ficar abaixo dos empréstimos ativos. */
    public void alterar(String titulo, String autor, String isbn, int novoTotal, int emprestimosAtivos) {
        validarDados(titulo, autor, isbn, novoTotal);
        if (novoTotal < emprestimosAtivos) {
            throw ErroNegocio.conflito("total de exemplares menor que empréstimos ativos");
        }
        this.titulo = titulo;
        this.autor = autor;
        this.isbn = isbn;
        this.totalExemplares = novoTotal;
        this.exemplaresDisponiveis = novoTotal - emprestimosAtivos;
    }

    private static boolean estaVazio(String texto) {
        return texto == null || texto.isBlank();
    }

    public Long getId() { return id; }
    public String getTitulo() { return titulo; }
    public String getAutor() { return autor; }
    public String getIsbn() { return isbn; }
    public int getTotalExemplares() { return totalExemplares; }
    public int getExemplaresDisponiveis() { return exemplaresDisponiveis; }
}
