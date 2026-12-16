package br.edu.biblioteca;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@QuarkusTest
class LivroTest {

    @BeforeEach
    void limpar() {
        Dados.limpar();
    }

    @Test
    void criarLivroRetorna201ComDisponiveisIgualAoTotal() {
        given().contentType(ContentType.JSON).body(Dados.livro(3))
                .post("/livros")
                .then().statusCode(201)
                .body("id", notNullValue())
                .body("totalExemplares", is(3))
                .body("exemplaresDisponiveis", is(3));
    }

    @Test
    void criarLivroComDadosInvalidosRetorna400() {
        given().contentType(ContentType.JSON)
                .body(Map.of("titulo", " ", "autor", "A", "isbn", "1", "totalExemplares", 1))
                .post("/livros").then().statusCode(400).body("mensagem", notNullValue());
        given().contentType(ContentType.JSON)
                .body(Map.of("titulo", "T", "autor", "A", "isbn", "1", "totalExemplares", 0))
                .post("/livros").then().statusCode(400);
        given().contentType(ContentType.JSON)
                .body(Map.of("titulo", "T", "autor", "A", "isbn", "1"))
                .post("/livros").then().statusCode(400);
        given().contentType(ContentType.JSON)
                .post("/livros").then().statusCode(400);
    }

    @Test
    void criarLivroComIsbnDuplicadoRetorna409() {
        Map<String, Object> dados = Dados.livro(1);
        given().contentType(ContentType.JSON).body(dados).post("/livros").then().statusCode(201);
        given().contentType(ContentType.JSON).body(dados).post("/livros")
                .then().statusCode(409).body("mensagem", notNullValue());
    }

    @Test
    void listarLivrosRetorna200() {
        long id = Dados.criarLivro(1);
        given().get("/livros").then().statusCode(200).body("id", hasItem((int) id));
    }

    @Test
    void buscarLivroRetorna200OuTambemListaEmBranco404() {
        long id = Dados.criarLivro(2);
        given().get("/livros/" + id).then().statusCode(200).body("titulo", is("Titulo"));
        given().get("/livros/999999").then().statusCode(404).body("mensagem", notNullValue());
    }

    @Test
    void atualizarLivroRetorna200() {
        long id = Dados.criarLivro(2);
        given().contentType(ContentType.JSON)
                .body(Map.of("titulo", "Novo", "autor", "Outro", "isbn", "NOVO-" + Dados.unico(), "totalExemplares", 5))
                .put("/livros/" + id)
                .then().statusCode(200)
                .body("titulo", is("Novo"))
                .body("totalExemplares", is(5))
                .body("exemplaresDisponiveis", is(5));
    }

    @Test
    void atualizarLivroInexistenteRetorna404() {
        given().contentType(ContentType.JSON).body(Dados.livro(1))
                .put("/livros/999999").then().statusCode(404);
    }

    @Test
    void atualizarLivroComDadosInvalidosRetorna400() {
        long id = Dados.criarLivro(2);
        given().contentType(ContentType.JSON)
                .body(Map.of("titulo", "T", "autor", "A", "isbn", "X", "totalExemplares", 0))
                .put("/livros/" + id).then().statusCode(400);
    }

    @Test
    void atualizarLivroComIsbnDeOutroLivroRetorna409() {
        Dados.criarLivro(1);
        Map<String, Object> outro = Dados.livro(1);
        long id = given().contentType(ContentType.JSON).body(outro).post("/livros").then().statusCode(201)
                .extract().jsonPath().getLong("id");
        Map<String, Object> primeiroIsbn = Map.of("titulo", "T", "autor", "A",
                "isbn", outro.get("isbn"), "totalExemplares", 1);
        long primeiro = given().contentType(ContentType.JSON).body(Dados.livro(1)).post("/livros")
                .then().statusCode(201).extract().jsonPath().getLong("id");
        given().contentType(ContentType.JSON).body(primeiroIsbn)
                .put("/livros/" + primeiro).then().statusCode(409);
        // o próprio ISBN não conflita consigo mesmo
        given().contentType(ContentType.JSON).body(outro)
                .put("/livros/" + id).then().statusCode(200);
    }

    @Test
    void regra9ReduzirTotalAbaixoDosEmprestimosAtivosRetorna409() {
        long livro = Dados.criarLivro(3);
        long membro = Dados.criarMembro();
        Dados.emprestar(livro, membro);
        Dados.emprestar(livro, Dados.criarMembro());

        given().contentType(ContentType.JSON)
                .body(Map.of("titulo", "T", "autor", "A", "isbn", "R9-" + Dados.unico(), "totalExemplares", 1))
                .put("/livros/" + livro)
                .then().statusCode(409).body("mensagem", notNullValue());
    }

    @Test
    void regra9ReduzirTotalAteONumeroDeEmprestimosAtivosEPermitido() {
        long livro = Dados.criarLivro(3);
        Dados.emprestar(livro, Dados.criarMembro());
        given().contentType(ContentType.JSON)
                .body(Map.of("titulo", "T", "autor", "A", "isbn", "R9b-" + Dados.unico(), "totalExemplares", 1))
                .put("/livros/" + livro)
                .then().statusCode(200).body("exemplaresDisponiveis", is(0));
    }

    @Test
    void regra8ExcluirLivroComEmprestimoAtivoRetorna409() {
        long livro = Dados.criarLivro(1);
        Dados.emprestar(livro, Dados.criarMembro());
        given().delete("/livros/" + livro).then().statusCode(409).body("mensagem", notNullValue());
    }

    @Test
    void excluirLivroSemEmprestimoAtivoRetorna204() {
        long livro = Dados.criarLivro(1);
        given().delete("/livros/" + livro).then().statusCode(204);
        given().get("/livros/" + livro).then().statusCode(404);
    }

    @Test
    void excluirLivroComEmprestimoJaDevolvidoRetorna204() {
        long livro = Dados.criarLivro(1);
        long emprestimo = Dados.emprestar(livro, Dados.criarMembro());
        given().post("/emprestimos/" + emprestimo + "/devolucao").then().statusCode(200);
        given().delete("/livros/" + livro).then().statusCode(204);
    }

    @Test
    void excluirLivroInexistenteRetorna404() {
        given().delete("/livros/999999").then().statusCode(404).body("mensagem", notNullValue());
    }
}
