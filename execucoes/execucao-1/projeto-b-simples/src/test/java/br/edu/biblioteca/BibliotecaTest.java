package br.edu.biblioteca;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.nullValue;

import io.quarkus.narayana.jta.QuarkusTransaction;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import io.restassured.response.ValidatableResponse;
import java.time.LocalDate;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;

@QuarkusTest
public class BibliotecaTest {

    // ---------- helpers ----------

    static String sufixo() {
        return UUID.randomUUID().toString().substring(0, 8);
    }

    static Map<String, Object> livroBody(String isbn, int total) {
        return Map.of("titulo", "Titulo", "autor", "Autor", "isbn", isbn, "totalExemplares", total);
    }

    static Map<String, Object> membroBody(String email) {
        return Map.of("nome", "Nome", "email", email);
    }

    static long criarLivro(int total) {
        return given().contentType(ContentType.JSON).body(livroBody("ISBN-" + sufixo(), total))
                .post("/livros").then().statusCode(201).extract().jsonPath().getLong("id");
    }

    static long criarMembro() {
        return given().contentType(ContentType.JSON).body(membroBody("m" + sufixo() + "@x.com"))
                .post("/membros").then().statusCode(201).extract().jsonPath().getLong("id");
    }

    static ValidatableResponse emprestar(long livroId, long membroId) {
        return given().contentType(ContentType.JSON)
                .body(Map.of("livroId", livroId, "membroId", membroId))
                .post("/emprestimos").then();
    }

    static long emprestarOk(long livroId, long membroId) {
        return emprestar(livroId, membroId).statusCode(201).extract().jsonPath().getLong("id");
    }

    static void devolver(long emprestimoId) {
        given().post("/emprestimos/" + emprestimoId + "/devolucao").then().statusCode(200);
    }

    static int disponiveis(long livroId) {
        return given().get("/livros/" + livroId).then().statusCode(200).extract().jsonPath().getInt("exemplaresDisponiveis");
    }

    /** Faz o empréstimo ficar atrasado em {@code dias} dias (data prevista = hoje - dias). */
    static void atrasar(long emprestimoId, int dias) {
        QuarkusTransaction.requiringNew().run(() ->
                Emprestimo.update("dataPrevistaDevolucao = ?1 where id = ?2",
                        LocalDate.now().minusDays(dias), emprestimoId));
    }

    // ---------- livros: CRUD e erros ----------

    @Test
    void criaLivroComExemplaresDisponiveisIgualAoTotal() {
        given().contentType(ContentType.JSON).body(livroBody("ISBN-" + sufixo(), 3))
                .post("/livros").then().statusCode(201)
                .body("id", notNullValue())
                .body("titulo", equalTo("Titulo"))
                .body("totalExemplares", equalTo(3))
                .body("exemplaresDisponiveis", equalTo(3));
    }

    @Test
    void criarLivroComDadosInvalidosRetorna400() {
        given().contentType(ContentType.JSON).body(Map.of("titulo", "  ", "autor", "A", "isbn", "1", "totalExemplares", 1))
                .post("/livros").then().statusCode(400).body("mensagem", notNullValue());
        given().contentType(ContentType.JSON).body(Map.of("titulo", "T", "autor", "A", "isbn", "1", "totalExemplares", 0))
                .post("/livros").then().statusCode(400);
        given().contentType(ContentType.JSON).body(Map.of("titulo", "T", "autor", "A", "isbn", "1"))
                .post("/livros").then().statusCode(400);
        given().contentType(ContentType.JSON).body("{}")
                .post("/livros").then().statusCode(400);
    }

    @Test
    void criarLivroComIsbnDuplicadoRetorna409() {
        String isbn = "ISBN-" + sufixo();
        given().contentType(ContentType.JSON).body(livroBody(isbn, 1)).post("/livros").then().statusCode(201);
        given().contentType(ContentType.JSON).body(livroBody(isbn, 1))
                .post("/livros").then().statusCode(409).body("mensagem", notNullValue());
    }

    @Test
    void listaLivros() {
        long id = criarLivro(1);
        given().get("/livros").then().statusCode(200).body("id", hasItem((int) id));
    }

    @Test
    void buscaLivroPorIdEInexistente() {
        long id = criarLivro(1);
        given().get("/livros/" + id).then().statusCode(200).body("id", equalTo((int) id));
        given().get("/livros/999999999").then().statusCode(404).body("mensagem", notNullValue());
    }

