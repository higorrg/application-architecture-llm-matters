package br.edu.biblioteca.domain.livro;

import br.edu.biblioteca.domain.Validacao;
import br.edu.biblioteca.domain.excecao.ConflitoException;
import br.edu.biblioteca.domain.excecao.DadosInvalidosException;

/** Agregado Livro. Imutável: as operações devolvem uma nova instância. */
public final class Livro {

    private final Long id;
    private final String titulo;
    private final String autor;
    private final String isbn;
    private final int totalExemplares;
    private final int exemplaresDisponiveis;

    private Livro(Long id, String titulo, String autor, String isbn,
                  int totalExemplares, int exemplaresDisponiveis) {
        this.id = id;
        this.titulo = titulo;
        this.autor = autor;
        this.isbn = isbn;
        this.totalExemplares = totalExemplares;
        this.exemplaresDisponiveis = exemplaresDisponiveis;
    }

    public static Livro novo(String titulo, String autor, String isbn, Integer totalExemplares) {
        int total = validarTotal(totalExemplares);
        return new Livro(null,
                Validacao.textoObrigatorio(titulo, "titulo"),
                Validacao.textoObrigatorio(autor, "autor"),
                Validacao.textoObrigatorio(isbn, "isbn"),
                total,
                total);
    }

    public static Livro reconstituir(Long id, String titulo, String autor, String isbn,
                                     int totalExemplares, int exemplaresDisponiveis) {
        return new Livro(id, titulo, autor, isbn, totalExemplares, exemplaresDisponiveis);
    }

    /**
     * Regra 9: o total não pode ficar abaixo do número de empréstimos ativos.
     * Os exemplares disponíveis acompanham a variação do total.
     */
    public Livro atualizarDados(String novoTitulo, String novoAutor, String novoIsbn,
                                Integer novoTotal, long emprestimosAtivos) {
        int total = validarTotal(novoTotal);
        if (total < emprestimosAtivos) {
            throw new ConflitoException(
                    "Total de exemplares não pode ser menor que os empréstimos ativos (" + emprestimosAtivos + ")");
        }
        int disponiveis = exemplaresDisponiveis + (total - totalExemplares);
        return new Livro(id,
                Validacao.textoObrigatorio(novoTitulo, "titulo"),
                Validacao.textoObrigatorio(novoAutor, "autor"),
                Validacao.textoObrigatorio(novoIsbn, "isbn"),
                total,
                disponiveis);
    }

    /** Regra 1: só é possível emprestar com ao menos um exemplar disponível. */
    public Livro emprestarExemplar() {
        if (!possuiExemplarDisponivel()) {
            throw new ConflitoException("Não há exemplares disponíveis para empréstimo");
        }
        return new Livro(id, titulo, autor, isbn, totalExemplares, exemplaresDisponiveis - 1);
    }

    /** Regra 4: a devolução libera um exemplar. */
    public Livro devolverExemplar() {
        return new Livro(id, titulo, autor, isbn, totalExemplares, exemplaresDisponiveis + 1);
    }

    public boolean possuiExemplarDisponivel() {
        return exemplaresDisponiveis > 0;
    }

    private static int validarTotal(Integer totalExemplares) {
        if (totalExemplares == null || totalExemplares < 1) {
            throw new DadosInvalidosException("totalExemplares deve ser no mínimo 1");
        }
        return totalExemplares;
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
