package br.edu.biblioteca;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@QuarkusTest
class EmprestimoTest {

    @BeforeEach
    void limpar() {
        Dados.limpar();
    }

    private static Map<String, Object> corpo(long livro, long membro) {
        return Map.of("livroId", livro, "membroId", membro);
    }

    @Test
    void criarEmprestimoRetorna201ComPrazoDe14DiasEReduzDisponiveis() {
        long livro = Dados.criarLivro(2);
        long membro = Dados.criarMembro();
        given().contentType(ContentType.JSON).body(corpo(livro, membro))
                .post("/emprestimos")
                .then().statusCode(201)
                .body("id", notNullValue())
                .body("dataEmprestimo", is(LocalDate.now().toString()))
                .body("dataPrevistaDevolucao", is(LocalDate.now().plusDays(14).toString()))
                .body("dataDevolucao", nullValue())
                .body("multa", nullValue());
        org.junit.jupiter.api.Assertions.assertEquals(1, Dados.disponiveis(livro));
    }

    @Test
    void criarEmprestimoComCamposFaltandoRetorna400() {
        given().contentType(ContentType.JSON).body(Map.of("livroId", 1))
                .post("/emprestimos").then().statusCode(400).body("mensagem", notNullValue());
        given().contentType(ContentType.JSON).post("/emprestimos").then().statusCode(400);
    }

    @Test
    void criarEmprestimoComLivroOuMembroInexistenteRetorna404() {
        long livro = Dados.criarLivro(1);
        long membro = Dados.criarMembro();
        given().contentType(ContentType.JSON).body(corpo(999999, membro))
                .post("/emprestimos").then().statusCode(404);
        given().contentType(ContentType.JSON).body(corpo(livro, 999999))
                .post("/emprestimos").then().statusCode(404);
    }

    @Test
    void regra1LivroSemExemplarDisponivelRetorna409() {
        long livro = Dados.criarLivro(1);
        Dados.emprestar(livro, Dados.criarMembro());
        given().contentType(ContentType.JSON).body(corpo(livro, Dados.criarMembro()))
                .post("/emprestimos").then().statusCode(409).body("mensagem", notNullValue());
    }

    @Test
    void regra1DevolucaoLiberaExemplarParaNovoEmprestimo() {
        long livro = Dados.criarLivro(1);
        long primeiro = Dados.emprestar(livro, Dados.criarMembro());
        given().post("/emprestimos/" + primeiro + "/devolucao").then().statusCode(200);
        given().contentType(ContentType.JSON).body(corpo(livro, Dados.criarMembro()))
                .post("/emprestimos").then().statusCode(201);
    }

    @Test
    void regra2MembroNaoPodeTerMaisDeTresEmprestimosAtivos() {
        long membro = Dados.criarMembro();
        Dados.emprestar(Dados.criarLivro(1), membro);
        Dados.emprestar(Dados.criarLivro(1), membro);
        Dados.emprestar(Dados.criarLivro(1), membro);
        long quarto = Dados.criarLivro(1);
        given().contentType(ContentType.JSON).body(corpo(quarto, membro))
                .post("/emprestimos").then().statusCode(409).body("mensagem", notNullValue());
        org.junit.jupiter.api.Assertions.assertEquals(1, Dados.disponiveis(quarto));
    }

    @Test
    void regra2DevolucaoPermiteNovoEmprestimoAposTresAtivos() {
        long membro = Dados.criarMembro();
        long primeiro = Dados.emprestar(Dados.criarLivro(1), membro);
        Dados.emprestar(Dados.criarLivro(1), membro);
        Dados.emprestar(Dados.criarLivro(1), membro);
        given().post("/emprestimos/" + primeiro + "/devolucao").then().statusCode(200);
        given().contentType(ContentType.JSON).body(corpo(Dados.criarLivro(1), membro))
                .post("/emprestimos").then().statusCode(201);
    }

    @Test
    void regra3MembroComEmprestimoAtrasadoNaoPodeEmprestar() {
        long membro = Dados.criarMembro();
        long emprestimo = Dados.emprestar(Dados.criarLivro(1), membro);
        Dados.atrasar(emprestimo, 1);
        long outro = Dados.criarLivro(1);
        given().contentType(ContentType.JSON).body(corpo(outro, membro))
                .post("/emprestimos").then().statusCode(409).body("mensagem", notNullValue());
        org.junit.jupiter.api.Assertions.assertEquals(1, Dados.disponiveis(outro));
    }

    @Test
    void regra3EmprestimoQueVenceHojeNaoCaracterizaAtraso() {
        long membro = Dados.criarMembro();
        long emprestimo = Dados.emprestar(Dados.criarLivro(1), membro);
        Dados.atrasar(emprestimo, 0);
        given().contentType(ContentType.JSON).body(corpo(Dados.criarLivro(1), membro))
                .post("/emprestimos").then().statusCode(201);
    }

    @Test
    void regra6MembroComMultaPendenteNaoPodeEmprestar() {
        long membro = Dados.criarMembro();
        long emprestimo = Dados.emprestar(Dados.criarLivro(1), membro);
        Dados.atrasar(emprestimo, 3);
        given().post("/emprestimos/" + emprestimo + "/devolucao").then().statusCode(200).body("multa", is(6.0F));
        long outro = Dados.criarLivro(1);
        given().contentType(ContentType.JSON).body(corpo(outro, membro))
                .post("/emprestimos").then().statusCode(409)
                .body("mensagem", is("membro possui multa pendente"));
        org.junit.jupiter.api.Assertions.assertEquals(1, Dados.disponiveis(outro));
    }

