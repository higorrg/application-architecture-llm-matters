package br.edu.biblioteca.application.porta.saida;

import java.time.LocalDate;

/** Porta de saída: fonte de "hoje", isolando o domínio do relógio do sistema. */
public interface Relogio {

    LocalDate hoje();
}
