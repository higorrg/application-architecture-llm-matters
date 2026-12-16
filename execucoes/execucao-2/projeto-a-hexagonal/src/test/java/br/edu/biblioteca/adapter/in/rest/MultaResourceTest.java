package br.edu.biblioteca.adapter.in.rest;

import br.edu.biblioteca.TesteDeIntegracao;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.response.Response;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;

@QuarkusTest
class MultaResourceTest extends TesteDeIntegracao {

    @Test
    void regra6MembroComMultaPendenteNaoPodeEmprestar() {
        Long membroId = criarMembro("r6m@teste.com");
        Long emprestimoId = emprestar(criarLivro("978-M6A", 1), membroId);
        relogio.definir(LocalDate.now().plusDays(20));
        devolverResposta(emprestimoId).then().statusCode(200);

        emprestarResposta(criarLivro("978-M6B", 1), membroId)
                .then().statusCode(409).body("mensagem", containsString("membro possui multa pendente"));
    }

    @Test
    void regra6MembroPodeEmprestarNovamenteAposPagarMulta() {
        Long membroId = criarMembro("r6p@teste.com");
        Long emprestimoId = emprestar(criarLivro("978-M6C", 1), membroId);
        relogio.definir(LocalDate.now().plusDays(20));
        devolverResposta(emprestimoId).then().statusCode(200);
        pagarMultasResposta(membroId).then().statusCode(200);

        emprestarResposta(criarLivro("978-M6D", 1), membroId).then().statusCode(201);
    }

    @Test
    void regra7PagamentoQuitaTodasAsMultasPendentesDeUmaVez() {
        Long membroId = criarMembro("r7@teste.com");
        // Dois empréstimos no dia 0 (prazo dia 14). Devoluções em dias 16 e 17.
        // Multas: 2 dias x R$ 2,00 = R$ 4,00 e 3 dias x R$ 2,00 = R$ 6,00.
        Long primeiro = emprestar(criarLivro("978-M7A", 1), membroId);
        Long segundo = emprestar(criarLivro("978-M7B", 1), membroId);
        relogio.definir(LocalDate.now().plusDays(16));
        devolverResposta(primeiro).then().statusCode(200);
        relogio.definir(LocalDate.now().plusDays(17));
        devolverResposta(segundo).then().statusCode(200);

        Response pagamento = pagarMultasResposta(membroId).then().statusCode(200).extract().response();
        assertEquals(0, valorTotalPago(pagamento).compareTo(new BigDecimal("10.00")));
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
        // Dia 0: empréstimo. Dia 15: devolução com 1 dia de atraso (R$ 2,00), paga.
        Long primeiro = emprestar(criarLivro("978-M7D", 1), membroId);
        relogio.definir(LocalDate.now().plusDays(15));
        devolverResposta(primeiro).then().statusCode(200);
        pagarMultasResposta(membroId).then().statusCode(200);

        // Dia 15: prazo dia 29. Devolução no dia 31: 2 dias de atraso (R$ 4,00).
        Long segundo = emprestar(criarLivro("978-M7E", 1), membroId);
        relogio.definir(LocalDate.now().plusDays(31));
        devolverResposta(segundo).then().statusCode(200);

        Response pagamento = pagarMultasResposta(membroId).then().statusCode(200).extract().response();
        assertEquals(0, valorTotalPago(pagamento).compareTo(new BigDecimal("4.00")));
    }

    @Test
    void pagamentoDeMembroInexistenteRetornaNaoEncontrado() {
        pagarMultasResposta(999_999L).then().statusCode(404).body("mensagem", containsString("Membro"));
    }

    private BigDecimal valorTotalPago(Response resposta) {
        return new BigDecimal(resposta.jsonPath().get("totalPago").toString());
    }
}
