package br.edu.biblioteca.api;

import br.edu.biblioteca.support.AbstractIntegrationTest;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static br.edu.biblioteca.support.Fixtures.criarLivro;
import static br.edu.biblioteca.support.Fixtures.livro;
import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.notNullValue;

@QuarkusTest
class LivrosApiTest extends AbstractIntegrationTest {

    @Test
    void criaLivroComExemplaresDisponiveisIgualAoTotal() {
        given().contentType(ContentType.JSON).body(livro("1001", 2))
                .when().post("/livros")
                .then().statusCode(201)
                .body("id", notNullValue())
                .body("titulo", equalTo("Clean Code"))
                .body("totalExemplares", equalTo(2))
                .body("exemplaresDisponiveis", equalTo(2));
    }

    @Test
    void listaLivros() {
        criarLivro("1002", 1);
        criarLivro("1003", 1);

        given().when().get("/livros").then().statusCode(200).body("$", hasSize(2));
    }

    @Test
    void buscaLivroExistente() {
        Long id = criarLivro("1004", 1);

        given().when().get("/livros/{id}", id).then().statusCode(200).body("isbn", equalTo("1004"));
    }

    @Test
    void buscaLivroInexistenteRetorna404ComMensagem() {
        given().when().get("/livros/{id}", 999999).then()
                .statusCode(404)
                .body("mensagem", notNullValue());
    }

    @Test
    void criarLivroComIsbnDuplicadoRetorna409() {
        criarLivro("1005", 1);

        given().contentType(ContentType.JSON).body(livro("1005", 1))
                .when().post("/livros")
                .then().statusCode(409)
                .body("mensagem", notNullValue());
    }

    @Test
    void criarLivroSemTituloRetorna400() {
        given().contentType(ContentType.JSON)
                .body(Map.of("autor", "Autor", "isbn", "1006", "totalExemplares", 1))
                .when().post("/livros")
                .then().statusCode(400)
                .body("mensagem", notNullValue());
    }

    @Test
    void criarLivroComTituloEmBrancoRetorna400() {
        given().contentType(ContentType.JSON)
                .body(Map.of("titulo", "   ", "autor", "Autor", "isbn", "1007", "totalExemplares", 1))
                .when().post("/livros")
                .then().statusCode(400);
    }

    @Test
    void criarLivroComTotalZeroRetorna400() {
        given().contentType(ContentType.JSON).body(livro("1008", 0))
                .when().post("/livros")
                .then().statusCode(400)
                .body("mensagem", notNullValue());
    }

    @Test
    void criarLivroSemTotalDeExemplaresRetorna400() {
        given().contentType(ContentType.JSON)
                .body(Map.of("titulo", "T", "autor", "A", "isbn", "1009"))
                .when().post("/livros")
                .then().statusCode(400);
    }

    @Test
    void atualizaDadosDoLivro() {
        Long id = criarLivro("1010", 1);

        given().contentType(ContentType.JSON)
                .body(Map.of("titulo", "Novo Título", "autor", "Autor", "isbn", "1010", "totalExemplares", 4))
                .when().put("/livros/{id}", id)
                .then().statusCode(200)
                .body("titulo", equalTo("Novo Título"))
                .body("totalExemplares", equalTo(4))
                .body("exemplaresDisponiveis", equalTo(4));
    }

    @Test
    void atualizarLivroInexistenteRetorna404() {
        given().contentType(ContentType.JSON).body(livro("1011", 1))
                .when().put("/livros/{id}", 999999)
                .then().statusCode(404);
    }

    @Test
    void atualizarLivroComDadosInvalidosRetorna400() {
        Long id = criarLivro("1012", 1);

        given().contentType(ContentType.JSON).body(livro("1012", 0))
                .when().put("/livros/{id}", id)
                .then().statusCode(400);
    }

    @Test
    void atualizarLivroComIsbnDeOutroLivroRetorna409() {
        criarLivro("1013", 1);
        Long id = criarLivro("1014", 1);

        given().contentType(ContentType.JSON).body(livro("1013", 1))
                .when().put("/livros/{id}", id)
                .then().statusCode(409);
    }

    @Test
    void mantemIsbnAtualDoProprioLivroAoAtualizar() {
        Long id = criarLivro("1015", 1);

        given().contentType(ContentType.JSON).body(livro("1015", 2))
                .when().put("/livros/{id}", id)
                .then().statusCode(200);
    }

    @Test
    void excluiLivroSemEmprestimosAtivos() {
        Long id = criarLivro("1016", 1);

        given().when().delete("/livros/{id}", id).then().statusCode(204);
        given().when().get("/livros/{id}", id).then().statusCode(404);
    }

    @Test
    void excluirLivroInexistenteRetorna404() {
        given().when().delete("/livros/{id}", 999999).then().statusCode(404);
    }
}
