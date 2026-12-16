package br.edu.biblioteca.api;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;

import br.edu.biblioteca.suporte.ApiTeste;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;

import java.util.Map;

@QuarkusTest
class LivroApiTest extends ApiTeste {

    @Test
    void criaLivroComTodosExemplaresDisponiveis() {
        given().contentType(ContentType.JSON).body(corpoLivro(isbnUnico(), 3))
                .post("/livros")
                .then().statusCode(201)
                .body("id", notNullValue())
                .body("titulo", is("Clean Code"))
                .body("totalExemplares", is(3))
                .body("exemplaresDisponiveis", is(3));
    }

    @Test
    void criarComCampoObrigatorioEmBrancoRetorna400() {
        Map<String, Object> corpo = corpoLivro(isbnUnico(), 1);
        corpo.put("titulo", "   ");

        given().contentType(ContentType.JSON).body(corpo)
                .post("/livros")
                .then().statusCode(400)
                .body("mensagem", containsString("titulo"));
    }

    @Test
    void criarSemCorpoRetorna400() {
        given().contentType(ContentType.JSON)
                .post("/livros")
                .then().statusCode(400);
    }

    @Test
    void criarComTotalExemplaresZeroRetorna400() {
        given().contentType(ContentType.JSON).body(corpoLivro(isbnUnico(), 0))
                .post("/livros")
                .then().statusCode(400)
                .body("mensagem", containsString("totalExemplares"));
    }

    @Test
    void criarSemTotalExemplaresRetorna400() {
        given().contentType(ContentType.JSON).body(corpoLivro(isbnUnico(), null))
                .post("/livros")
                .then().statusCode(400);
    }

    @Test
    void criarComIsbnDuplicadoRetorna409() {
        String isbn = isbnUnico();
        given().contentType(ContentType.JSON).body(corpoLivro(isbn, 1)).post("/livros")
                .then().statusCode(201);

        given().contentType(ContentType.JSON).body(corpoLivro(isbn, 2))
                .post("/livros")
                .then().statusCode(409)
                .body("mensagem", containsString("ISBN"));
    }

    @Test
    void listaLivrosCadastrados() {
        Long id = criarLivro(1);

        given().get("/livros")
                .then().statusCode(200)
                .body("id", hasItem(id.intValue()));
    }

    @Test
    void buscaLivroExistente() {
        Long id = criarLivro(2);

        given().get("/livros/{id}", id)
                .then().statusCode(200)
                .body("id", is(id.intValue()))
                .body("exemplaresDisponiveis", is(2));
    }

    @Test
    void buscaLivroInexistenteRetorna404() {
        given().get("/livros/{id}", -1L)
                .then().statusCode(404)
                .body("mensagem", containsString("não encontrado"));
    }

    @Test
    void atualizaDadosEAjustaExemplaresDisponiveisPelaVariacaoDoTotal() {
        Long id = criarLivro(2);
        Long membroId = criarMembro();
        emprestarComSucesso(id, membroId);

        given().contentType(ContentType.JSON).body(corpoLivro(isbnUnico(), 5))
                .put("/livros/{id}", id)
                .then().statusCode(200)
                .body("totalExemplares", is(5))
                .body("exemplaresDisponiveis", is(4));
    }

    @Test
    void atualizarLivroInexistenteRetorna404() {
        given().contentType(ContentType.JSON).body(corpoLivro(isbnUnico(), 1))
                .put("/livros/{id}", -1L)
                .then().statusCode(404);
    }

    @Test
    void atualizarComDadosInvalidosRetorna400() {
        Long id = criarLivro(1);

        given().contentType(ContentType.JSON).body(corpoLivro(isbnUnico(), 0))
                .put("/livros/{id}", id)
                .then().statusCode(400);
    }

    @Test
    void atualizarComIsbnDeOutroLivroRetorna409() {
        String isbnOutro = isbnUnico();
        given().contentType(ContentType.JSON).body(corpoLivro(isbnOutro, 1)).post("/livros")
                .then().statusCode(201);
        Long id = criarLivro(1);

        given().contentType(ContentType.JSON).body(corpoLivro(isbnOutro, 1))
                .put("/livros/{id}", id)
                .then().statusCode(409);
    }

    @Test
    void atualizarMantendoProprioIsbnNaoConflita() {
        String isbn = isbnUnico();
        Long id = given().contentType(ContentType.JSON).body(corpoLivro(isbn, 1)).post("/livros")
                .then().statusCode(201).extract().jsonPath().getLong("id");

        given().contentType(ContentType.JSON).body(corpoLivro(isbn, 2))
                .put("/livros/{id}", id)
                .then().statusCode(200);
    }

    /** Regra 9: o total não pode ficar abaixo dos empréstimos ativos. */
    @Test
    void regra9_totalNaoPodeFicarAbaixoDosEmprestimosAtivos() {
        Long livroId = criarLivro(3);
        emprestarComSucesso(livroId, criarMembro());
        emprestarComSucesso(livroId, criarMembro());

        given().contentType(ContentType.JSON).body(corpoLivro(isbnUnico(), 1))
                .put("/livros/{id}", livroId)
                .then().statusCode(409)
                .body("mensagem", containsString("empréstimos ativos"));
    }

    @Test
    void regra9_totalIgualAoNumeroDeEmprestimosAtivosEPermitido() {
        Long livroId = criarLivro(3);
        emprestarComSucesso(livroId, criarMembro());
        emprestarComSucesso(livroId, criarMembro());

        given().contentType(ContentType.JSON).body(corpoLivro(isbnUnico(), 2))
                .put("/livros/{id}", livroId)
                .then().statusCode(200)
                .body("exemplaresDisponiveis", is(0));
    }

    /** Regra 8: livro com empréstimo ativo não pode ser excluído. */
    @Test
    void regra8_livroComEmprestimoAtivoNaoPodeSerExcluido() {
        Long livroId = criarLivro(1);
        emprestarComSucesso(livroId, criarMembro());

        given().delete("/livros/{id}", livroId)
                .then().statusCode(409)
                .body("mensagem", containsString("empréstimo ativo"));
    }

    @Test
    void regra8_livroSemEmprestimoAtivoPodeSerExcluidoAposDevolucao() {
        Long livroId = criarLivro(1);
        Long emprestimoId = emprestarComSucesso(livroId, criarMembro());
        devolver(emprestimoId).then().statusCode(200);

        given().delete("/livros/{id}", livroId).then().statusCode(204);
        given().get("/livros/{id}", livroId).then().statusCode(404);
    }

    @Test
    void excluirLivroInexistenteRetorna404() {
        given().delete("/livros/{id}", -1L)
                .then().statusCode(404);
    }
}
