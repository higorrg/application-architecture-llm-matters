package br.edu.biblioteca.application.port.out;

import java.time.LocalDate;

/** Fonte de "hoje", isolada para permitir controlar o tempo em testes. */
public interface Relogio {

    LocalDate hoje();
}
