package br.edu.biblioteca.api;

import br.edu.biblioteca.support.AbstractIntegrationTest;
import br.edu.biblioteca.support.RelogioDeTeste;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static br.edu.biblioteca.support.Fixtures.criarEmprestimo;
import static br.edu.biblioteca.support.Fixtures.criarLivro;
import static br.edu.biblioteca.support.Fixtures.criarMembro;
import static br.edu.biblioteca.support.Fixtures.devolver;
import static br.edu.biblioteca.support.Fixtures.emprestar;
import static br.edu.biblioteca.support.Fixtures.livro;
import static br.edu.biblioteca.support.Fixtures.pagarMultas;
import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.junit.jupiter.api.Assertions.assertEquals;

/** Uma seção por regra de negócio da especificação (regras 1 a 9), exercitadas pela API. */
@QuarkusTest
class RegrasDeNegocioTest extends AbstractIntegrationTest {

    @Test
    void regra1_naoEmprestaLivroSemExemplarDisponivel() {
        Long livroId = criarLivro("111", 1);
        emprestar(livroId, criarMembro("a@x.com")).then().statusCode(201);

        emprestar(livroId, criarMembro("b@x.com")).then().statusCode(409);

        given().when().get("/livros/{id}", livroId).then()
                .body("exemplaresDisponiveis", equalTo(0));
    }

    @Test
    void regra1_emprestimoDiminuiDisponiveisEmUm() {
        Long livroId = criarLivro("112", 3);

        criarEmprestimo(livroId, criarMembro("a@x.com"));

        given().when().get("/livros/{id}", livroId).then()
                .body("exemplaresDisponiveis", equalTo(2));
    }

    @Test
    void regra2_membroNaoPodeTerMaisDeTresEmprestimosAtivos() {
        Long membroId = criarMembro("a@x.com");
        criarEmprestimo(criarLivro("201", 1), membroId);
        criarEmprestimo(criarLivro("202", 1), membroId);
        criarEmprestimo(criarLivro("203", 1), membroId);
        Long quartoLivro = criarLivro("204", 1);

        emprestar(quartoLivro, membroId).then().statusCode(409);
    }

    @Test
    void regra2_devolucaoLiberaVagaParaNovoEmprestimo() {
        Long membroId = criarMembro("a@x.com");
        Long primeiro = criarEmprestimo(criarLivro("211", 1), membroId);
        criarEmprestimo(criarLivro("212", 1), membroId);
        criarEmprestimo(criarLivro("213", 1), membroId);
        devolver(primeiro).then().statusCode(200);

        emprestar(criarLivro("214", 1), membroId).then().statusCode(201);
    }

    @Test
    void regra3_membroComEmprestimoAtrasadoNaoPodeEmprestarNovamente() {
        Long membroId = criarMembro("a@x.com");
        criarEmprestimo(criarLivro("301", 1), membroId);
        RelogioDeTeste.definirHoje(LocalDate.now().plusDays(15));

        emprestar(criarLivro("302", 1), membroId).then().statusCode(409);
    }

    @Test
    void regra3_noUltimoDiaDoPrazoOMembroAindaPodeEmprestar() {
        Long membroId = criarMembro("a@x.com");
        criarEmprestimo(criarLivro("311", 1), membroId);
        RelogioDeTeste.definirHoje(LocalDate.now().plusDays(14));

        emprestar(criarLivro("312", 1), membroId).then().statusCode(201);
    }

    @Test
    void regra4_devolucaoRegistraDataEAumentaDisponiveis() {
        Long livroId = criarLivro("401", 1);
        Long emprestimoId = criarEmprestimo(livroId, criarMembro("a@x.com"));

        devolver(emprestimoId).then()
                .statusCode(200)
                .body("dataDevolucao", equalTo(LocalDate.now().toString()));

        given().when().get("/livros/{id}", livroId).then()
                .body("exemplaresDisponiveis", equalTo(1));
    }

    @Test
    void regra5_devolucaoNoPrazoGeraMultaZero() {
        Long emprestimoId = criarEmprestimo(criarLivro("501", 1), criarMembro("a@x.com"));

        double multa = devolver(emprestimoId).then().statusCode(200)
                .extract().jsonPath().getDouble("multa");

        assertEquals(0.0, multa, 0.001);
    }

    @Test
    void regra5_devolucaoAtrasadaCobraDoisReaisPorDia() {
        Long emprestimoId = criarEmprestimo(criarLivro("502", 1), criarMembro("a@x.com"));
        RelogioDeTeste.definirHoje(LocalDate.now().plusDays(14 + 3));

        double multa = devolver(emprestimoId).then().statusCode(200)
                .extract().jsonPath().getDouble("multa");

        assertEquals(6.0, multa, 0.001);
    }

    @Test
    void regra5_multaRespeitaTetoDeVinteReais() {
        Long emprestimoId = criarEmprestimo(criarLivro("503", 1), criarMembro("a@x.com"));
        RelogioDeTeste.definirHoje(LocalDate.now().plusDays(14 + 200));

        double multa = devolver(emprestimoId).then().statusCode(200)
                .extract().jsonPath().getDouble("multa");

        assertEquals(20.0, multa, 0.001);
    }

