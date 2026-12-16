package br.edu.biblioteca.adaptador.saida.tempo;

import br.edu.biblioteca.application.porta.saida.Relogio;
import jakarta.enterprise.context.ApplicationScoped;

import java.time.LocalDate;

@ApplicationScoped
public class RelogioSistema implements Relogio {

    @Override
    public LocalDate hoje() {
        return LocalDate.now();
    }
}