    @Test
    void regra6PagamentoDeMultaLiberaNovoEmprestimo() {
        long membro = Dados.criarMembro();
        long emprestimo = Dados.emprestar(Dados.criarLivro(1), membro);
        Dados.atrasar(emprestimo, 3);
        given().post("/emprestimos/" + emprestimo + "/devolucao").then().statusCode(200);
        given().post("/membros/" + membro + "/pagamento-multas").then().statusCode(200).body("totalPago", is(6.0F));
        given().contentType(ContentType.JSON).body(corpo(Dados.criarLivro(1), membro))
                .post("/emprestimos").then().statusCode(201);
    }

    @Test
    void ordemDasVerificacoesExemplarAntesDeMultaPendente() {
        long livro = Dados.criarLivro(1);
        long membro = Dados.criarMembro();
        long emprestimo = Dados.emprestar(Dados.criarLivro(1), membro);
        Dados.atrasar(emprestimo, 1);
        given().post("/emprestimos/" + emprestimo + "/devolucao").then().statusCode(200);
        Dados.emprestar(livro, Dados.criarMembro());
        given().contentType(ContentType.JSON).body(corpo(livro, membro))
                .post("/emprestimos").then().statusCode(409)
                .body("mensagem", is("livro sem exemplares disponíveis"));
    }

    @Test
    void ordemDasVerificacoesMultaPendenteAposLimiteDeTresAtivos() {
        long membro = Dados.criarMembro();
        Dados.emprestar(Dados.criarLivro(1), membro);
        Dados.emprestar(Dados.criarLivro(1), membro);
        Dados.emprestar(Dados.criarLivro(1), membro);
        // multa pendente inserida direto no banco, pois a API bloquearia os empréstimos acima
        Dados.inserirMultaPendente(Dados.criarLivro(1), membro, "2.00");
        given().contentType(ContentType.JSON).body(corpo(Dados.criarLivro(1), membro))
                .post("/emprestimos").then().statusCode(409)
                .body("mensagem", is("membro já possui 3 empréstimos ativos"));
    }

    @Test
    void listarEmprestimosRetorna200() {
        long emprestimo = Dados.emprestar(Dados.criarLivro(1), Dados.criarMembro());
        given().get("/emprestimos").then().statusCode(200).body("id", hasItem((int) emprestimo));
    }

    @Test
    void regra4DevolucaoRegistraDataEAumentaDisponiveis() {
        long livro = Dados.criarLivro(2);
        long emprestimo = Dados.emprestar(livro, Dados.criarMembro());
        given().post("/emprestimos/" + emprestimo + "/devolucao")
                .then().statusCode(200)
                .body("dataDevolucao", is(LocalDate.now().toString()));
        org.junit.jupiter.api.Assertions.assertEquals(2, Dados.disponiveis(livro));
    }

    @Test
    void regra5DevolucaoNoPrazoGeraMultaZero() {
        long emprestimo = Dados.emprestar(Dados.criarLivro(1), Dados.criarMembro());
        given().post("/emprestimos/" + emprestimo + "/devolucao")
                .then().statusCode(200).body("multa", is(0.0F));
    }

    @Test
    void regra5DevolucaoAtrasadaCobraDoisReaisPorDia() {
        long emprestimo = Dados.emprestar(Dados.criarLivro(1), Dados.criarMembro());
        Dados.atrasar(emprestimo, 5);
        given().post("/emprestimos/" + emprestimo + "/devolucao")
                .then().statusCode(200).body("multa", is(10.0F));
    }

    @Test
    void regra5MultaAbaixoDoTetoNaoEhLimitada() {
        long emprestimo = Dados.emprestar(Dados.criarLivro(1), Dados.criarMembro());
        Dados.atrasar(emprestimo, 9);
        given().post("/emprestimos/" + emprestimo + "/devolucao")
                .then().statusCode(200).body("multa", is(18.0F));
    }

    @Test
    void regra5MultaTetoDeVinteReaisPorEmprestimo() {
        long emprestimo = Dados.emprestar(Dados.criarLivro(1), Dados.criarMembro());
        Dados.atrasar(emprestimo, 10);
        given().post("/emprestimos/" + emprestimo + "/devolucao")
                .then().statusCode(200).body("multa", is(20.0F));
    }

    @Test
    void regra5MultaNaoPassaDoTetoParaAtrasoLongo() {
        long emprestimo = Dados.emprestar(Dados.criarLivro(1), Dados.criarMembro());
        Dados.atrasar(emprestimo, 200);
        given().post("/emprestimos/" + emprestimo + "/devolucao")
                .then().statusCode(200).body("multa", is(20.0F));
    }

    @Test
    void devolverEmprestimoJaDevolvidoRetorna409() {
        long emprestimo = Dados.emprestar(Dados.criarLivro(1), Dados.criarMembro());
        given().post("/emprestimos/" + emprestimo + "/devolucao").then().statusCode(200);
        given().post("/emprestimos/" + emprestimo + "/devolucao")
                .then().statusCode(409).body("mensagem", notNullValue());
    }

    @Test
    void devolverEmprestimoInexistenteRetorna404() {
        given().post("/emprestimos/999999/devolucao").then().statusCode(404).body("mensagem", notNullValue());
    }
}
