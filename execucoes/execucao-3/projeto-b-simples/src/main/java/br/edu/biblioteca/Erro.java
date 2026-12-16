package br.edu.biblioteca;

public class Erro extends RuntimeException {
    public final int status;

    public Erro(int status, String mensagem) {
        super(mensagem);
        this.status = status;
    }
}
