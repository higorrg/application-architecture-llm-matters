package br.edu.biblioteca.adapter.out.relogio;

import br.edu.biblioteca.application.port.out.Relogio;
import jakarta.enterprise.context.ApplicationScoped;

import java.time.LocalDate;

@ApplicationScoped
public class RelogioSistema implements Relogio {

    @Override
    public LocalDate hoje() {
        return LocalDate.now();
    }
}
