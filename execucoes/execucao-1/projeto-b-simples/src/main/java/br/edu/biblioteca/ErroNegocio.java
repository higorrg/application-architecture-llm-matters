package br.edu.biblioteca;

public class ErroNegocio extends RuntimeException {
    public final int status;

    public ErroNegocio(int status, String mensagem) {
        super(mensagem);
        this.status = status;
    }
}
