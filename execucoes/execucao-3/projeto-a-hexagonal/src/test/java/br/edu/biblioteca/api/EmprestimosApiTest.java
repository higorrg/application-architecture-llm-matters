package br.edu.biblioteca.api;

import br.edu.biblioteca.support.AbstractIntegrationTest;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Map;

import static br.edu.biblioteca.support.Fixtures.criarEmprestimo;
import static br.edu.biblioteca.support.Fixtures.criarLivro;
import static br.edu.biblioteca.support.Fixtures.criarMembro;
import static br.edu.biblioteca.support.Fixtures.devolver;
import static br.edu.biblioteca.support.Fixtures.emprestar;
import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.nullValue;

@QuarkusTest
class EmprestimosApiTest extends AbstractIntegrationTest {

    @Test
    void criaEmprestimoComDatasDePrazoDeQuatorzeDias() {
        Long livroId = criarLivro("2001", 1);
        Long membroId = criarMembro("a@x.com");
        LocalDate hoje = LocalDate.now();

        emprestar(livroId, membroId).then()
                .statusCode(201)
                .body("id", notNullValue())
                .body("livroId", equalTo(livroId.intValue()))
                .body("membroId", equalTo(membroId.intValue()))
                .body("dataEmprestimo", equalTo(hoje.toString()))
                .body("dataPrevistaDevolucao", equalTo(hoje.plusDays(14).toString()))
                .body("dataDevolucao", nullValue())
                .body("multa", nullValue());
    }

    @Test
    void listaEmprestimos() {
        criarEmprestimo(criarLivro("2002", 1), criarMembro("a@x.com"));

        given().when().get("/emprestimos").then().statusCode(200).body("$", hasSize(1));
    }

    @Test
    void emprestimoSemLivroIdRetorna400() {
        given().contentType(ContentType.JSON).body(Map.of("membroId", criarMembro("a@x.com")))
                .when().post("/emprestimos")
                .then().statusCode(400)
                .body("mensagem", notNullValue());
    }

    @Test
    void emprestimoSemMembroIdRetorna400() {
        given().contentType(ContentType.JSON).body(Map.of("livroId", criarLivro("2003", 1)))
                .when().post("/emprestimos")
                .then().statusCode(400);
    }

    @Test
    void emprestimoDeLivroInexistenteRetorna404() {
        emprestar(999999L, criarMembro("a@x.com")).then().statusCode(404).body("mensagem", notNullValue());
    }

    @Test
    void emprestimoParaMembroInexistenteRetorna404() {
        emprestar(criarLivro("2004", 1), 999999L).then().statusCode(404);
    }

    @Test
    void devolucaoRegistraDataEMultaZeroNoPrazo() {
        Long emprestimoId = criarEmprestimo(criarLivro("2005", 1), criarMembro("a@x.com"));

        devolver(emprestimoId).then()
                .statusCode(200)
                .body("id", equalTo(emprestimoId.intValue()))
                .body("dataDevolucao", equalTo(LocalDate.now().toString()))
                .body("multaPaga", equalTo(false));
    }

    @Test
    void devolucaoDeEmprestimoInexistenteRetorna404() {
        devolver(999999L).then().statusCode(404).body("mensagem", notNullValue());
    }

    @Test
    void devolucaoDeEmprestimoJaDevolvidoRetorna409() {
        Long emprestimoId = criarEmprestimo(criarLivro("2006", 1), criarMembro("a@x.com"));
        devolver(emprestimoId).then().statusCode(200);

        devolver(emprestimoId).then().statusCode(409).body("mensagem", notNullValue());
    }
}
