package br.edu.biblioteca.suporte;

import static io.restassured.RestAssured.given;
import static org.junit.jupiter.api.Assertions.assertEquals;

import io.restassured.http.ContentType;
import io.restassured.response.Response;
import jakarta.inject.Inject;
import org.junit.jupiter.api.BeforeEach;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Base para testes de API: fornece dados válidos e atalhos para as operações mais usadas. */
public abstract class ApiTeste {

    @Inject
    protected RelogioDeTeste relogio;

    @BeforeEach
    void reiniciarRelogio() {
        relogio.reiniciar();
    }

    protected static Map<String, Object> corpoLivro(String isbn, Integer totalExemplares) {
        Map<String, Object> corpo = new HashMap<>();
        corpo.put("titulo", "Clean Code");
        corpo.put("autor", "Robert C. Martin");
        corpo.put("isbn", isbn);
        corpo.put("totalExemplares", totalExemplares);
        return corpo;
    }

    protected static Map<String, Object> corpoMembro(String nome, String email) {
        Map<String, Object> corpo = new HashMap<>();
        corpo.put("nome", nome);
        corpo.put("email", email);
        return corpo;
    }

    protected static String isbnUnico() {
        return "ISBN-" + UUID.randomUUID();
    }

    protected static String emailUnico() {
        return UUID.randomUUID() + "@exemplo.com";
    }

    protected static Long criarLivro(int totalExemplares) {
        return given().contentType(ContentType.JSON)
                .body(corpoLivro(isbnUnico(), totalExemplares))
                .post("/livros")
                .then().statusCode(201)
                .extract().jsonPath().getLong("id");
    }

    protected static Long criarMembro() {
        return given().contentType(ContentType.JSON)
                .body(corpoMembro("Maria", emailUnico()))
                .post("/membros")
                .then().statusCode(201)
                .extract().jsonPath().getLong("id");
    }

    protected static Response emprestar(Long livroId, Long membroId) {
        Map<String, Object> corpo = new HashMap<>();
        corpo.put("livroId", livroId);
        corpo.put("membroId", membroId);
        return given().contentType(ContentType.JSON).body(corpo).post("/emprestimos");
    }

    protected static Long emprestarComSucesso(Long livroId, Long membroId) {
        return emprestar(livroId, membroId)
                .then().statusCode(201)
                .extract().jsonPath().getLong("id");
    }

    protected static Response devolver(Long emprestimoId) {
        return given().post("/emprestimos/{id}/devolucao", emprestimoId);
    }

    protected static Response pagarMultas(Long membroId) {
        return given().post("/membros/{id}/pagamento-multas", membroId);
    }

    protected static int exemplaresDisponiveis(Long livroId) {
        return given().get("/livros/{id}", livroId)
                .then().statusCode(200)
                .extract().jsonPath().getInt("exemplaresDisponiveis");
    }

    /** Compara valores monetários independentemente da escala com que o JSON os representa. */
    protected static void assertValor(Object valorJson, String esperado) {
        assertEquals(0, new BigDecimal(String.valueOf(valorJson)).compareTo(new BigDecimal(esperado)),
                "valor monetário diferente do esperado: " + valorJson);
    }
}
