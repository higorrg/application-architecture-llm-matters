package br.edu.biblioteca.support;

import br.edu.biblioteca.application.port.out.RelogioPort;
import jakarta.annotation.Priority;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Alternative;

import java.time.LocalDate;

/**
 * Substitui o relógio do sistema nos testes, permitindo simular atrasos
 * sem esperar dias reais.
 */
@Alternative
@Priority(1)
@ApplicationScoped
public class RelogioDeTeste implements RelogioPort {

    private static volatile LocalDate hoje;

    public static void definirHoje(LocalDate data) {
        hoje = data;
    }

    public static void restaurar() {
        hoje = null;
    }

    @Override
    public LocalDate hoje() {
        return hoje != null ? hoje : LocalDate.now();
    }
}
