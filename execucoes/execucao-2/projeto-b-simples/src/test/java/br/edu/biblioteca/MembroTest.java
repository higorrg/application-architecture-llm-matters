package br.edu.biblioteca;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@QuarkusTest
class MembroTest {

    @BeforeEach
    void limpar() {
        Dados.limpar();
    }

    @Test
    void criarMembroRetorna201() {
        given().contentType(ContentType.JSON)
                .body(Map.of("nome", "Ana", "email", "ana-" + Dados.unico() + "@exemplo.com"))
                .post("/membros")
                .then().statusCode(201).body("id", notNullValue()).body("nome", is("Ana"));
    }

    @Test
    void criarMembroComDadosInvalidosRetorna400() {
        given().contentType(ContentType.JSON)
                .body(Map.of("nome", "  ", "email", "a@b.com"))
                .post("/membros").then().statusCode(400).body("mensagem", notNullValue());
        given().contentType(ContentType.JSON)
                .body(Map.of("nome", "Ana"))
                .post("/membros").then().statusCode(400);
        given().contentType(ContentType.JSON)
                .post("/membros").then().statusCode(400);
    }

    @Test
    void criarMembroComEmailDuplicadoRetorna409() {
        Map<String, Object> dados = Map.of("nome", "Ana", "email", "dup-" + Dados.unico() + "@exemplo.com");
        given().contentType(ContentType.JSON).body(dados).post("/membros").then().statusCode(201);
        given().contentType(ContentType.JSON).body(dados).post("/membros")
                .then().statusCode(409).body("mensagem", notNullValue());
    }

    @Test
    void listarMembrosRetorna200() {
        long id = Dados.criarMembro();
        given().get("/membros").then().statusCode(200).body("id", hasItem((int) id));
    }

    @Test
    void buscarMembroRetorna200Ou404() {
        long id = Dados.criarMembro();
        given().get("/membros/" + id).then().statusCode(200);
        given().get("/membros/999999").then().statusCode(404).body("mensagem", notNullValue());
    }

    @Test
    void atualizarMembroRetorna200() {
        long id = Dados.criarMembro();
        given().contentType(ContentType.JSON)
                .body(Map.of("nome", "Novo Nome", "email", "novo-" + Dados.unico() + "@exemplo.com"))
                .put("/membros/" + id)
                .then().statusCode(200).body("nome", is("Novo Nome"));
    }

    @Test
    void atualizarMembroInexistenteRetorna404() {
        given().contentType(ContentType.JSON)
                .body(Map.of("nome", "X", "email", "x-" + Dados.unico() + "@exemplo.com"))
                .put("/membros/999999").then().statusCode(404);
    }

    @Test
    void atualizarMembroComDadosInvalidosRetorna400() {
        long id = Dados.criarMembro();
        given().contentType(ContentType.JSON)
                .body(Map.of("nome", "X"))
                .put("/membros/" + id).then().statusCode(400);
    }

    @Test
    void atualizarMembroComEmailDeOutroMembroRetorna409() {
        String emailOutro = "outro-" + Dados.unico() + "@exemplo.com";
        given().contentType(ContentType.JSON)
                .body(Map.of("nome", "Outro", "email", emailOutro)).post("/membros").then().statusCode(201);
        long id = Dados.criarMembro();
        given().contentType(ContentType.JSON)
                .body(Map.of("nome", "Eu", "email", emailOutro))
                .put("/membros/" + id).then().statusCode(409);
    }

    @Test
    void excluirMembroSemEmprestimoAtivoRetorna204() {
        long id = Dados.criarMembro();
        given().delete("/membros/" + id).then().statusCode(204);
        given().get("/membros/" + id).then().statusCode(404);
    }

    @Test
    void excluirMembroComEmprestimoAtivoRetorna409() {
        long livro = Dados.criarLivro(1);
        long membro = Dados.criarMembro();
        Dados.emprestar(livro, membro);
        given().delete("/membros/" + membro).then().statusCode(409).body("mensagem", notNullValue());
    }

    @Test
    void excluirMembroInexistenteRetorna404() {
        given().delete("/membros/999999").then().statusCode(404);
    }
}
