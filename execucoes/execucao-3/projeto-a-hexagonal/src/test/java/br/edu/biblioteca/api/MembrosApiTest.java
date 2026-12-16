package br.edu.biblioteca.api;

import br.edu.biblioteca.support.AbstractIntegrationTest;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static br.edu.biblioteca.support.Fixtures.criarEmprestimo;
import static br.edu.biblioteca.support.Fixtures.criarLivro;
import static br.edu.biblioteca.support.Fixtures.criarMembro;
import static br.edu.biblioteca.support.Fixtures.devolver;
import static br.edu.biblioteca.support.Fixtures.membro;
import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.notNullValue;

@QuarkusTest
class MembrosApiTest extends AbstractIntegrationTest {

    @Test
    void criaMembro() {
        given().contentType(ContentType.JSON).body(membro("novo@x.com"))
                .when().post("/membros")
                .then().statusCode(201)
                .body("id", notNullValue())
                .body("nome", equalTo("Maria"))
                .body("email", equalTo("novo@x.com"));
    }

    @Test
    void listaEBuscaMembros() {
        Long id = criarMembro("lista@x.com");

        given().when().get("/membros").then().statusCode(200).body("$", hasSize(1));
        given().when().get("/membros/{id}", id).then().statusCode(200).body("email", equalTo("lista@x.com"));
    }

    @Test
    void buscaMembroInexistenteRetorna404() {
        given().when().get("/membros/{id}", 999999).then().statusCode(404).body("mensagem", notNullValue());
    }

    @Test
    void criarMembroComEmailDuplicadoRetorna409() {
        criarMembro("dup@x.com");

        given().contentType(ContentType.JSON).body(membro("dup@x.com"))
                .when().post("/membros")
                .then().statusCode(409);
    }

    @Test
    void criarMembroSemNomeRetorna400() {
        given().contentType(ContentType.JSON).body(Map.of("email", "a@x.com"))
                .when().post("/membros")
                .then().statusCode(400);
    }

    @Test
    void criarMembroSemEmailRetorna400() {
        given().contentType(ContentType.JSON).body(Map.of("nome", "Maria"))
                .when().post("/membros")
                .then().statusCode(400);
    }

    @Test
    void atualizaMembro() {
        Long id = criarMembro("antigo@x.com");

        given().contentType(ContentType.JSON).body(Map.of("nome", "João", "email", "novo@x.com"))
                .when().put("/membros/{id}", id)
                .then().statusCode(200)
                .body("nome", equalTo("João"))
                .body("email", equalTo("novo@x.com"));
    }

    @Test
    void atualizarMembroInexistenteRetorna404() {
        given().contentType(ContentType.JSON).body(membro("x@x.com"))
                .when().put("/membros/{id}", 999999)
                .then().statusCode(404);
    }

    @Test
    void atualizarMembroComEmailDeOutroMembroRetorna409() {
        criarMembro("ocupado@x.com");
        Long id = criarMembro("livre@x.com");

        given().contentType(ContentType.JSON).body(membro("ocupado@x.com"))
                .when().put("/membros/{id}", id)
                .then().statusCode(409);
    }

    @Test
    void atualizarMembroComDadosInvalidosRetorna400() {
        Long id = criarMembro("valido@x.com");

        given().contentType(ContentType.JSON).body(Map.of("nome", "", "email", "valido@x.com"))
                .when().put("/membros/{id}", id)
                .then().statusCode(400);
    }

    @Test
    void excluiMembroSemEmprestimoAtivo() {
        Long id = criarMembro("sair@x.com");

        given().when().delete("/membros/{id}", id).then().statusCode(204);
        given().when().get("/membros/{id}", id).then().statusCode(404);
    }

    @Test
    void membroComEmprestimoAtivoNaoPodeSerExcluido() {
        Long membroId = criarMembro("ativo@x.com");
        criarEmprestimo(criarLivro("1701", 1), membroId);

        given().when().delete("/membros/{id}", membroId).then().statusCode(409);
    }

    @Test
    void membroComEmprestimoDevolvidoPodeSerExcluido() {
        Long membroId = criarMembro("devolveu@x.com");
        Long emprestimoId = criarEmprestimo(criarLivro("1702", 1), membroId);
        devolver(emprestimoId).then().statusCode(200);

        given().when().delete("/membros/{id}", membroId).then().statusCode(204);
    }

    @Test
    void excluirMembroInexistenteRetorna404() {
        given().when().delete("/membros/{id}", 999999).then().statusCode(404);
    }
}