    @Test
    void atualizaLivro() {
        long id = criarLivro(2);
        String novoIsbn = "NOVO-" + sufixo();
        given().contentType(ContentType.JSON)
                .body(Map.of("titulo", "Novo", "autor", "Outro", "isbn", novoIsbn, "totalExemplares", 5))
                .put("/livros/" + id).then().statusCode(200)
                .body("titulo", equalTo("Novo"))
                .body("totalExemplares", equalTo(5))
                .body("exemplaresDisponiveis", equalTo(5));
    }

    @Test
    void atualizarLivroComErrosRetorna400_404_409() {
        long id = criarLivro(2);
        String outroIsbn = "ISBN-" + sufixo();
        given().contentType(ContentType.JSON).body(livroBody(outroIsbn, 1)).post("/livros").then().statusCode(201);

        given().contentType(ContentType.JSON).body(Map.of("titulo", "", "autor", "A", "isbn", "X", "totalExemplares", 1))
                .put("/livros/" + id).then().statusCode(400);
        given().contentType(ContentType.JSON).body(livroBody("QUALQUER-" + sufixo(), 1))
                .put("/livros/999999999").then().statusCode(404);
        given().contentType(ContentType.JSON).body(livroBody(outroIsbn, 2))
                .put("/livros/" + id).then().statusCode(409);
    }

    @Test
    void atualizarLivroMantendoOMesmoIsbnNaoConflita() {
        String isbn = "ISBN-" + sufixo();
        long id = given().contentType(ContentType.JSON).body(livroBody(isbn, 1))
                .post("/livros").then().statusCode(201).extract().jsonPath().getLong("id");
        given().contentType(ContentType.JSON).body(livroBody(isbn, 2))
                .put("/livros/" + id).then().statusCode(200);
    }

    @Test
    void excluiLivroSemEmprestimoAtivo() {
        long id = criarLivro(1);
        given().delete("/livros/" + id).then().statusCode(204);
        given().get("/livros/" + id).then().statusCode(404);
    }

    @Test
    void excluirLivroInexistenteRetorna404() {
        given().delete("/livros/999999999").then().statusCode(404);
    }

    // ---------- membros: CRUD e erros ----------

    @Test
    void criaMembro() {
        given().contentType(ContentType.JSON).body(membroBody("a" + sufixo() + "@x.com"))
                .post("/membros").then().statusCode(201).body("id", notNullValue()).body("nome", equalTo("Nome"));
    }

    @Test
    void criarMembroComDadosInvalidosRetorna400() {
        given().contentType(ContentType.JSON).body(Map.of("nome", "", "email", "a@x.com"))
                .post("/membros").then().statusCode(400);
        given().contentType(ContentType.JSON).body(Map.of("nome", "N"))
                .post("/membros").then().statusCode(400);
    }

    @Test
    void criarMembroComEmailDuplicadoRetorna409() {
        String email = "dup" + sufixo() + "@x.com";
        given().contentType(ContentType.JSON).body(membroBody(email)).post("/membros").then().statusCode(201);
        given().contentType(ContentType.JSON).body(membroBody(email)).post("/membros").then().statusCode(409);
    }

    @Test
    void listaEBuscaMembros() {
        long id = criarMembro();
        given().get("/membros").then().statusCode(200).body("id", hasItem((int) id));
        given().get("/membros/" + id).then().statusCode(200).body("id", equalTo((int) id));
        given().get("/membros/999999999").then().statusCode(404);
    }

    @Test
    void atualizaMembro() {
        long id = criarMembro();
        given().contentType(ContentType.JSON).body(Map.of("nome", "Novo", "email", "novo" + sufixo() + "@x.com"))
                .put("/membros/" + id).then().statusCode(200).body("nome", equalTo("Novo"));
    }

    @Test
    void atualizarMembroComErrosRetorna400_404_409() {
        long id = criarMembro();
        String outroEmail = "outro" + sufixo() + "@x.com";
        given().contentType(ContentType.JSON).body(membroBody(outroEmail)).post("/membros").then().statusCode(201);

        given().contentType(ContentType.JSON).body(Map.of("nome", "", "email", "a@x.com"))
                .put("/membros/" + id).then().statusCode(400);
        given().contentType(ContentType.JSON).body(membroBody("q@x.com"))
                .put("/membros/999999999").then().statusCode(404);
        given().contentType(ContentType.JSON).body(membroBody(outroEmail))
                .put("/membros/" + id).then().statusCode(409);
    }

    @Test
    void excluiMembroSemEmprestimoAtivo() {
        long id = criarMembro();
        given().delete("/membros/" + id).then().statusCode(204);
        given().get("/membros/" + id).then().statusCode(404);
        given().delete("/membros/999999999").then().statusCode(404);
    }

