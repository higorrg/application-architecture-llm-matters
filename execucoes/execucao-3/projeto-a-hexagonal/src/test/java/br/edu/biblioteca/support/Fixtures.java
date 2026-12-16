package br.edu.biblioteca.support;

import io.restassured.http.ContentType;
import io.restassured.response.Response;

import java.util.Map;

import static io.restassured.RestAssured.given;

/** Operações HTTP auxiliares para preparar cenários nos testes. */
public final class Fixtures {

    private Fixtures() {
    }

    public static Map<String, Object> livro(String isbn, int totalExemplares) {
        return Map.of("titulo", "Clean Code", "autor", "Robert C. Martin",
                "isbn", isbn, "totalExemplares", totalExemplares);
    }

    public static Map<String, Object> membro(String email) {
        return Map.of("nome", "Maria", "email", email);
    }

    public static Long criarLivro(String isbn, int totalExemplares) {
        return criar("/livros", livro(isbn, totalExemplares)).jsonPath().getLong("id");
    }

    public static Long criarMembro(String email) {
        return criar("/membros", membro(email)).jsonPath().getLong("id");
    }

    public static Response criar(String caminho, Object corpo) {
        return given().contentType(ContentType.JSON).body(corpo)
                .when().post(caminho)
                .then().statusCode(201).extract().response();
    }

    public static Response emprestar(Long livroId, Long membroId) {
        return given().contentType(ContentType.JSON)
                .body(Map.of("livroId", livroId, "membroId", membroId))
                .when().post("/emprestimos");
    }

    public static Long criarEmprestimo(Long livroId, Long membroId) {
        return emprestar(livroId, membroId).then().statusCode(201).extract().jsonPath().getLong("id");
    }

    public static Response devolver(Long emprestimoId) {
        return given().when().post("/emprestimos/{id}/devolucao", emprestimoId);
    }

    public static Response pagarMultas(Long membroId) {
        return given().when().post("/membros/{id}/pagamento-multas", membroId);
    }
}