    @Test
    void regra6_membroComMultaPendenteNaoPodeEmprestar() {
        Long membroId = criarMembro("a@x.com");
        Long emprestimoId = criarEmprestimo(criarLivro("601", 1), membroId);
        RelogioDeTeste.definirHoje(LocalDate.now().plusDays(14 + 2));
        devolver(emprestimoId).then().statusCode(200).body("multaPaga", equalTo(false));

        emprestar(criarLivro("602", 1), membroId).then()
                .statusCode(409)
                .body("mensagem", equalTo("membro possui multa pendente"));
    }

    @Test
    void regra6_pagarMultaLiberaNovoEmprestimo() {
        Long membroId = criarMembro("a@x.com");
        Long emprestimoId = criarEmprestimo(criarLivro("603", 1), membroId);
        RelogioDeTeste.definirHoje(LocalDate.now().plusDays(14 + 2));
        devolver(emprestimoId).then().statusCode(200);
        pagarMultas(membroId).then().statusCode(200);

        emprestar(criarLivro("604", 1), membroId).then().statusCode(201);
    }

    @Test
    void regra7_pagamentoQuitaTodasAsMultasPendentesDeUmaVez() {
        Long membroId = criarMembro("a@x.com");
        Long primeiro = criarEmprestimo(criarLivro("701", 1), membroId);
        Long segundo = criarEmprestimo(criarLivro("702", 1), membroId);
        RelogioDeTeste.definirHoje(LocalDate.now().plusDays(14 + 3));
        devolver(primeiro).then().statusCode(200);
        devolver(segundo).then().statusCode(200);

        double total = pagarMultas(membroId).then().statusCode(200)
                .extract().jsonPath().getDouble("totalPago");

        assertEquals(12.0, total, 0.001);
        List<Boolean> pagas = given().when().get("/emprestimos").then().statusCode(200)
                .extract().jsonPath().getList("multaPaga", Boolean.class);
        assertEquals(List.of(true, true), pagas);
    }

    @Test
    void regra7_segundoPagamentoSemPendenciasRetornaZero() {
        Long membroId = criarMembro("a@x.com");
        Long emprestimoId = criarEmprestimo(criarLivro("711", 1), membroId);
        RelogioDeTeste.definirHoje(LocalDate.now().plusDays(14 + 1));
        devolver(emprestimoId).then().statusCode(200);
        pagarMultas(membroId).then().statusCode(200);

        double total = pagarMultas(membroId).then().statusCode(200)
                .extract().jsonPath().getDouble("totalPago");

        assertEquals(0.0, total, 0.001);
    }

    @Test
    void regra8_livroComEmprestimoAtivoNaoPodeSerExcluido() {
        Long livroId = criarLivro("801", 1);
        criarEmprestimo(livroId, criarMembro("a@x.com"));

        given().when().delete("/livros/{id}", livroId).then().statusCode(409);
    }

    @Test
    void regra8_livroSemEmprestimoAtivoPodeSerExcluidoAposDevolucao() {
        Long livroId = criarLivro("802", 1);
        Long emprestimoId = criarEmprestimo(livroId, criarMembro("a@x.com"));
        devolver(emprestimoId).then().statusCode(200);

        given().when().delete("/livros/{id}", livroId).then().statusCode(204);
    }

    @Test
    void regra9_totalNaoPodeSerReduzidoAbaixoDosEmprestimosAtivos() {
        Long livroId = criarLivro("901", 3);
        criarEmprestimo(livroId, criarMembro("a@x.com"));
        criarEmprestimo(livroId, criarMembro("b@x.com"));

        given().contentType(ContentType.JSON).body(livro("901", 1))
                .when().put("/livros/{id}", livroId)
                .then().statusCode(409);
    }

    @Test
    void regra9_totalIgualAoNumeroDeEmprestimosAtivosEhPermitido() {
        Long livroId = criarLivro("902", 3);
        criarEmprestimo(livroId, criarMembro("a@x.com"));
        criarEmprestimo(livroId, criarMembro("b@x.com"));

        given().contentType(ContentType.JSON).body(livro("902", 2))
                .when().put("/livros/{id}", livroId)
                .then().statusCode(200)
                .body("totalExemplares", equalTo(2))
                .body("exemplaresDisponiveis", equalTo(0));
    }

    @Test
    void regra9_reducaoRespeitaApenasEmprestimosAtivos() {
        Long livroId = criarLivro("903", 3);
        Long devolvido = criarEmprestimo(livroId, criarMembro("a@x.com"));
        criarEmprestimo(livroId, criarMembro("b@x.com"));
        devolver(devolvido).then().statusCode(200);

        given().contentType(ContentType.JSON).body(Map.of("titulo", "Clean Code",
                        "autor", "Robert C. Martin", "isbn", "903", "totalExemplares", 1))
                .when().put("/livros/{id}", livroId)
                .then().statusCode(200)
                .body("exemplaresDisponiveis", equalTo(0));
    }
}
