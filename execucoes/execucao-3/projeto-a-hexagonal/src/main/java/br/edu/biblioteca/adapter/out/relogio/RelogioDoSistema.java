package br.edu.biblioteca.adapter.out.relogio;

import br.edu.biblioteca.application.port.out.RelogioPort;
import jakarta.enterprise.context.ApplicationScoped;

import java.time.LocalDate;

@ApplicationScoped
public class RelogioDoSistema implements RelogioPort {

    @Override
    public LocalDate hoje() {
        return LocalDate.now();
    }
}
