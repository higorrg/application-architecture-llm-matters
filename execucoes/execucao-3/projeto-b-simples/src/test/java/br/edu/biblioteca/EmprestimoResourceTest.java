package br.edu.biblioteca;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

@QuarkusTest
class EmprestimoResourceTest {

    @BeforeEach
    void limpar() {
        Dados.limpar();
    }

    static Map<String, Object> corpo(Object livroId, Object membroId) {
        Map<String, Object> m = new HashMap<>();
        m.put("livroId", livroId);
        m.put("membroId", membroId);
        return m;
    }

    @Test
    void criaEmprestimoDecrementaDisponiveisEDatasCorretas() {
        long livroId = Dados.criarLivro("300", 2);
        long membroId = Dados.criarMembro("m1@x.com");

        given().contentType(ContentType.JSON).body(corpo(livroId, membroId))
                .post("/emprestimos").then().statusCode(201)
                .body("id", notNullValue())
                .body("dataEmprestimo", is(LocalDate.now().toString()))
                .body("dataPrevistaDevolucao", is(LocalDate.now().plusDays(14).toString()))
                .body("dataDevolucao", org.hamcrest.Matchers.nullValue());

        given().get("/livros/" + livroId).then().body("exemplaresDisponiveis", is(1));
    }

    @Test
    void criarEmprestimoComDadosInvalidosRetorna400() {
        long livroId = Dados.criarLivro("301", 1);
        Map<String, Object> semMembro = new HashMap<>();
        semMembro.put("livroId", livroId);
        given().contentType(ContentType.JSON).body(semMembro).post("/emprestimos").then().statusCode(400);
        given().contentType(ContentType.JSON).post("/emprestimos").then().statusCode(400);
    }

    @Test
    void criarEmprestimoComLivroOuMembroInexistenteRetorna404() {
        long livroId = Dados.criarLivro("302", 1);
        long membroId = Dados.criarMembro("m2@x.com");
        given().contentType(ContentType.JSON).body(corpo(999999, membroId))
                .post("/emprestimos").then().statusCode(404);
        given().contentType(ContentType.JSON).body(corpo(livroId, 999999))
                .post("/emprestimos").then().statusCode(404);
    }

    @Test
    void regra1NaoEmprestaLivroSemExemplarDisponivel() {
        long livroId = Dados.criarLivro("303", 1);
        Dados.emprestar(livroId, Dados.criarMembro("m3@x.com"));

        given().contentType(ContentType.JSON).body(corpo(livroId, Dados.criarMembro("m4@x.com")))
                .post("/emprestimos").then().statusCode(409).body("mensagem", notNullValue());
    }

    @Test
    void regra2MembroNaoPodeTerMaisDeTresEmprestimosAtivos() {
        long membroId = Dados.criarMembro("m5@x.com");
        for (int i = 0; i < 3; i++) {
            Dados.emprestar(Dados.criarLivro("31" + i, 1), membroId);
        }
        long quartoLivro = Dados.criarLivro("319", 1);

        given().contentType(ContentType.JSON).body(corpo(quartoLivro, membroId))
                .post("/emprestimos").then().statusCode(409).body("mensagem", notNullValue());
    }

    @Test
    void regra2DevolucaoLiberaVagaParaNovoEmprestimo() {
        long membroId = Dados.criarMembro("m6@x.com");
        long primeiro = Dados.emprestar(Dados.criarLivro("320", 1), membroId);
        Dados.emprestar(Dados.criarLivro("321", 1), membroId);
        Dados.emprestar(Dados.criarLivro("322", 1), membroId);
        long quartoLivro = Dados.criarLivro("323", 1);

        Dados.devolver(primeiro);
        given().contentType(ContentType.JSON).body(corpo(quartoLivro, membroId))
                .post("/emprestimos").then().statusCode(201);
    }

    @Test
    void regra3MembroComEmprestimoAtrasadoNaoPodeEmprestar() {
        long livroAtrasado = Dados.criarLivro("330", 2);
        long membroId = Dados.criarMembro("m7@x.com");
        Dados.inserirEmprestimoAtrasado(livroAtrasado, membroId, 1);

        given().contentType(ContentType.JSON).body(corpo(Dados.criarLivro("331", 1), membroId))
                .post("/emprestimos").then().statusCode(409).body("mensagem", notNullValue());
    }

    @Test
    void regra3EmprestimoNoPrazoNaoBloqueia() {
        long livroId = Dados.criarLivro("332", 2);
        long membroId = Dados.criarMembro("m8@x.com");
        Dados.emprestar(livroId, membroId);

        given().contentType(ContentType.JSON).body(corpo(livroId, membroId))
                .post("/emprestimos").then().statusCode(201);
    }

