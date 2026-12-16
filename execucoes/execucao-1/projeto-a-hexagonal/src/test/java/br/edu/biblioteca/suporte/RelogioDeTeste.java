package br.edu.biblioteca.suporte;

import br.edu.biblioteca.application.porta.saida.Relogio;
import jakarta.annotation.Priority;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Alternative;

import java.time.LocalDate;

/** Relógio controlável para simular atrasos sem esperar o tempo real. */
@Alternative
@Priority(1)
@ApplicationScoped
public class RelogioDeTeste implements Relogio {

    private static final LocalDate DATA_INICIAL = LocalDate.of(2025, 3, 10);

    private LocalDate hoje = DATA_INICIAL;

    @Override
    public LocalDate hoje() {
        return hoje;
    }

    public void reiniciar() {
        hoje = DATA_INICIAL;
    }

    public void avancarDias(long dias) {
        hoje = hoje.plusDays(dias);
    }
}
