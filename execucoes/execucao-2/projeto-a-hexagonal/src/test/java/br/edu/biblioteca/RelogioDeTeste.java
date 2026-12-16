package br.edu.biblioteca;

import br.edu.biblioteca.application.port.out.Relogio;
import jakarta.annotation.Priority;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Alternative;

import java.time.LocalDate;

/** Substitui o relógio do sistema nos testes para simular atrasos sem esperar dias. */
@ApplicationScoped
@Alternative
@Priority(1)
public class RelogioDeTeste implements Relogio {

    private LocalDate hoje = LocalDate.now();

    @Override
    public synchronized LocalDate hoje() {
        return hoje;
    }

    public synchronized void definir(LocalDate data) {
        this.hoje = data;
    }
}
