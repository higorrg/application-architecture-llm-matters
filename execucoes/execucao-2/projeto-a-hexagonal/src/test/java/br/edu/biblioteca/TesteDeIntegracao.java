package br.edu.biblioteca;

import io.quarkus.narayana.jta.QuarkusTransaction;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;

import java.time.LocalDate;
import java.util.Map;

import static io.restassured.RestAssured.given;

public abstract class TesteDeIntegracao {

    @Inject
    EntityManager em;

    @Inject
    protected RelogioDeTeste relogio;

    @BeforeEach
    void limparBancoERelogio() {
        QuarkusTransaction.requiringNew().run(() -> {
            em.createQuery("delete from EmprestimoEntity").executeUpdate();
            em.createQuery("delete from LivroEntity").executeUpdate();
            em.createQuery("delete from MembroEntity").executeUpdate();
        });
        relogio.definir(LocalDate.now());
    }

    protected Response criarLivroResposta(String titulo, String autor, String isbn, Object totalExemplares) {
        Map<String, Object> corpo = new java.util.HashMap<>();
        corpo.put("titulo", titulo);
        corpo.put("autor", autor);
        corpo.put("isbn", isbn);
        corpo.put("totalExemplares", totalExemplares);
        return given().contentType(ContentType.JSON).body(corpo).when().post("/livros");
    }

    protected Long criarLivro(String isbn, int totalExemplares) {
        return criarLivroResposta("Dom Casmurro", "Machado de Assis", isbn, totalExemplares)
                .then().statusCode(201).extract().jsonPath().getLong("id");
    }

    protected Response criarMembroResposta(String nome, String email) {
        Map<String, Object> corpo = new java.util.HashMap<>();
        corpo.put("nome", nome);
        corpo.put("email", email);
        return given().contentType(ContentType.JSON).body(corpo).when().post("/membros");
    }

    protected Long criarMembro(String email) {
        return criarMembroResposta("Ana Souza", email).then().statusCode(201).extract().jsonPath().getLong("id");
    }

    protected Response emprestarResposta(Long livroId, Long membroId) {
        Map<String, Object> corpo = new java.util.HashMap<>();
        corpo.put("livroId", livroId);
        corpo.put("membroId", membroId);
        return given().contentType(ContentType.JSON).body(corpo).when().post("/emprestimos");
    }

    protected Long emprestar(Long livroId, Long membroId) {
        return emprestarResposta(livroId, membroId).then().statusCode(201).extract().jsonPath().getLong("id");
    }

    protected Response devolverResposta(Long emprestimoId) {
        return given().when().post("/emprestimos/{id}/devolucao", emprestimoId);
    }

    protected Response pagarMultasResposta(Long membroId) {
        return given().when().post("/membros/{id}/pagamento-multas", membroId);
    }

    protected Response buscarLivro(Long id) {
        return given().when().get("/livros/{id}", id);
    }
}
