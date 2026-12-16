package br.edu.biblioteca;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import java.math.BigDecimal;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

@QuarkusTest
class MembroResourceTest {

    @BeforeEach
    void limpar() {
        Dados.limpar();
    }

    static BigDecimal dinheiro(Object valor) {
        return new BigDecimal(String.valueOf(valor));
    }

    @Test
    void criaMembro() {
        given().contentType(ContentType.JSON).body(Map.of("nome", "Ana", "email", "ana@x.com"))
                .post("/membros").then().statusCode(201).body("id", notNullValue()).body("email", is("ana@x.com"));
    }

    @Test
    void criarComDadosInvalidosRetorna400() {
        given().contentType(ContentType.JSON).body(Map.of("nome", " ", "email", "b@x.com"))
                .post("/membros").then().statusCode(400);
        given().contentType(ContentType.JSON).body(Map.of("nome", "B"))
                .post("/membros").then().statusCode(400);
        given().contentType(ContentType.JSON).post("/membros").then().statusCode(400);
    }

    @Test
    void criarComEmailDuplicadoRetorna409() {
        Dados.criarMembro("dup@x.com");
        given().contentType(ContentType.JSON).body(Map.of("nome", "Outro", "email", "dup@x.com"))
                .post("/membros").then().statusCode(409).body("mensagem", notNullValue());
    }

    @Test
    void listaEBuscaMembros() {
        long id = Dados.criarMembro("c@x.com");
        given().get("/membros").then().statusCode(200).body("size()", is(1));
        given().get("/membros/" + id).then().statusCode(200).body("nome", is("Nome"));
        given().get("/membros/999999").then().statusCode(404);
    }

    @Test
    void atualizaMembro() {
        long id = Dados.criarMembro("d@x.com");
        given().contentType(ContentType.JSON).body(Map.of("nome", "Novo", "email", "d@x.com"))
                .put("/membros/" + id).then().statusCode(200).body("nome", is("Novo"));
    }

    @Test
    void atualizaMembroComErrosRetornaCodigosCorretos() {
        long id = Dados.criarMembro("e@x.com");
        Dados.criarMembro("f@x.com");
        given().contentType(ContentType.JSON).body(Map.of("nome", "X", "email", "e@x.com"))
                .put("/membros/999999").then().statusCode(404);
        given().contentType(ContentType.JSON).body(Map.of("nome", "", "email", "e@x.com"))
                .put("/membros/" + id).then().statusCode(400);
        given().contentType(ContentType.JSON).body(Map.of("nome", "X", "email", "f@x.com"))
                .put("/membros/" + id).then().statusCode(409);
    }

    @Test
    void excluiMembroSemEmprestimoAtivo() {
        long id = Dados.criarMembro("g@x.com");
        given().delete("/membros/" + id).then().statusCode(204);
        given().delete("/membros/" + id).then().statusCode(404);
    }

    @Test
    void naoExcluiMembroComEmprestimoAtivo() {
        long livroId = Dados.criarLivro("200", 1);
        long membroId = Dados.criarMembro("h@x.com");
        long emprestimoId = Dados.emprestar(livroId, membroId);

        given().delete("/membros/" + membroId).then().statusCode(409).body("mensagem", notNullValue());

        Dados.devolver(emprestimoId);
        given().delete("/membros/" + membroId).then().statusCode(204);
    }

    @Test
    void pagamentoSemMultasRetornaZero() {
        long membroId = Dados.criarMembro("i@x.com");
        given().post("/membros/" + membroId + "/pagamento-multas").then().statusCode(200);
        given().post("/membros/" + membroId + "/pagamento-multas").then().statusCode(200)
                .body("totalPago", is(0.0f));
    }

    @Test
    void pagamentoDeMembroInexistenteRetorna404() {
        given().post("/membros/999999/pagamento-multas").then().statusCode(404);
    }

    @Test
    void regra6MembroComMultaPendenteNaoPodeEmprestarAteQuitar() {
        long livroId = Dados.criarLivro("201", 5);
        long membroId = Dados.criarMembro("j@x.com");
        Dados.devolver(Dados.inserirEmprestimoAtrasado(livroId, membroId, 2));

        given().contentType(ContentType.JSON).body(Map.of("livroId", livroId, "membroId", membroId))
                .post("/emprestimos").then().statusCode(409).body("mensagem", is("membro possui multa pendente"));

        given().post("/membros/" + membroId + "/pagamento-multas").then().statusCode(200);
        Dados.emprestar(livroId, membroId);
    }

    @Test
    void regra7PagamentoQuitaTodasAsMultasPendentesDeUmaVez() {
        long livroId = Dados.criarLivro("202", 5);
        long membroId = Dados.criarMembro("k@x.com");
        Dados.devolver(Dados.inserirEmprestimoAtrasado(livroId, membroId, 3));
        Dados.devolver(Dados.inserirEmprestimoAtrasado(livroId, membroId, 4));

        String totalPago = given().post("/membros/" + membroId + "/pagamento-multas")
                .then().statusCode(200).extract().jsonPath().get("totalPago").toString();
        if (dinheiro(totalPago).compareTo(new BigDecimal("14.00")) != 0) {
            throw new AssertionError("totalPago esperado 14.00, veio " + totalPago);
        }

        String segundo = given().post("/membros/" + membroId + "/pagamento-multas")
                .then().statusCode(200).extract().jsonPath().get("totalPago").toString();
        if (dinheiro(segundo).compareTo(BigDecimal.ZERO) != 0) {
            throw new AssertionError("segundo pagamento esperado 0, veio " + segundo);
        }
    }
}
