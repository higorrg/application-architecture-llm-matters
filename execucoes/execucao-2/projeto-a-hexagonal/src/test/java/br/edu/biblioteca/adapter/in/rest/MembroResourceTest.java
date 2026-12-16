package br.edu.biblioteca.adapter.in.rest;

import br.edu.biblioteca.TesteDeIntegracao;
import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.notNullValue;

@QuarkusTest
class MembroResourceTest extends TesteDeIntegracao {

    @Test
    void cadastraMembro() {
        criarMembroResposta("Bruno Lima", "bruno@teste.com")
                .then()
                .statusCode(201)
                .header("Location", notNullValue())
                .body("nome", equalTo("Bruno Lima"))
                .body("email", equalTo("bruno@teste.com"));
    }

    @Test
    void rejeitaCadastroSemNome() {
        criarMembroResposta("", "semnome@teste.com")
                .then().statusCode(400).body("mensagem", notNullValue());
    }

    @Test
    void rejeitaCadastroSemEmail() {
        criarMembroResposta("Nome", null)
                .then().statusCode(400);
    }

    @Test
    void rejeitaEmailDuplicadoNoCadastro() {
        criarMembro("dup@teste.com");
        criarMembroResposta("Outro", "dup@teste.com")
                .then().statusCode(409).body("mensagem", containsString("dup@teste.com"));
    }

    @Test
    void listaMembros() {
        criarMembro("l1@teste.com");
        criarMembro("l2@teste.com");
        given().when().get("/membros").then().statusCode(200).body("$", hasSize(2));
    }

    @Test
    void buscaMembroPorId() {
        Long id = criarMembro("b1@teste.com");
        given().when().get("/membros/{id}", id)
                .then().statusCode(200).body("email", equalTo("b1@teste.com"));
    }

    @Test
    void retornaNaoEncontradoAoBuscarMembroInexistente() {
        given().when().get("/membros/{id}", 999_999L).then().statusCode(404);
    }

    @Test
    void atualizaMembro() {
        Long id = criarMembro("u1@teste.com");
        given().contentType("application/json")
                .body(Map.of("nome", "Novo Nome", "email", "novo@teste.com"))
                .when().put("/membros/{id}", id)
                .then().statusCode(200).body("nome", equalTo("Novo Nome")).body("email", equalTo("novo@teste.com"));
    }

    @Test
    void atualizaMembroRetornaNaoEncontradoParaInexistente() {
        given().contentType("application/json")
                .body(Map.of("nome", "X", "email", "x@teste.com"))
                .when().put("/membros/{id}", 999_999L)
                .then().statusCode(404);
    }

    @Test
    void atualizaMembroRejeitaCamposInvalidos() {
        Long id = criarMembro("u2@teste.com");
        given().contentType("application/json")
                .body(Map.of("nome", "Nome", "email", "   "))
                .when().put("/membros/{id}", id)
                .then().statusCode(400);
    }

    @Test
    void atualizaMembroRejeitaEmailDeOutroMembro() {
        criarMembro("ocupado@teste.com");
        Long id = criarMembro("livre@teste.com");
        given().contentType("application/json")
                .body(Map.of("nome", "Nome", "email", "ocupado@teste.com"))
                .when().put("/membros/{id}", id)
                .then().statusCode(409);
    }

    @Test
    void excluiMembroSemEmprestimoAtivo() {
        Long id = criarMembro("del@teste.com");
        given().when().delete("/membros/{id}", id).then().statusCode(204);
        given().when().get("/membros/{id}", id).then().statusCode(404);
    }

    @Test
    void excluirMembroInexistenteRetornaNaoEncontrado() {
        given().when().delete("/membros/{id}", 999_999L).then().statusCode(404);
    }

    @Test
    void impedeExcluirMembroComEmprestimoAtivo() {
        Long livroId = criarLivro("978-MEMB", 1);
        Long membroId = criarMembro("ativo@teste.com");
        emprestar(livroId, membroId);
        given().when().delete("/membros/{id}", membroId)
                .then().statusCode(409).body("mensagem", containsString("empréstimo ativo"));
    }
}
