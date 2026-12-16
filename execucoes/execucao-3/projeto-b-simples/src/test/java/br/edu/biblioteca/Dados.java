package br.edu.biblioteca;

import static io.restassured.RestAssured.given;

import io.quarkus.narayana.jta.QuarkusTransaction;
import io.restassured.http.ContentType;
import java.time.LocalDate;
import java.util.Map;

class Dados {

    static void limpar() {
        QuarkusTransaction.requiringNew().run(() -> {
            Emprestimo.deleteAll();
            Livro.deleteAll();
            Membro.deleteAll();
        });
    }

    static long criarLivro(String isbn, int total) {
        return given().contentType(ContentType.JSON)
                .body(Map.of("titulo", "Titulo", "autor", "Autor", "isbn", isbn, "totalExemplares", total))
                .post("/livros").then().statusCode(201).extract().jsonPath().getLong("id");
    }

    static long criarMembro(String email) {
        return given().contentType(ContentType.JSON)
                .body(Map.of("nome", "Nome", "email", email))
                .post("/membros").then().statusCode(201).extract().jsonPath().getLong("id");
    }

    static long emprestar(long livroId, long membroId) {
        return given().contentType(ContentType.JSON)
                .body(Map.of("livroId", livroId, "membroId", membroId))
                .post("/emprestimos").then().statusCode(201).extract().jsonPath().getLong("id");
    }

    static void devolver(long emprestimoId) {
        given().post("/emprestimos/" + emprestimoId + "/devolucao").then().statusCode(200);
    }

    /** Cria um emprestimo ativo cujo prazo venceu ha 'diasAtraso' dias (data simulada no banco). */
    static long inserirEmprestimoAtrasado(long livroId, long membroId, long diasAtraso) {
        long[] id = new long[1];
        QuarkusTransaction.requiringNew().run(() -> {
            Livro livro = Livro.findById(livroId);
            livro.exemplaresDisponiveis -= 1;
            LocalDate prevista = LocalDate.now().minusDays(diasAtraso);
            Emprestimo e = new Emprestimo();
            e.livroId = livroId;
            e.membroId = membroId;
            e.dataEmprestimo = prevista.minusDays(14);
            e.dataPrevistaDevolucao = prevista;
            e.multaPaga = false;
            e.persist();
            id[0] = e.id;
        });
        return id[0];
    }
}
