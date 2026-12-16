package br.edu.biblioteca.domain.excecao;

/**
 * Falha previsível causada por regra de negócio ou por dados inválidos.
 * Cada subtipo é traduzido para um status HTTP pelo adaptador de entrada.
 */
public abstract sealed class ErroDeDominio extends RuntimeException
        permits DadosInvalidosException, RecursoNaoEncontradoException, ConflitoException {

    protected ErroDeDominio(String mensagem) {
        super(mensagem);
    }
}
