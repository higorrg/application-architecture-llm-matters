package br.edu.biblioteca.api;

import br.edu.biblioteca.support.AbstractIntegrationTest;
import br.edu.biblioteca.support.RelogioDeTeste;
import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static br.edu.biblioteca.support.Fixtures.criarEmprestimo;
import static br.edu.biblioteca.support.Fixtures.criarLivro;
import static br.edu.biblioteca.support.Fixtures.criarMembro;
import static br.edu.biblioteca.support.Fixtures.devolver;
import static br.edu.biblioteca.support.Fixtures.pagarMultas;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.jupiter.api.Assertions.assertEquals;

@QuarkusTest
class PagamentoMultasApiTest extends AbstractIntegrationTest {

    @Test
    void pagamentoSemMultasRetornaZero() {
        Long membroId = criarMembro("a@x.com");

        double total = pagarMultas(membroId).then().statusCode(200).extract().jsonPath().getDouble("totalPago");

        assertEquals(0.0, total, 0.001);
    }

    @Test
    void pagamentoRetornaTotalQuitadoDasMultasPendentes() {
        Long membroId = criarMembro("a@x.com");
        Long emprestimoId = criarEmprestimo(criarLivro("3001", 1), membroId);
        RelogioDeTeste.definirHoje(LocalDate.now().plusDays(14 + 5));
        devolver(emprestimoId).then().statusCode(200);

        double total = pagarMultas(membroId).then().statusCode(200).extract().jsonPath().getDouble("totalPago");

        assertEquals(10.0, total, 0.001);
    }

    @Test
    void pagamentoDeMembroInexistenteRetorna404() {
        pagarMultas(999999L).then().statusCode(404).body("mensagem", notNullValue());
    }
}
