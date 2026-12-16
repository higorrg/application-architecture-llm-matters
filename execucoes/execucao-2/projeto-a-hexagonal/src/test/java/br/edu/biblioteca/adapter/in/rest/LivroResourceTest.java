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
class LivroResourceTest extends TesteDeIntegracao {

    @Test
    void cadastraLivroComExemplaresDisponiveisIgualAoTotal() {
        criarLivroResposta("Dom Casmurro", "Machado de Assis", "978-1", 3)
                .then()
                .statusCode(201)
                .header("Location", notNullValue())
                .body("titulo", equalTo("Dom Casmurro"))
                .body("totalExemplares", equalTo(3))
                .body("exemplaresDisponiveis", equalTo(3));
    }

    @Test
    void rejeitaCadastroComTituloEmBranco() {
        criarLivroResposta("   ", "Autor", "978-2", 1)
                .then().statusCode(400).body("mensagem", notNullValue());
    }

    @Test
    void rejeitaCadastroSemAutor() {
        criarLivroResposta("Titulo", null, "978-3", 1)
                .then().statusCode(400);
    }

    @Test
    void rejeitaCadastroSemIsbn() {
        criarLivroResposta("Titulo", "Autor", "", 1)
                .then().statusCode(400);
    }

    @Test
    void rejeitaCadastroComTotalExemplaresZero() {
        criarLivroResposta("Titulo", "Autor", "978-4", 0)
                .then().statusCode(400).body("mensagem", containsString("totalExemplares"));
    }

    @Test
    void rejeitaCadastroSemTotalExemplares() {
        criarLivroResposta("Titulo", "Autor", "978-5", null)
                .then().statusCode(400);
    }

    @Test
    void rejeitaCorpoAusente() {
        given().contentType("application/json").when().post("/livros")
                .then().statusCode(400);
    }

    @Test
    void rejeitaIsbnDuplicadoNoCadastro() {
        criarLivro("978-DUP", 1);
        criarLivroResposta("Outro", "Outro autor", "978-DUP", 1)
                .then().statusCode(409).body("mensagem", containsString("978-DUP"));
    }

    @Test
    void listaLivrosCadastrados() {
        criarLivro("978-L1", 1);
        criarLivro("978-L2", 2);
        given().when().get("/livros")
                .then().statusCode(200).body("$", hasSize(2));
    }

    @Test
    void buscaLivroPorId() {
        Long id = criarLivro("978-B1", 2);
        given().when().get("/livros/{id}", id)
                .then().statusCode(200).body("id", equalTo(id.intValue())).body("isbn", equalTo("978-B1"));
    }

    @Test
    void retornaNaoEncontradoAoBuscarLivroInexistente() {
        buscarLivro(999_999L).then().statusCode(404).body("mensagem", notNullValue());
    }

    @Test
    void atualizaDadosDoLivroEmSucesso() {
        Long id = criarLivro("978-U1", 2);
        given().contentType("application/json")
                .body(Map.of("titulo", "Novo titulo", "autor", "Novo autor", "isbn", "978-U1", "totalExemplares", 5))
                .when().put("/livros/{id}", id)
                .then().statusCode(200)
                .body("titulo", equalTo("Novo titulo"))
                .body("totalExemplares", equalTo(5))
                .body("exemplaresDisponiveis", equalTo(5));
    }

    @Test
    void atualizacaoRecalculaDisponiveisConsiderandoEmprestimosAtivos() {
        Long livroId = criarLivro("978-U2", 3);
        criarMembro("u2@teste.com");
        Long membroId = criarMembro("u2b@teste.com");
        emprestar(livroId, membroId);

        given().contentType("application/json")
                .body(Map.of("titulo", "T", "autor", "A", "isbn", "978-U2", "totalExemplares", 4))
                .when().put("/livros/{id}", livroId)
                .then().statusCode(200).body("exemplaresDisponiveis", equalTo(3));
    }

    @Test
    void atualizacaoRetornaNaoEncontradoParaLivroInexistente() {
        given().contentType("application/json")
                .body(Map.of("titulo", "T", "autor", "A", "isbn", "978-X", "totalExemplares", 1))
                .when().put("/livros/{id}", 999_999L)
                .then().statusCode(404);
    }

    @Test
    void atualizacaoRejeitaCamposInvalidos() {
        Long id = criarLivro("978-U3", 1);
        given().contentType("application/json")
                .body(Map.of("titulo", "", "autor", "A", "isbn", "978-U3", "totalExemplares", 1))
                .when().put("/livros/{id}", id)
                .then().statusCode(400);
    }

    @Test
    void atualizacaoRejeitaIsbnJaUsadoPorOutroLivro() {
        criarLivro("978-OUTRO", 1);
        Long id = criarLivro("978-MEU", 1);
        given().contentType("application/json")
                .body(Map.of("titulo", "T", "autor", "A", "isbn", "978-OUTRO", "totalExemplares", 1))
                .when().put("/livros/{id}", id)
                .then().statusCode(409);
    }

    @Test
    void atualizacaoPodeManterOProprioIsbn() {
        Long id = criarLivro("978-PROPRIO", 1);
        given().contentType("application/json")
                .body(Map.of("titulo", "T2", "autor", "A", "isbn", "978-PROPRIO", "totalExemplares", 1))
                .when().put("/livros/{id}", id)
                .then().statusCode(200);
    }

    @Test
    void regra9ImpedeReduzirTotalAbaixoDosEmprestimosAtivos() {
        Long livroId = criarLivro("978-R9", 2);
        emprestar(livroId, criarMembro("r9a@teste.com"));
        emprestar(livroId, criarMembro("r9b@teste.com"));

        given().contentType("application/json")
                .body(Map.of("titulo", "T", "autor", "A", "isbn", "978-R9", "totalExemplares", 1))
                .when().put("/livros/{id}", livroId)
                .then().statusCode(409).body("mensagem", containsString("empréstimos ativos"));
    }

    @Test
    void regra9PermiteReduzirTotalAteIgualAoNumeroDeEmprestimosAtivos() {
        Long livroId = criarLivro("978-R9B", 3);
        emprestar(livroId, criarMembro("r9c@teste.com"));

        given().contentType("application/json")
                .body(Map.of("titulo", "T", "autor", "A", "isbn", "978-R9B", "totalExemplares", 1))
                .when().put("/livros/{id}", livroId)
                .then().statusCode(200).body("exemplaresDisponiveis", equalTo(0));
    }

    @Test
    void excluiLivroSemEmprestimoAtivo() {
        Long id = criarLivro("978-DEL", 1);
        given().when().delete("/livros/{id}", id).then().statusCode(204);
        buscarLivro(id).then().statusCode(404);
    }

    @Test
    void excluirLivroInexistenteRetornaNaoEncontrado() {
        given().when().delete("/livros/{id}", 999_999L).then().statusCode(404);
    }

    @Test
    void regra8ImpedeExcluirLivroComEmprestimoAtivo() {
        Long livroId = criarLivro("978-R8", 1);
        emprestar(livroId, criarMembro("r8@teste.com"));
        given().when().delete("/livros/{id}", livroId)
                .then().statusCode(409).body("mensagem", containsString("empréstimo ativo"));
    }

    @Test
    void regra8PermiteExcluirLivroAposDevolucao() {
        Long livroId = criarLivro("978-R8B", 1);
        Long emprestimoId = emprestar(livroId, criarMembro("r8b@teste.com"));
        devolverResposta(emprestimoId).then().statusCode(200);
        given().when().delete("/livros/{id}", livroId).then().statusCode(204);
    }
}
