package br.edu.biblioteca.api;

import static io.restassured.RestAssured.given;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.nullValue;

import br.edu.biblioteca.suporte.ApiTeste;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

@QuarkusTest
class EmprestimoApiTest extends ApiTeste {

    /** Regra 1: só empresta com exemplar disponível, e o empréstimo consome um exemplar. */
    @Test
    void regra1_emprestimoDecrementaExemplaresDisponiveis() {
        Long livroId = criarLivro(3);

        emprestarComSucesso(livroId, criarMembro());

        assertEquals(2, exemplaresDisponiveis(livroId));
    }

    @Test
    void regra1_semExemplarDisponivelRetorna409() {
        Long livroId = criarLivro(1);
        emprestarComSucesso(livroId, criarMembro());

        emprestar(livroId, criarMembro())
                .then().statusCode(409)
                .body("mensagem", containsString("exemplares disponíveis"));
        assertEquals(0, exemplaresDisponiveis(livroId));
    }

    /** Regra 2: no máximo 3 empréstimos ativos por membro. */
    @Test
    void regra2_quartoEmprestimoAtivoRetorna409() {
        Long membroId = criarMembro();
        emprestarComSucesso(criarLivro(1), membroId);
        emprestarComSucesso(criarLivro(1), membroId);
        emprestarComSucesso(criarLivro(1), membroId);

        emprestar(criarLivro(1), membroId)
                .then().statusCode(409)
                .body("mensagem", containsString("limite de 3"));
    }

    @Test
    void regra2_devolucaoLiberaNovoEmprestimo() {
        Long membroId = criarMembro();
        Long primeiro = emprestarComSucesso(criarLivro(1), membroId);
        emprestarComSucesso(criarLivro(1), membroId);
        emprestarComSucesso(criarLivro(1), membroId);
        devolver(primeiro).then().statusCode(200);

        emprestar(criarLivro(1), membroId).then().statusCode(201);
    }

    /** Regra 3: membro com empréstimo atrasado não pode emprestar. */
    @Test
    void regra3_membroComEmprestimoAtrasadoNaoPodeEmprestar() {
        Long membroId = criarMembro();
        emprestarComSucesso(criarLivro(1), membroId);
        relogio.avancarDias(15);

        emprestar(criarLivro(1), membroId)
                .then().statusCode(409)
                .body("mensagem", containsString("atrasado"));
    }

    @Test
    void regra3_noDiaPrevistoDaDevolucaoAindaPodeEmprestar() {
        Long membroId = criarMembro();
        emprestarComSucesso(criarLivro(1), membroId);
        relogio.avancarDias(14);

        emprestar(criarLivro(1), membroId).then().statusCode(201);
    }

    /** Regra 4: devolução registra a data e libera um exemplar. */
    @Test
    void regra4_devolucaoRegistraDataERestauraExemplar() {
        Long livroId = criarLivro(2);
        Long emprestimoId = emprestarComSucesso(livroId, criarMembro());
        relogio.avancarDias(3);

        devolver(emprestimoId)
                .then().statusCode(200)
                .body("dataDevolucao", is(relogio.hoje().toString()));
        assertEquals(2, exemplaresDisponiveis(livroId));
    }

    /** Regra 5: R$ 2,00 por dia de atraso, com teto de R$ 20,00; no prazo a multa é zero. */
    @Test
    void regra5_devolucaoAtrasadaCobraDoisReaisPorDia() {
        Long emprestimoId = emprestarComSucesso(criarLivro(1), criarMembro());
        relogio.avancarDias(17);

        assertValor(devolver(emprestimoId).then().statusCode(200).extract().jsonPath().get("multa"), "6.00");
    }

    @Test
    void regra5_multaRespeitaTetoDeVinteReais() {
        Long emprestimoId = emprestarComSucesso(criarLivro(1), criarMembro());
        relogio.avancarDias(14 + 40);

        assertValor(devolver(emprestimoId).then().statusCode(200).extract().jsonPath().get("multa"), "20.00");
    }

    @Test
    void regra5_devolucaoNoPrazoTemMultaZero() {
        Long emprestimoId = emprestarComSucesso(criarLivro(1), criarMembro());
        relogio.avancarDias(14);

        assertValor(devolver(emprestimoId).then().statusCode(200).extract().jsonPath().get("multa"), "0.00");
    }

