package br.edu.biblioteca.domain.excecao;

/** Violação de regra de negócio ou de unicidade (HTTP 409). */
public final class ConflitoException extends ErroDeDominio {

    public ConflitoException(String mensagem) {
        super(mensagem);
    }
}
