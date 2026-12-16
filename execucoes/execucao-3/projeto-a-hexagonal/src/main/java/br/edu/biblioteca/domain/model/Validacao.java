package br.edu.biblioteca.domain.model;

import br.edu.biblioteca.domain.exception.DadosInvalidosException;

final class Validacao {

    private Validacao() {
    }

    static String textoObrigatorio(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            throw new DadosInvalidosException("O campo '" + campo + "' é obrigatório");
        }
        return valor.strip();
    }

    static int minimo(int valor, int minimo, String campo) {
        if (valor < minimo) {
            throw new DadosInvalidosException("O campo '" + campo + "' deve ser no mínimo " + minimo);
        }
        return valor;
    }
}