    /** Regra 6: membro com multa pendente não pode emprestar, até pagar. */
    @Test
    void regra6_membroComMultaPendenteRecebe409AoEmprestar() {
        Long membroId = criarMembro();
        Long emprestimoId = emprestarComSucesso(criarLivro(1), membroId);
        relogio.avancarDias(16);
        devolver(emprestimoId).then().statusCode(200);

        emprestar(criarLivro(1), membroId)
                .then().statusCode(409)
                .body("mensagem", is("membro possui multa pendente"));
    }

    @Test
    void regra6_aposPagamentoDaMultaMembroVoltaAEmprestar() {
        Long membroId = criarMembro();
        Long emprestimoId = emprestarComSucesso(criarLivro(1), membroId);
        relogio.avancarDias(16);
        devolver(emprestimoId).then().statusCode(200);
        pagarMultas(membroId).then().statusCode(200);

        emprestar(criarLivro(1), membroId).then().statusCode(201);
    }

    /** Regra 7: pagar multas quita todas as pendentes de uma vez. */
    @Test
    void regra7_pagamentoQuitaTodasAsMultasPendentes() {
        Long membroId = criarMembro();
        Long primeiro = emprestarComSucesso(criarLivro(1), membroId);
        Long segundo = emprestarComSucesso(criarLivro(1), membroId);
        relogio.avancarDias(16);
        devolver(primeiro).then().statusCode(200);
        devolver(segundo).then().statusCode(200);

        Response pagamento = pagarMultas(membroId);
        pagamento.then().statusCode(200);
        assertValor(pagamento.jsonPath().get("totalPago"), "8.00");
    }

    @Test
    void regra7_segundoPagamentoNaoTemMultaPendente() {
        Long membroId = criarMembro();
        Long emprestimoId = emprestarComSucesso(criarLivro(1), membroId);
        relogio.avancarDias(16);
        devolver(emprestimoId).then().statusCode(200);
        pagarMultas(membroId).then().statusCode(200);

        Response segundoPagamento = pagarMultas(membroId);
        segundoPagamento.then().statusCode(200);
        assertValor(segundoPagamento.jsonPath().get("totalPago"), "0.00");
    }

    @Test
    void emprestarComCorpoVazioRetorna400() {
        given().contentType(ContentType.JSON).post("/emprestimos")
                .then().statusCode(400)
                .body("mensagem", containsString("obrigatórios"));
    }

    @Test
    void emprestarComLivroInexistenteRetorna404() {
        emprestar(-1L, criarMembro())
                .then().statusCode(404)
                .body("mensagem", containsString("Livro"));
    }

    @Test
    void emprestarComMembroInexistenteRetorna404() {
        emprestar(criarLivro(1), -1L)
                .then().statusCode(404)
                .body("mensagem", containsString("Membro"));
    }

    @Test
    void devolverEmprestimoInexistenteRetorna404() {
        devolver(-1L).then().statusCode(404);
    }

    @Test
    void devolverDuasVezesRetorna409() {
        Long emprestimoId = emprestarComSucesso(criarLivro(1), criarMembro());
        devolver(emprestimoId).then().statusCode(200);

        devolver(emprestimoId)
                .then().statusCode(409)
                .body("mensagem", containsString("já foi devolvido"));
    }

    @Test
    void listaEmprestimosRegistrados() {
        Long emprestimoId = emprestarComSucesso(criarLivro(1), criarMembro());

        given().get("/emprestimos")
                .then().statusCode(200)
                .body("id", hasItem(emprestimoId.intValue()));
    }

    @Test
    void emprestimoNovoTemDatasCalculadasEMultaNula() {
        Long livroId = criarLivro(1);
        Long membroId = criarMembro();

        Map<String, Object> corpo = new HashMap<>();
        corpo.put("livroId", livroId);
        corpo.put("membroId", membroId);
        given().contentType(ContentType.JSON).body(corpo).post("/emprestimos")
                .then().statusCode(201)
                .body("dataEmprestimo", is(relogio.hoje().toString()))
                .body("dataPrevistaDevolucao", is(relogio.hoje().plusDays(14).toString()))
                .body("dataDevolucao", nullValue())
                .body("multa", nullValue());
    }
}
