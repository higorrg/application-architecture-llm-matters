package br.edu.biblioteca;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasItem;

import br.edu.biblioteca.application.port.out.EmprestimoRepositorio;
import br.edu.biblioteca.domain.Emprestimo;
import io.quarkus.narayana.jta.QuarkusTransaction;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import io.restassured.http.ContentType;
import java.time.LocalDate;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;

@QuarkusTest
class BibliotecaResourceTest {

    @Inject
    EmprestimoRepositorio emprestimos;

    private static String sufixo() {
        return UUID.randomUUID().toString().substring(0, 8);
    }

    private Long criarLivro(int exemplares) {
        String s = sufixo();
        return given().contentType(ContentType.JSON)
                .body(Map.of("titulo", "Livro " + s, "autor", "Autor", "isbn", "ISBN-" + s, "totalExemplares", exemplares))
                .when().post("/livros")
                .then().statusCode(201)
                .extract().jsonPath().getLong("id");
    }

    private Long criarMembro() {
        String s = sufixo();
        return given().contentType(ContentType.JSON)
                .body(Map.of("nome", "Membro " + s, "email", s + "@teste.com"))
                .when().post("/membros")
                .then().statusCode(201)
                .extract().jsonPath().getLong("id");
    }

    private int emprestar(Long livroId, Long membroId) {
        return given().contentType(ContentType.JSON)
                .body(Map.of("livroId", livroId, "membroId", membroId))
                .when().post("/emprestimos")
                .then().extract().statusCode();
    }

    private Long emprestimoValido(Long livroId, Long membroId) {
        return given().contentType(ContentType.JSON)
                .body(Map.of("livroId", livroId, "membroId", membroId))
                .when().post("/emprestimos")
                .then().statusCode(201)
                .extract().jsonPath().getLong("id");
    }

    @Test
    void emprestimoDecrementaDisponiveisEDevolucaoRestaura() {
        Long livro = criarLivro(1);
        Long membro = criarMembro();
        Long emprestimo = emprestimoValido(livro, membro);

        given().when().get("/livros/" + livro)
                .then().body("exemplaresDisponiveis", equalTo(0));

        given().when().post("/emprestimos/" + emprestimo + "/devolucao")
                .then().statusCode(200).body("multa", equalTo(0.0f));

        given().when().get("/livros/" + livro)
                .then().body("exemplaresDisponiveis", equalTo(1));

        given().when().post("/emprestimos/" + emprestimo + "/devolucao")
                .then().statusCode(409);
    }

    @Test
    void livroSemExemplarDisponivelNaoPodeSerEmprestado() {
        Long livro = criarLivro(1);
        emprestimoValido(livro, criarMembro());
        org.junit.jupiter.api.Assertions.assertEquals(409, emprestar(livro, criarMembro()));
    }

    @Test
    void membroNaoPodeTerMaisDeTresEmprestimosAtivos() {
        Long membro = criarMembro();
        emprestimoValido(criarLivro(1), membro);
        emprestimoValido(criarLivro(1), membro);
        emprestimoValido(criarLivro(1), membro);
        org.junit.jupiter.api.Assertions.assertEquals(409, emprestar(criarLivro(1), membro));
    }

    @Test
    void membroComEmprestimoAtrasadoNaoPodeEmprestarEMultaECalculada() {
        Long livro = criarLivro(3);
        Long membro = criarMembro();
        Long atrasado = criarEmprestimoAtrasado(livro, membro, 5);

        org.junit.jupiter.api.Assertions.assertEquals(409, emprestar(livro, membro));

        given().when().post("/emprestimos/" + atrasado + "/devolucao")
                .then().statusCode(200).body("multa", equalTo(10.0f));

        given().when().post("/membros/" + membro + "/pagamento-multas")
                .then().statusCode(200).body("totalPago", equalTo(10.0f));

        double segundoPagamento = given().when().post("/membros/" + membro + "/pagamento-multas")
                .then().statusCode(200)
                .extract().jsonPath().getDouble("totalPago");
        org.junit.jupiter.api.Assertions.assertEquals(0.0, segundoPagamento);
    }

    private Long criarEmprestimoAtrasado(Long livro, Long membro, long diasAtraso) {
        return QuarkusTransaction.requiringNew().call(() -> emprestimos.salvar(
                Emprestimo.reconstituir(null, livro, membro, LocalDate.now().minusDays(14 + diasAtraso),
                        LocalDate.now().minusDays(diasAtraso), null, null, false)).getId());
    }

    @Test
    void multaTemTetoDeVinteReais() {
        Long livro = criarLivro(1);
        Long membro = criarMembro();
        Long atrasado = criarEmprestimoAtrasado(livro, membro, 30);
        given().when().post("/emprestimos/" + atrasado + "/devolucao")
                .then().statusCode(200).body("multa", equalTo(20.0f));
    }

    @Test
    void membroComMultaPendenteNaoPodeEmprestarAteQuitarMulta() {
        Long livro = criarLivro(2);
        Long membro = criarMembro();
        Long atrasado = criarEmprestimoAtrasado(livro, membro, 3);
        given().when().post("/emprestimos/" + atrasado + "/devolucao")
                .then().statusCode(200).body("multa", equalTo(6.0f));

        org.junit.jupiter.api.Assertions.assertEquals(409, emprestar(livro, membro));

        given().when().post("/membros/" + membro + "/pagamento-multas")
                .then().statusCode(200).body("totalPago", equalTo(6.0f));

        org.junit.jupiter.api.Assertions.assertEquals(201, emprestar(livro, membro));
    }

    @Test
    void livroComEmprestimoAtivoNaoPodeSerExcluido() {
        Long livro = criarLivro(1);
        emprestimoValido(livro, criarMembro());
        given().when().delete("/livros/" + livro)
                .then().statusCode(409);
    }

    @Test
    void isbnDuplicadoRetornaConflito() {
        String isbn = "ISBN-" + sufixo();
        given().contentType(ContentType.JSON)
                .body(Map.of("titulo", "A", "autor", "X", "isbn", isbn, "totalExemplares", 1))
                .post("/livros").then().statusCode(201);
        given().contentType(ContentType.JSON)
                .body(Map.of("titulo", "B", "autor", "Y", "isbn", isbn, "totalExemplares", 1))
                .post("/livros").then().statusCode(409);
    }

    @Test
    void reducaoDeExemplaresAbaixoDosEmprestimosAtivosRetornaConflito() {
        Long livro = criarLivro(2);
        emprestimoValido(livro, criarMembro());
        emprestimoValido(livro, criarMembro());
        given().contentType(ContentType.JSON)
                .body(Map.of("titulo", "Novo", "autor", "X", "isbn", "ISBN-" + sufixo(), "totalExemplares", 1))
                .when().put("/livros/" + livro)
                .then().statusCode(409);
    }

    @Test
    void emailDuplicadoDeMembroRetornaConflito() {
        String email = sufixo() + "@teste.com";
        given().contentType(ContentType.JSON)
                .body(Map.of("nome", "A", "email", email)).post("/membros").then().statusCode(201);
        given().contentType(ContentType.JSON)
                .body(Map.of("nome", "B", "email", email)).post("/membros").then().statusCode(409);
    }

    @Test
    void recursoInexistenteRetorna404() {
        given().when().get("/livros/999999999").then().statusCode(404);
        given().when().get("/membros/999999999").then().statusCode(404);
    }

    @Test
    void listaDeLivrosContemLivroCriado() {
        Long livro = criarLivro(1);
        given().when().get("/livros").then().statusCode(200)
                .body("id", hasItem(livro.intValue()));
    }
}
