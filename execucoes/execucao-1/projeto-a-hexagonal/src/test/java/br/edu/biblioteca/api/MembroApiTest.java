package br.edu.biblioteca.api;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;

import br.edu.biblioteca.suporte.ApiTeste;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.junit.jupiter.api.Test;

@QuarkusTest
class MembroApiTest extends ApiTeste {

    @Test
    void criaMembro() {
        given().contentType(ContentType.JSON).body(corpoMembro("Ana", emailUnico()))
                .post("/membros")
                .then().statusCode(201)
                .body("id", notNullValue())
                .body("nome", is("Ana"));
    }

    @Test
    void criarSemNomeRetorna400() {
        given().contentType(ContentType.JSON).body(corpoMembro(" ", emailUnico()))
                .post("/membros")
                .then().statusCode(400)
                .body("mensagem", containsString("nome"));
    }

    @Test
    void criarSemEmailRetorna400() {
        given().contentType(ContentType.JSON).body(corpoMembro("Ana", null))
                .post("/membros")
                .then().statusCode(400)
                .body("mensagem", containsString("email"));
    }

    @Test
    void criarComEmailDuplicadoRetorna409() {
        String email = emailUnico();
        given().contentType(ContentType.JSON).body(corpoMembro("Ana", email)).post("/membros")
                .then().statusCode(201);

        given().contentType(ContentType.JSON).body(corpoMembro("Bia", email))
                .post("/membros")
                .then().statusCode(409)
                .body("mensagem", containsString("E-mail"));
    }

    @Test
    void listaMembrosCadastrados() {
        Long id = criarMembro();

        given().get("/membros")
                .then().statusCode(200)
                .body("id", hasItem(id.intValue()));
    }

    @Test
    void buscaMembroExistente() {
        Long id = criarMembro();

        given().get("/membros/{id}", id)
                .then().statusCode(200)
                .body("id", is(id.intValue()));
    }

    @Test
    void buscaMembroInexistenteRetorna404() {
        given().get("/membros/{id}", -1L)
                .then().statusCode(404);
    }

    @Test
    void atualizaMembro() {
        Long id = criarMembro();

        given().contentType(ContentType.JSON).body(corpoMembro("Novo Nome", emailUnico()))
                .put("/membros/{id}", id)
                .then().statusCode(200)
                .body("nome", is("Novo Nome"));
    }

    @Test
    void atualizarMembroInexistenteRetorna404() {
        given().contentType(ContentType.JSON).body(corpoMembro("Ana", emailUnico()))
                .put("/membros/{id}", -1L)
                .then().statusCode(404);
    }

    @Test
    void atualizarComDadosInvalidosRetorna400() {
        Long id = criarMembro();

        given().contentType(ContentType.JSON).body(corpoMembro("Ana", ""))
                .put("/membros/{id}", id)
                .then().statusCode(400);
    }

    @Test
    void atualizarParaEmailDeOutroMembroRetorna409() {
        String emailOutro = emailUnico();
        given().contentType(ContentType.JSON).body(corpoMembro("Outro", emailOutro)).post("/membros")
                .then().statusCode(201);
        Long id = criarMembro();

        given().contentType(ContentType.JSON).body(corpoMembro("Ana", emailOutro))
                .put("/membros/{id}", id)
                .then().statusCode(409);
    }

    @Test
    void excluiMembroSemEmprestimoAtivo() {
        Long id = criarMembro();

        given().delete("/membros/{id}", id).then().statusCode(204);
        given().get("/membros/{id}", id).then().statusCode(404);
    }

    @Test
    void excluirMembroComEmprestimoAtivoRetorna409() {
        Long membroId = criarMembro();
        emprestarComSucesso(criarLivro(1), membroId);

        given().delete("/membros/{id}", membroId)
                .then().statusCode(409)
                .body("mensagem", containsString("empréstimo ativo"));
    }

    @Test
    void excluirMembroInexistenteRetorna404() {
        given().delete("/membros/{id}", -1L).then().statusCode(404);
    }

    @Test
    void pagamentoDeMultasDeMembroSemMultasRetornaZero() {
        Long membroId = criarMembro();

        Response resposta = pagarMultas(membroId);
        resposta.then().statusCode(200);
        assertValor(resposta.jsonPath().get("totalPago"), "0.00");
    }

    @Test
    void pagamentoDeMultasDeMembroInexistenteRetorna404() {
        pagarMultas(-1L).then().statusCode(404);
    }
}
