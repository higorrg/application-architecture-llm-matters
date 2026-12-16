package br.edu.biblioteca;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.notNullValue;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

@QuarkusTest
class LivroResourceTest {

    @BeforeEach
    void limpar() {
        Dados.limpar();
    }

    static Map<String, Object> livro(String isbn, Object total) {
        Map<String, Object> m = new HashMap<>();
        m.put("titulo", "Titulo");
        m.put("autor", "Autor");
        m.put("isbn", isbn);
        m.put("totalExemplares", total);
        return m;
    }

    @Test
    void criaLivroComDisponiveisIgualAoTotal() {
        given().contentType(ContentType.JSON).body(livro("111", 2))
                .post("/livros").then().statusCode(201)
                .body("id", notNullValue())
                .body("totalExemplares", org.hamcrest.Matchers.is(2))
                .body("exemplaresDisponiveis", org.hamcrest.Matchers.is(2));
    }

    @Test
    void criarSemTituloRetorna400() {
        Map<String, Object> m = livro("112", 1);
        m.remove("titulo");
        given().contentType(ContentType.JSON).body(m)
                .post("/livros").then().statusCode(400).body("mensagem", notNullValue());
    }

    @Test
    void criarComTituloEmBrancoRetorna400() {
        Map<String, Object> m = livro("113", 1);
        m.put("titulo", "   ");
        given().contentType(ContentType.JSON).body(m).post("/livros").then().statusCode(400);
    }

    @Test
    void criarSemAutorOuIsbnRetorna400() {
        Map<String, Object> m = livro("114", 1);
        m.put("autor", "");
        given().contentType(ContentType.JSON).body(m).post("/livros").then().statusCode(400);
        m.put("autor", "Autor");
        m.put("isbn", null);
        given().contentType(ContentType.JSON).body(m).post("/livros").then().statusCode(400);
    }

    @Test
    void criarComTotalExemplaresMenorQueUmRetorna400() {
        given().contentType(ContentType.JSON).body(livro("115", 0))
                .post("/livros").then().statusCode(400);
    }

    @Test
    void criarSemTotalExemplaresRetorna400() {
        Map<String, Object> m = livro("116", 1);
        m.remove("totalExemplares");
        given().contentType(ContentType.JSON).body(m).post("/livros").then().statusCode(400);
    }

    @Test
    void criarSemCorpoRetorna400() {
        given().contentType(ContentType.JSON).post("/livros").then().statusCode(400);
    }

    @Test
    void criarComIsbnDuplicadoRetorna409() {
        Dados.criarLivro("117", 1);
        given().contentType(ContentType.JSON).body(livro("117", 1))
                .post("/livros").then().statusCode(409).body("mensagem", containsString("ISBN"));
    }

    @Test
    void listaLivros() {
        Dados.criarLivro("118", 1);
        Dados.criarLivro("119", 1);
        given().get("/livros").then().statusCode(200).body("size()", org.hamcrest.Matchers.is(2));
    }

    @Test
    void buscaLivroExistenteERetorna404ParaInexistente() {
        long id = Dados.criarLivro("120", 1);
        given().get("/livros/" + id).then().statusCode(200).body("isbn", org.hamcrest.Matchers.is("120"));
        given().get("/livros/999999").then().statusCode(404).body("mensagem", notNullValue());
    }

    @Test
    void atualizaLivroAjustandoDisponiveisPeloTotalEEmprestimosAtivos() {
        long livroId = Dados.criarLivro("121", 2);
        long membroId = Dados.criarMembro("a1@x.com");
        Dados.emprestar(livroId, membroId);

        given().contentType(ContentType.JSON).body(livro("121", 5))
                .put("/livros/" + livroId).then().statusCode(200)
                .body("totalExemplares", org.hamcrest.Matchers.is(5))
                .body("exemplaresDisponiveis", org.hamcrest.Matchers.is(4));
    }

    @Test
    void atualizaLivroInexistenteRetorna404() {
        given().contentType(ContentType.JSON).body(livro("122", 1))
                .put("/livros/999999").then().statusCode(404);
    }

    @Test
    void atualizaLivroComDadosInvalidosRetorna400() {
        long id = Dados.criarLivro("123", 1);
        given().contentType(ContentType.JSON).body(livro("123", 0))
                .put("/livros/" + id).then().statusCode(400);
    }

    @Test
    void atualizaLivroComIsbnDeOutroLivroRetorna409() {
        Dados.criarLivro("124", 1);
        long id = Dados.criarLivro("125", 1);
        given().contentType(ContentType.JSON).body(livro("124", 1))
                .put("/livros/" + id).then().statusCode(409);
    }

    @Test
    void atualizaLivroMantendoMesmoIsbnNaoConflita() {
        long id = Dados.criarLivro("126", 1);
        given().contentType(ContentType.JSON).body(livro("126", 3))
                .put("/livros/" + id).then().statusCode(200);
    }

    @Test
    void regra9ReduzirTotalAbaixoDeEmprestimosAtivosRetorna409() {
        long livroId = Dados.criarLivro("127", 3);
        long membroId = Dados.criarMembro("a2@x.com");
        Dados.emprestar(livroId, membroId);
        Dados.emprestar(livroId, Dados.criarMembro("a3@x.com"));

        given().contentType(ContentType.JSON).body(livro("127", 1))
                .put("/livros/" + livroId).then().statusCode(409).body("mensagem", notNullValue());
    }

    @Test
    void regra9ReduzirTotalAteIgualAEmprestimosAtivosEPermitido() {
        long livroId = Dados.criarLivro("128", 3);
        Dados.emprestar(livroId, Dados.criarMembro("a4@x.com"));
        Dados.emprestar(livroId, Dados.criarMembro("a5@x.com"));

        given().contentType(ContentType.JSON).body(livro("128", 2))
                .put("/livros/" + livroId).then().statusCode(200)
                .body("exemplaresDisponiveis", org.hamcrest.Matchers.is(0));
    }

    @Test
    void excluiLivroSemEmprestimoAtivo() {
        long id = Dados.criarLivro("129", 1);
        given().delete("/livros/" + id).then().statusCode(204);
        given().get("/livros/" + id).then().statusCode(404);
    }

    @Test
    void excluiLivroInexistenteRetorna404() {
        given().delete("/livros/999999").then().statusCode(404);
    }

    @Test
    void regra8NaoExcluiLivroComEmprestimoAtivo() {
        long livroId = Dados.criarLivro("130", 1);
        long emprestimoId = Dados.emprestar(livroId, Dados.criarMembro("a6@x.com"));

        given().delete("/livros/" + livroId).then().statusCode(409).body("mensagem", notNullValue());

        Dados.devolver(emprestimoId);
        given().delete("/livros/" + livroId).then().statusCode(204);
    }
}
