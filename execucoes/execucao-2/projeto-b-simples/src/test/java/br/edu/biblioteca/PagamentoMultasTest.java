package br.edu.biblioteca;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@QuarkusTest
class PagamentoMultasTest {

    @BeforeEach
    void limpar() {
        Dados.limpar();
    }

    @Test
    void regra7PagamentoQuitaTodasAsMultasPendentesDeUmaVez() {
        long membro = Dados.criarMembro();
        long e1 = Dados.emprestar(Dados.criarLivro(1), membro);
        long e2 = Dados.emprestar(Dados.criarLivro(1), membro);
        Dados.atrasar(e1, 2);
        Dados.atrasar(e2, 4);
        given().post("/emprestimos/" + e1 + "/devolucao").then().statusCode(200);
        given().post("/emprestimos/" + e2 + "/devolucao").then().statusCode(200);

        given().post("/membros/" + membro + "/pagamento-multas")
                .then().statusCode(200).body("totalPago", is(12.0F));
        // nada mais pendente: um segundo pagamento não cobra nada
        given().post("/membros/" + membro + "/pagamento-multas")
                .then().statusCode(200).body("totalPago", is(0.0F));
    }

    @Test
    void pagamentoIgnoraMultasDeOutrosMembros() {
        long membro = Dados.criarMembro();
        long outro = Dados.criarMembro();
        long emprestimoDoOutro = Dados.emprestar(Dados.criarLivro(1), outro);
        Dados.atrasar(emprestimoDoOutro, 7);
        given().post("/emprestimos/" + emprestimoDoOutro + "/devolucao").then().statusCode(200);

        given().post("/membros/" + membro + "/pagamento-multas")
                .then().statusCode(200).body("totalPago", is(0.0F));
        given().post("/membros/" + outro + "/pagamento-multas")
                .then().statusCode(200).body("totalPago", is(14.0F));
    }

    @Test
    void pagamentoDeMembroInexistenteRetorna404() {
        given().post("/membros/999999/pagamento-multas")
                .then().statusCode(404).body("mensagem", notNullValue());
    }
}
