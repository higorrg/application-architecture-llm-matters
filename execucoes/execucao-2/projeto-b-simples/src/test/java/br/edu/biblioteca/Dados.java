package br.edu.biblioteca;

import io.quarkus.narayana.jta.QuarkusTransaction;
import io.restassured.http.ContentType;

import java.time.LocalDate;
import java.util.Map;
import java.util.UUID;

import static io.restassured.RestAssured.given;

class Dados {

    static String unico() {
        return UUID.randomUUID().toString().substring(0, 8);
    }

    static Map<String, Object> livro(int total) {
        return Map.of("titulo", "Titulo", "autor", "Autor", "isbn", "ISBN-" + unico(), "totalExemplares", total);
    }

    static long criarLivro(int total) {
        return given().contentType(ContentType.JSON).body(livro(total))
                .post("/livros").then().statusCode(201).extract().jsonPath().getLong("id");
    }

    static long criarMembro() {
        return given().contentType(ContentType.JSON)
                .body(Map.of("nome", "Fulano", "email", unico() + "@exemplo.com"))
                .post("/membros").then().statusCode(201).extract().jsonPath().getLong("id");
    }

    static long emprestar(long livroId, long membroId) {
        return given().contentType(ContentType.JSON)
                .body(Map.of("livroId", livroId, "membroId", membroId))
                .post("/emprestimos").then().statusCode(201).extract().jsonPath().getLong("id");
    }

    static int disponiveis(long livroId) {
        return given().get("/livros/" + livroId).then().statusCode(200)
                .extract().jsonPath().getInt("exemplaresDisponiveis");
    }

    /** Recua a data prevista de devolução do empréstimo em {@code dias} dias antes de hoje. */
    static void atrasar(long emprestimoId, long dias) {
        QuarkusTransaction.requiringNew().run(() -> {
            Emprestimo e = Emprestimo.findById(emprestimoId);
            LocalDate hoje = LocalDate.now();
            e.dataEmprestimo = hoje.minusDays(dias + 14);
            e.dataPrevistaDevolucao = hoje.minusDays(dias);
        });
    }

    /** Insere direto no banco um empréstimo já devolvido com multa pendente. */
    static void inserirMultaPendente(long livroId, long membroId, String multa) {
        QuarkusTransaction.requiringNew().run(() -> {
            Emprestimo e = new Emprestimo();
            e.livroId = livroId;
            e.membroId = membroId;
            e.dataEmprestimo = LocalDate.now().minusDays(20);
            e.dataPrevistaDevolucao = LocalDate.now().minusDays(6);
            e.dataDevolucao = LocalDate.now();
            e.multa = new java.math.BigDecimal(multa);
            e.persist();
        });
    }

    static void limpar() {
        QuarkusTransaction.requiringNew().run(() -> {
            Emprestimo.deleteAll();
            Livro.deleteAll();
            Membro.deleteAll();
        });
    }
}
