package br.edu.biblioteca.domain.exception;

/**
 * Base de todas as exceções de domínio. Não conhece HTTP: a tradução para
 * códigos de status é responsabilidade do adaptador de entrada.
 */
public abstract sealed class ErroDeDominio extends RuntimeException
        permits RecursoNaoEncontradoException, ConflitoException, DadosInvalidosException {

    protected ErroDeDominio(String mensagem) {
        super(mensagem);
    }
}