    @Test
    void regra3DevolucaoAtrasadaNaoBloqueiaMaisNovosEmprestimosAposPagarMulta() {
        long livroId = Dados.criarLivro("333", 3);
        long membroId = Dados.criarMembro("m9@x.com");
        Dados.devolver(Dados.inserirEmprestimoAtrasado(livroId, membroId, 2));
        given().post("/membros/" + membroId + "/pagamento-multas").then().statusCode(200);

        given().contentType(ContentType.JSON).body(corpo(livroId, membroId))
                .post("/emprestimos").then().statusCode(201);
    }

    @Test
    void regra4DevolucaoIncrementaDisponiveisERegistraData() {
        long livroId = Dados.criarLivro("340", 1);
        long emprestimoId = Dados.emprestar(livroId, Dados.criarMembro("n1@x.com"));

        given().post("/emprestimos/" + emprestimoId + "/devolucao").then().statusCode(200)
                .body("dataDevolucao", is(LocalDate.now().toString()));
        given().get("/livros/" + livroId).then().body("exemplaresDisponiveis", is(1));
    }

    @Test
    void regra5DevolucaoNoPrazoGeraMultaZero() {
        long livroId = Dados.criarLivro("341", 1);
        long emprestimoId = Dados.emprestar(livroId, Dados.criarMembro("n2@x.com"));

        Object multa = given().post("/emprestimos/" + emprestimoId + "/devolucao")
                .then().statusCode(200).extract().jsonPath().get("multa");
        if (new BigDecimal(String.valueOf(multa)).compareTo(BigDecimal.ZERO) != 0) {
            throw new AssertionError("multa esperada 0, veio " + multa);
        }
    }

    @Test
    void regra5DevolucaoAtrasadaCobraDoisRealPorDia() {
        long livroId = Dados.criarLivro("342", 1);
        long emprestimoId = Dados.inserirEmprestimoAtrasado(livroId, Dados.criarMembro("n3@x.com"), 5);

        Object multa = given().post("/emprestimos/" + emprestimoId + "/devolucao")
                .then().statusCode(200).extract().jsonPath().get("multa");
        if (new BigDecimal(String.valueOf(multa)).compareTo(new BigDecimal("10.00")) != 0) {
            throw new AssertionError("multa esperada 10.00, veio " + multa);
        }
    }

    @Test
    void regra5MultaTemetoDeVinteReais() {
        long livroId = Dados.criarLivro("345", 1);
        long emprestimoId = Dados.inserirEmprestimoAtrasado(livroId, Dados.criarMembro("n6@x.com"), 15);

        Object multa = given().post("/emprestimos/" + emprestimoId + "/devolucao")
                .then().statusCode(200).extract().jsonPath().get("multa");
        if (new BigDecimal(String.valueOf(multa)).compareTo(new BigDecimal("20.00")) != 0) {
            throw new AssertionError("multa esperada 20.00, veio " + multa);
        }
    }

    @Test
    void ordemDeVerificacoesRegra1AntesDaRegra6() {
        long livroId = Dados.criarLivro("346", 1);
        long membroId = Dados.criarMembro("n7@x.com");
        Dados.devolver(Dados.inserirEmprestimoAtrasado(livroId, membroId, 1));
        Dados.emprestar(Dados.criarLivro("347", 1), Dados.criarMembro("n8@x.com"));
        long outroLivro = Dados.criarLivro("348", 1);
        Dados.emprestar(outroLivro, Dados.criarMembro("n9@x.com"));

        given().contentType(ContentType.JSON).body(corpo(outroLivro, membroId))
                .post("/emprestimos").then().statusCode(409).body("mensagem", is("nao ha exemplares disponiveis"));
    }

    @Test
    void devolucaoDeEmprestimoJaDevolvidoRetorna409() {
        long emprestimoId = Dados.emprestar(Dados.criarLivro("343", 1), Dados.criarMembro("n4@x.com"));
        Dados.devolver(emprestimoId);

        given().post("/emprestimos/" + emprestimoId + "/devolucao").then().statusCode(409)
                .body("mensagem", notNullValue());
    }

    @Test
    void devolucaoDeEmprestimoInexistenteRetorna404() {
        given().post("/emprestimos/999999/devolucao").then().statusCode(404);
    }

    @Test
    void listaEmprestimos() {
        Dados.emprestar(Dados.criarLivro("344", 1), Dados.criarMembro("n5@x.com"));
        given().get("/emprestimos").then().statusCode(200).body("size()", is(1));
    }
}
