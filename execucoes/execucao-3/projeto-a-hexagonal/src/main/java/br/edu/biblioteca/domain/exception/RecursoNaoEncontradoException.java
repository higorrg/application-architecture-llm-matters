package br.edu.biblioteca.domain.exception;

public final class RecursoNaoEncontradoException extends ErroDeDominio {

    public RecursoNaoEncontradoException(String recurso, Long id) {
        super(recurso + " não encontrado: " + id);
    }
}
