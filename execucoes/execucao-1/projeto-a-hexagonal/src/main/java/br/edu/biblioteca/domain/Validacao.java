package br.edu.biblioteca.domain;

import br.edu.biblioteca.domain.excecao.DadosInvalidosException;

public final class Validacao {

    private Validacao() {
    }

    public static String textoObrigatorio(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            throw new DadosInvalidosException(campo + " é obrigatório");
        }
        return valor.strip();
    }
}