    @Test
    void excluirMembroComEmprestimoAtivoRetorna409() {
        long livro = criarLivro(1);
        long membro = criarMembro();
        emprestarOk(livro, membro);
        given().delete("/membros/" + membro).then().statusCode(409);
    }

    // ---------- Regra 1: exemplar disponível ----------

    @Test
    void regra1_emprestimoDecrementaDisponiveisEAcabaEmConflito() {
        long livro = criarLivro(1);
        long m1 = criarMembro();
        long m2 = criarMembro();
        emprestarOk(livro, m1);
        org.junit.jupiter.api.Assertions.assertEquals(0, disponiveis(livro));
        emprestar(livro, m2).statusCode(409).body("mensagem", notNullValue());
    }

    @Test
    void emprestimoCriaDatasCorretas() {
        long livro = criarLivro(1);
        long membro = criarMembro();
        LocalDate hoje = LocalDate.now();
        emprestar(livro, membro).statusCode(201)
                .body("dataEmprestimo", equalTo(hoje.toString()))
                .body("dataPrevistaDevolucao", equalTo(hoje.plusDays(14).toString()))
                .body("dataDevolucao", nullValue())
                .body("multa", nullValue());
    }

    // ---------- Regra 2: máximo de 3 empréstimos ativos ----------

    @Test
    void regra2_maximoTresEmprestimosAtivos() {
        long membro = criarMembro();
        long l1 = criarLivro(1);
        long l2 = criarLivro(1);
        long l3 = criarLivro(1);
        long l4 = criarLivro(1);
        long e1 = emprestarOk(l1, membro);
        emprestarOk(l2, membro);
        emprestarOk(l3, membro);
        emprestar(l4, membro).statusCode(409);

        devolver(e1);
        emprestar(l4, membro).statusCode(201);
    }

    // ---------- Regra 3: atraso bloqueia novo empréstimo ----------

    @Test
    void regra3_membroComEmprestimoAtrasadoNaoPodeEmprestar() {
        long membro = criarMembro();
        long livro1 = criarLivro(1);
        long livro2 = criarLivro(1);
        long emp = emprestarOk(livro1, membro);
        atrasar(emp, 1);
        emprestar(livro2, membro).statusCode(409).body("mensagem", notNullValue());
    }

    @Test
    void regra3_emprestimoQueVenceHojeNaoEstaAtrasado() {
        long membro = criarMembro();
        long livro1 = criarLivro(1);
        long livro2 = criarLivro(1);
        long emp = emprestarOk(livro1, membro);
        atrasar(emp, 0);
        emprestar(livro2, membro).statusCode(201);
    }

    // ---------- Regra 4 e 5: devolução e multa ----------

    @Test
    void regra4_devolucaoNoPrazoRegistraDataEMultaZero() {
        long livro = criarLivro(1);
        long membro = criarMembro();
        long emp = emprestarOk(livro, membro);
        assertDisponiveis(livro, 0);
        given().post("/emprestimos/" + emp + "/devolucao").then().statusCode(200)
                .body("dataDevolucao", equalTo(LocalDate.now().toString()))
                .body("multa", equalTo(0.0f));
        assertDisponiveis(livro, 1);
    }

    @Test
    void regra5_multaDeDoisRealPorDiaDeAtraso() {
        long livro = criarLivro(1);
        long membro = criarMembro();
        long emp = emprestarOk(livro, membro);
        atrasar(emp, 3);
        given().post("/emprestimos/" + emp + "/devolucao").then().statusCode(200)
                .body("multa", equalTo(6.0f));
    }

    @Test
    void regra5_multaTemTetoDeVinteReais() {
        long livro = criarLivro(1);
        long membro = criarMembro();
        long emp = emprestarOk(livro, membro);
        atrasar(emp, 10);
        given().post("/emprestimos/" + emp + "/devolucao").then().statusCode(200)
                .body("multa", equalTo(20.0f));
    }

    @Test
    void regra5_teto_naoUltrapassadoComAtrasoLongo() {
        long livro = criarLivro(1);
        long membro = criarMembro();
        long emp = emprestarOk(livro, membro);
        atrasar(emp, 200);
        given().post("/emprestimos/" + emp + "/devolucao").then().statusCode(200)
                .body("multa", equalTo(20.0f));
    }

