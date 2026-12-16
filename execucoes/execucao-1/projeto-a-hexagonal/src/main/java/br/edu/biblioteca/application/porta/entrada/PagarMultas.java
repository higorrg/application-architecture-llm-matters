package br.edu.biblioteca.application.porta.entrada;

import java.math.BigDecimal;

/** Porta de entrada: quitação das multas pendentes de um membro. */
public interface PagarMultas {

    /** Quita todas as multas pendentes do membro e devolve o total pago. */
    BigDecimal pagarMultas(Long membroId);
}
