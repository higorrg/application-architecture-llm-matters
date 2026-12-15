package br.edu.biblioteca.domain;

public class ErroNegocio extends RuntimeException {

    public enum Tipo { INVALIDO, NAO_ENCONTRADO, CONFLITO }

    private final Tipo tipo;

    public ErroNegocio(Tipo tipo, String mensagem) {
        super(mensagem);
        this.tipo = tipo;
    }

    public Tipo getTipo() {
        return tipo;
    }

    public static ErroNegocio invalido(String mensagem) {
        return new ErroNegocio(Tipo.INVALIDO, mensagem);
    }

    public static ErroNegocio naoEncontrado(String mensagem) {
        return new ErroNegocio(Tipo.NAO_ENCONTRADO, mensagem);
    }

    public static ErroNegocio conflito(String mensagem) {
        return new ErroNegocio(Tipo.CONFLITO, mensagem);
    }
}
