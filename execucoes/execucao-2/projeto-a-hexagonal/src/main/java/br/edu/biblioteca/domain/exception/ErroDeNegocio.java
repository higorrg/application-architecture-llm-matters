package br.edu.biblioteca.domain.exception;

/**
 * Erro de negócio independente de protocolo. O adaptador de entrada decide
 * qual código HTTP corresponde a cada categoria.
 */
public final class ErroDeNegocio extends RuntimeException {

    public enum Categoria {
        DADOS_INVALIDOS,
        NAO_ENCONTRADO,
        CONFLITO
    }

    private final Categoria categoria;

    private ErroDeNegocio(Categoria categoria, String mensagem) {
        super(mensagem);
        this.categoria = categoria;
    }

    public static ErroDeNegocio dadosInvalidos(String mensagem) {
        return new ErroDeNegocio(Categoria.DADOS_INVALIDOS, mensagem);
    }

    public static ErroDeNegocio naoEncontrado(String mensagem) {
        return new ErroDeNegocio(Categoria.NAO_ENCONTRADO, mensagem);
    }

    public static ErroDeNegocio conflito(String mensagem) {
        return new ErroDeNegocio(Categoria.CONFLITO, mensagem);
    }

    public Categoria getCategoria() {
        return categoria;
    }
}
