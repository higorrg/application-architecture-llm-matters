package br.edu.biblioteca.application.port.out;

import java.time.LocalDate;

/** Porta para obter a data corrente, permitindo controlar o tempo nos testes. */
public interface RelogioPort {

    LocalDate hoje();
}
