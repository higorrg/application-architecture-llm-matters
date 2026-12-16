package br.edu.biblioteca.support;

import jakarta.inject.Inject;
import org.junit.jupiter.api.BeforeEach;

/** Base dos testes de API: banco limpo e relógio real antes de cada teste. */
public abstract class AbstractIntegrationTest {

    @Inject
    LimpezaBanco limpezaBanco;

    @BeforeEach
    void prepararAmbiente() {
        limpezaBanco.limpar();
        RelogioDeTeste.restaurar();
    }
}