    @Test
    void devolucaoDeEmprestimoInexistenteOuJaDevolvidoRetornaErro() {
        given().post("/emprestimos/999999999/devolucao").then().statusCode(404);
        long emp = emprestarOk(criarLivro(1), criarMembro());
        devolver(emp);
        given().post("/emprestimos/" + emp + "/devolucao").then().statusCode(409).body("mensagem", notNullValue());
    }

    // ---------- Regra 6: multa pendente não bloqueia ----------

    @Test
    void regra6_membroComMultaPendenteNaoPodeEmprestar() {
        long membro = criarMembro();
        long livro1 = criarLivro(1);
        long livro2 = criarLivro(1);
        long emp = emprestarOk(livro1, membro);
        atrasar(emp, 2);
        devolver(emp);
        emprestar(livro2, membro).statusCode(409)
                .body("mensagem", equalTo("membro possui multa pendente"));
    }

    @Test
    void regra6_pagarMultaLiberaNovoEmprestimo() {
        long membro = criarMembro();
        long livro1 = criarLivro(1);
        long livro2 = criarLivro(1);
        long emp = emprestarOk(livro1, membro);
        atrasar(emp, 2);
        devolver(emp);
        emprestar(livro2, membro).statusCode(409);
        given().post("/membros/" + membro + "/pagamento-multas").then().statusCode(200);
        emprestar(livro2, membro).statusCode(201);
    }

    // ---------- Regra 7: pagamento quita todas as multas ----------

    @Test
    void regra7_pagamentoQuitaTodasAsMultasDeUmaVez() {
        long membro = criarMembro();
        long l1 = criarLivro(1);
        long l2 = criarLivro(1);
        long e1 = emprestarOk(l1, membro);
        long e2 = emprestarOk(l2, membro);
        atrasar(e1, 2);
        atrasar(e2, 5);
        devolver(e1);
        devolver(e2);

        given().post("/membros/" + membro + "/pagamento-multas").then().statusCode(200)
                .body("totalPago", equalTo(14.0f));
        given().post("/membros/" + membro + "/pagamento-multas").then().statusCode(200)
                .body("totalPago", equalTo(0.0f));
    }

    @Test
    void pagamentoDeMembroInexistenteRetorna404() {
        given().post("/membros/999999999/pagamento-multas").then().statusCode(404);
    }

    // ---------- Regra 8: livro com empréstimo ativo não pode ser excluído ----------

    @Test
    void regra8_livroComEmprestimoAtivoNaoPodeSerExcluido() {
        long livro = criarLivro(1);
        long membro = criarMembro();
        long emp = emprestarOk(livro, membro);
        given().delete("/livros/" + livro).then().statusCode(409).body("mensagem", notNullValue());
        devolver(emp);
        given().delete("/livros/" + livro).then().statusCode(204);
    }

    // ---------- Regra 9: totalExemplares não pode ficar abaixo dos ativos ----------

    @Test
    void regra9_naoReduzTotalAbaixoDosEmprestimosAtivos() {
        long livro = criarLivro(3);
        long membro = criarMembro();
        emprestarOk(livro, membro);
        emprestarOk(livro, criarMembro());

        given().contentType(ContentType.JSON).body(livroBody("R9-" + sufixo(), 1))
                .put("/livros/" + livro).then().statusCode(409).body("mensagem", notNullValue());

        given().contentType(ContentType.JSON).body(livroBody("R9-" + sufixo(), 2))
                .put("/livros/" + livro).then().statusCode(200)
                .body("totalExemplares", equalTo(2))
                .body("exemplaresDisponiveis", equalTo(0));
    }

    // ---------- Erros de empréstimo ----------

    @Test
    void emprestimoComDadosInvalidosRetorna400() {
        given().contentType(ContentType.JSON).body("{}").post("/emprestimos").then().statusCode(400);
        given().contentType(ContentType.JSON).body(Map.of("livroId", 1)).post("/emprestimos").then().statusCode(400);
    }

    @Test
    void emprestimoComLivroOuMembroInexistenteRetorna404() {
        long livro = criarLivro(1);
        long membro = criarMembro();
        emprestar(999999999L, membro).statusCode(404).body("mensagem", notNullValue());
        emprestar(livro, 999999999L).statusCode(404).body("mensagem", notNullValue());
    }

    @Test
    void listaEmprestimos() {
        long emp = emprestarOk(criarLivro(1), criarMembro());
        given().get("/emprestimos").then().statusCode(200).body("id", hasItem((int) emp));
    }

    private static void assertDisponiveis(long livro, int esperado) {
        org.junit.jupiter.api.Assertions.assertEquals(esperado, disponiveis(livro));
    }
}
