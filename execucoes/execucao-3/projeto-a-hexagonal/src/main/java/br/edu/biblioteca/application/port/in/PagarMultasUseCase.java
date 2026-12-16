package br.edu.biblioteca.application.port.in;

import java.math.BigDecimal;

public interface PagarMultasUseCase {

    /** Quita todas as multas pendentes do membro e retorna o total pago. */
    BigDecimal pagarMultas(Long membroId);
}
