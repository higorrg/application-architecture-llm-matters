package br.edu.biblioteca.adapter.in.rest;

import br.edu.biblioteca.TesteDeIntegracao;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.response.Response;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;

@QuarkusTest
class MultaResourceTest extends TesteDeIntegracao {

    @Test
    void regra6MembroComMultaPendenteAindaPodeEmprestar() {
        Long membroId = criarMembro("r6m@teste.com");
        Long emprestimoId = emprestar(criarLivro("978-M6A", 1), membroId);
        relogio.definir(LocalDate.now().plusDays(20));
        devolverResposta(emprestimoId).then().statusCode(200);

        emprestarResposta(criarLivro("978-M6B", 1), membroId).then().statusCode(201);
    }

    @Test
    void regra7PagamentoQuitaTodasAsMultasPendentesDeUmaVez() {
        Long membroId = criarMembro("r7@teste.com");
        // Dia 0: empréstimo, prazo dia 14. Devolução no dia 16: multa de R$ 2,00.
        Long primeiro = emprestar(criarLivro("978-M7A", 1), membroId);
        relogio.definir(LocalDate.now().plusDays(16));
        devolverResposta(primeiro).then().statusCode(200);

        // Dia 16: novo empréstimo, prazo dia 30. Devolução no dia 34: multa de R$ 4,00.
        Long segundo = emprestar(criarLivro("978-M7B", 1), membroId);
        relogio.definir(LocalDate.now().plusDays(34));
        devolverResposta(segundo).then().statusCode(200);

        Response pagamento = pagarMultasResposta(membroId).then().statusCode(200).extract().response();
        assertEquals(0, valorTotalPago(pagamento).compareTo(new BigDecimal("6.00")));
    }

    @Test
    void segundoPagamentoNaoCobraMultasJaQuitadas() {
        Long membroId = criarMembro("r7b@teste.com");
        Long emprestimoId = emprestar(criarLivro("978-M7C", 1), membroId);
        relogio.definir(LocalDate.now().plusDays(17));
        devolverResposta(emprestimoId).then().statusCode(200);
        pagarMultasResposta(membroId).then().statusCode(200);

        Response segundoPagamento = pagarMultasResposta(membroId).then().statusCode(200).extract().response();
        assertEquals(0, valorTotalPago(segundoPagamento).compareTo(BigDecimal.ZERO));
    }

    @Test
    void pagamentoSemMultasPendentesRetornaZero() {
        Long membroId = criarMembro("r7c@teste.com");
        Response resposta = pagarMultasResposta(membroId).then().statusCode(200).extract().response();
        assertEquals(0, valorTotalPago(resposta).compareTo(BigDecimal.ZERO));
    }

    @Test
    void novaMultaAposPagamentoFicaPendenteAteOProximoPagamento() {
        Long membroId = criarMembro("r7d@teste.com");
        // Dia 0: empréstimo. Dia 15: devolução com multa de R$ 1,00, depois paga.
        Long primeiro = emprestar(criarLivro("978-M7D", 1), membroId);
        relogio.definir(LocalDate.now().plusDays(15));
        devolverResposta(primeiro).then().statusCode(200);
        pagarMultasResposta(membroId).then().statusCode(200);

        // Dia 15: empréstimo com prazo dia 29. Devolução no dia 31: multa de R$ 2,00.
        Long segundo = emprestar(criarLivro("978-M7E", 1), membroId);
        relogio.definir(LocalDate.now().plusDays(31));
        devolverResposta(segundo).then().statusCode(200);

        Response pagamento = pagarMultasResposta(membroId).then().statusCode(200).extract().response();
        assertEquals(0, valorTotalPago(pagamento).compareTo(new BigDecimal("2.00")));
    }

    @Test
    void pagamentoDeMembroInexistenteRetornaNaoEncontrado() {
        pagarMultasResposta(999_999L).then().statusCode(404).body("mensagem", containsString("Membro"));
    }

    private BigDecimal valorTotalPago(Response resposta) {
        return new BigDecimal(resposta.jsonPath().get("totalPago").toString());
    }
}
