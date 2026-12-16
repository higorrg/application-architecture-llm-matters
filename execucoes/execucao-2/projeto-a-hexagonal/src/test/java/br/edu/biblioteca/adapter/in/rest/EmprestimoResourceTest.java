package br.edu.biblioteca.adapter.in.rest;

import br.edu.biblioteca.TesteDeIntegracao;
import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.nullValue;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.jupiter.api.Assertions.assertEquals;

@QuarkusTest
class EmprestimoResourceTest extends TesteDeIntegracao {

    @Test
    void emprestaLivroDisponivelERegistraPrazoDeQuatorzeDias() {
        Long livroId = criarLivro("978-E1", 2);
        Long membroId = criarMembro("e1@teste.com");
        LocalDate hoje = LocalDate.now();

        emprestarResposta(livroId, membroId)
                .then()
                .statusCode(201)
                .body("livroId", equalTo(livroId.intValue()))
                .body("membroId", equalTo(membroId.intValue()))
                .body("dataEmprestimo", equalTo(hoje.toString()))
                .body("dataPrevistaDevolucao", equalTo(hoje.plusDays(14).toString()))
                .body("dataDevolucao", nullValue())
                .body("multa", nullValue());
    }

    @Test
    void emprestimoDecrementaExemplaresDisponiveis() {
        Long livroId = criarLivro("978-E2", 2);
        emprestar(livroId, criarMembro("e2@teste.com"));
        buscarLivro(livroId).then().body("exemplaresDisponiveis", equalTo(1));
    }

    @Test
    void regra1ImpedeEmprestimoDeLivroSemExemplarDisponivel() {
        Long livroId = criarLivro("978-R1", 1);
        emprestar(livroId, criarMembro("r1a@teste.com"));

        emprestarResposta(livroId, criarMembro("r1b@teste.com"))
                .then().statusCode(409).body("mensagem", containsString("disponíveis"));
    }

    @Test
    void regra1PermiteEmprestarNovamenteAposDevolucao() {
        Long livroId = criarLivro("978-R1B", 1);
        Long primeiro = emprestar(livroId, criarMembro("r1c@teste.com"));
        devolverResposta(primeiro).then().statusCode(200);

        emprestarResposta(livroId, criarMembro("r1d@teste.com")).then().statusCode(201);
    }

    @Test
    void regra2ImpedeMaisDeTresEmprestimosAtivosDoMesmoMembro() {
        Long membroId = criarMembro("r2@teste.com");
        emprestar(criarLivro("978-R2A", 1), membroId);
        emprestar(criarLivro("978-R2B", 1), membroId);
        emprestar(criarLivro("978-R2C", 1), membroId);

        emprestarResposta(criarLivro("978-R2D", 1), membroId)
                .then().statusCode(409).body("mensagem", containsString("3 empréstimos ativos"));
    }

    @Test
    void regra2PermiteNovoEmprestimoAposDevolucaoDeUmDosAtivos() {
        Long membroId = criarMembro("r2b@teste.com");
        Long primeiro = emprestar(criarLivro("978-R2E", 1), membroId);
        emprestar(criarLivro("978-R2F", 1), membroId);
        emprestar(criarLivro("978-R2G", 1), membroId);
        devolverResposta(primeiro).then().statusCode(200);

        emprestarResposta(criarLivro("978-R2H", 1), membroId).then().statusCode(201);
    }

    @Test
    void regra3ImpedeNovoEmprestimoComAtrasoAtivo() {
        Long membroId = criarMembro("r3@teste.com");
        emprestar(criarLivro("978-R3A", 1), membroId);
        relogio.definir(LocalDate.now().plusDays(15));

        emprestarResposta(criarLivro("978-R3B", 1), membroId)
                .then().statusCode(409).body("mensagem", containsString("atraso"));
    }

    @Test
    void regra3NaoBloqueiaNoUltimoDiaDoPrazo() {
        Long membroId = criarMembro("r3b@teste.com");
        emprestar(criarLivro("978-R3C", 1), membroId);
        relogio.definir(LocalDate.now().plusDays(14));

        emprestarResposta(criarLivro("978-R3D", 1), membroId).then().statusCode(201);
    }

    @Test
    void regra3DeixaDePrevalecerAposDevolucaoDoAtrasado() {
        Long membroId = criarMembro("r3c@teste.com");
        Long atrasado = emprestar(criarLivro("978-R3E", 1), membroId);
        relogio.definir(LocalDate.now().plusDays(20));
        devolverResposta(atrasado).then().statusCode(200);
        pagarMultasResposta(membroId).then().statusCode(200);

        emprestarResposta(criarLivro("978-R3F", 1), membroId).then().statusCode(201);
    }

