package br.edu.biblioteca.domain.exception;

/** Violação de regra de negócio ou de unicidade (HTTP 409 no adaptador). */
public final class ConflitoException extends ErroDeDominio {

    public ConflitoException(String mensagem) {
        super(mensagem);
    }
}
