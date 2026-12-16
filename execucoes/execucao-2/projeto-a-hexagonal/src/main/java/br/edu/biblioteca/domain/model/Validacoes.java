package br.edu.biblioteca.domain.model;

import br.edu.biblioteca.domain.exception.ErroDeNegocio;

final class Validacoes {

    private Validacoes() {
    }

    static String textoObrigatorio(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            throw ErroDeNegocio.dadosInvalidos("O campo '" + campo + "' é obrigatório.");
        }
        return valor;
    }

    static int minimo(int valor, int minimo, String campo) {
        if (valor < minimo) {
            throw ErroDeNegocio.dadosInvalidos("O campo '" + campo + "' deve ser no mínimo " + minimo + ".");
        }
        return valor;
    }
}