    @Test
    void regra4DevolucaoRegistraDataEAumentaDisponiveis() {
        Long livroId = criarLivro("978-R4", 1);
        Long emprestimoId = emprestar(livroId, criarMembro("r4@teste.com"));

        devolverResposta(emprestimoId)
                .then()
                .statusCode(200)
                .body("dataDevolucao", equalTo(LocalDate.now().toString()))
                .body("multa", notNullValue());

        buscarLivro(livroId).then().body("exemplaresDisponiveis", equalTo(1));
    }

    @Test
    void devolucaoNoPrazoGeraMultaZero() {
        Long emprestimoId = emprestar(criarLivro("978-R5A", 1), criarMembro("r5a@teste.com"));
        relogio.definir(LocalDate.now().plusDays(14));

        BigDecimal multa = multaDe(devolverResposta(emprestimoId).then().statusCode(200).extract().response());
        assertEquals(0, multa.compareTo(BigDecimal.ZERO));
    }

    @Test
    void regra5DevolucaoAtrasadaCobraDoisReaisPorDiaDeAtraso() {
        Long emprestimoId = emprestar(criarLivro("978-R5B", 1), criarMembro("r5b@teste.com"));
        relogio.definir(LocalDate.now().plusDays(17));

        BigDecimal multa = multaDe(devolverResposta(emprestimoId).then().statusCode(200).extract().response());
        assertEquals(0, multa.compareTo(new BigDecimal("6.00")));
    }

    @Test
    void regra5MultaTemTetoDeVinteReais() {
        Long emprestimoId = emprestar(criarLivro("978-R5C", 1), criarMembro("r5c@teste.com"));
        relogio.definir(LocalDate.now().plusDays(14 + 120));

        BigDecimal multa = multaDe(devolverResposta(emprestimoId).then().statusCode(200).extract().response());
        assertEquals(0, multa.compareTo(new BigDecimal("20.00")));
    }

    @Test
    void regra5UmDiaDeAtrasoGeraDoisReais() {
        Long emprestimoId = emprestar(criarLivro("978-R5D", 1), criarMembro("r5d@teste.com"));
        relogio.definir(LocalDate.now().plusDays(15));

        BigDecimal multa = multaDe(devolverResposta(emprestimoId).then().statusCode(200).extract().response());
        assertEquals(0, multa.compareTo(new BigDecimal("2.00")));
    }

    @Test
    void devolucaoDeEmprestimoJaDevolvidoRetornaConflito() {
        Long emprestimoId = emprestar(criarLivro("978-R6", 1), criarMembro("r6@teste.com"));
        devolverResposta(emprestimoId).then().statusCode(200);

        devolverResposta(emprestimoId).then().statusCode(409).body("mensagem", containsString("já foi devolvido"));
    }

    @Test
    void devolucaoDeEmprestimoInexistenteRetornaNaoEncontrado() {
        devolverResposta(999_999L).then().statusCode(404);
    }

    @Test
    void emprestarRejeitaCorpoSemLivroId() {
        Map<String, Object> corpo = new HashMap<>();
        corpo.put("membroId", criarMembro("sem-livro@teste.com"));
        given().contentType("application/json").body(corpo).when().post("/emprestimos")
                .then().statusCode(400);
    }

    @Test
    void emprestarRejeitaCorpoSemMembroId() {
        Map<String, Object> corpo = new HashMap<>();
        corpo.put("livroId", criarLivro("978-SEMM", 1));
        given().contentType("application/json").body(corpo).when().post("/emprestimos")
                .then().statusCode(400);
    }

    @Test
    void emprestarRetornaNaoEncontradoParaLivroInexistente() {
        emprestarResposta(999_999L, criarMembro("nl@teste.com"))
                .then().statusCode(404).body("mensagem", containsString("Livro"));
    }

    @Test
    void emprestarRetornaNaoEncontradoParaMembroInexistente() {
        emprestarResposta(criarLivro("978-NM", 1), 999_999L)
                .then().statusCode(404).body("mensagem", containsString("Membro"));
    }

    @Test
    void listaEmprestimos() {
        Long livroId = criarLivro("978-LST", 2);
        Long membroId = criarMembro("lst@teste.com");
        emprestar(livroId, membroId);
        emprestar(livroId, membroId);
        given().when().get("/emprestimos").then().statusCode(200).body("$", hasSize(2));
    }

    @Test
    void emprestimoNaoAlteraDisponiveisQuandoRecusado() {
        Long livroId = criarLivro("978-NAO", 1);
        emprestar(livroId, criarMembro("nao1@teste.com"));
        emprestarResposta(livroId, criarMembro("nao2@teste.com")).then().statusCode(409);
        buscarLivro(livroId).then().body("exemplaresDisponiveis", equalTo(0));
    }

    private BigDecimal multaDe(io.restassured.response.Response resposta) {
        Object valor = resposta.jsonPath().get("multa");
        return new BigDecimal(valor.toString());
    }
}
