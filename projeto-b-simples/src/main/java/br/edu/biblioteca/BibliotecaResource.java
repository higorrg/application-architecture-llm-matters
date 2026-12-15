package br.edu.biblioteca;

import jakarta.transaction.Transactional;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;

@Path("/")
@Produces(MediaType.APPLICATION_JSON)
public class BibliotecaResource {

    public static class PedidoEmprestimo {
        public Long livroId;
        public Long membroId;
    }

    // ---------- Livros ----------

    @POST
    @Path("livros")
    @Transactional
    public Response criarLivro(Livro livro) {
        if (vazio(livro.titulo) || vazio(livro.autor) || vazio(livro.isbn) || livro.totalExemplares < 1) {
            throw erro(400, "dados inválidos");
        }
        if (Livro.find("isbn", livro.isbn).firstResult() != null) {
            throw erro(409, "ISBN duplicado");
        }
        livro.exemplaresDisponiveis = livro.totalExemplares;
        livro.persist();
        return Response.status(201).entity(livro).build();
    }

    @GET
    @Path("livros")
    public List<Livro> listarLivros() {
        return Livro.listAll();
    }

    @GET
    @Path("livros/{id}")
    public Livro buscarLivro(@PathParam("id") Long id) {
        return livroOuErro(id);
    }

    @PUT
    @Path("livros/{id}")
    @Transactional
    public Livro atualizarLivro(@PathParam("id") Long id, Livro dados) {
        Livro livro = livroOuErro(id);
        if (vazio(dados.titulo) || vazio(dados.autor) || vazio(dados.isbn) || dados.totalExemplares < 1) {
            throw erro(400, "dados inválidos");
        }
        Livro outro = Livro.find("isbn", dados.isbn).firstResult();
        if (outro != null && !outro.id.equals(id)) {
            throw erro(409, "ISBN duplicado");
        }
        long ativos = Emprestimo.count("livroId = ?1 and dataDevolucao is null", id);
        if (dados.totalExemplares < ativos) {
            throw erro(409, "total de exemplares menor que empréstimos ativos");
        }
        livro.titulo = dados.titulo;
        livro.autor = dados.autor;
        livro.isbn = dados.isbn;
        livro.totalExemplares = dados.totalExemplares;
        livro.exemplaresDisponiveis = dados.totalExemplares - (int) ativos;
        return livro;
    }

    @DELETE
    @Path("livros/{id}")
    @Transactional
    public Response excluirLivro(@PathParam("id") Long id) {
        Livro livro = livroOuErro(id);
        if (Emprestimo.count("livroId = ?1 and dataDevolucao is null", id) > 0) {
            throw erro(409, "livro possui empréstimo ativo");
        }
        livro.delete();
        return Response.noContent().build();
    }

    // ---------- Membros ----------

    @POST
    @Path("membros")
    @Transactional
    public Response criarMembro(Membro membro) {
        if (vazio(membro.nome) || vazio(membro.email)) {
            throw erro(400, "dados inválidos");
        }
        if (Membro.find("email", membro.email).firstResult() != null) {
            throw erro(409, "e-mail duplicado");
        }
        membro.persist();
        return Response.status(201).entity(membro).build();
    }

    @GET
    @Path("membros")
    public List<Membro> listarMembros() {
        return Membro.listAll();
    }

    @GET
    @Path("membros/{id}")
    public Membro buscarMembro(@PathParam("id") Long id) {
        return membroOuErro(id);
    }

    @PUT
    @Path("membros/{id}")
    @Transactional
    public Membro atualizarMembro(@PathParam("id") Long id, Membro dados) {
        Membro membro = membroOuErro(id);
        if (vazio(dados.nome) || vazio(dados.email)) {
            throw erro(400, "dados inválidos");
        }
        Membro outro = Membro.find("email", dados.email).firstResult();
        if (outro != null && !outro.id.equals(id)) {
            throw erro(409, "e-mail duplicado");
        }
        membro.nome = dados.nome;
        membro.email = dados.email;
        return membro;
    }

    @DELETE
    @Path("membros/{id}")
    @Transactional
    public Response excluirMembro(@PathParam("id") Long id) {
        Membro membro = membroOuErro(id);
        if (Emprestimo.count("membroId = ?1 and dataDevolucao is null", id) > 0) {
            throw erro(409, "membro possui empréstimo ativo");
        }
        membro.delete();
        return Response.noContent().build();
    }

    // ---------- Empréstimos ----------

    @POST
    @Path("emprestimos")
    @Transactional
    public Response criarEmprestimo(PedidoEmprestimo pedido) {
        if (pedido == null || pedido.livroId == null || pedido.membroId == null) {
            throw erro(400, "dados inválidos");
        }
        Livro livro = livroOuErro(pedido.livroId);
        Membro membro = membroOuErro(pedido.membroId);

        if (livro.exemplaresDisponiveis < 1) {
            throw erro(409, "não há exemplares disponíveis");
        }
        long ativos = Emprestimo.count("membroId = ?1 and dataDevolucao is null", membro.id);
        if (ativos >= 3) {
            throw erro(409, "membro atingiu o limite de 3 empréstimos ativos");
        }
        long atrasados = Emprestimo.count(
                "membroId = ?1 and dataDevolucao is null and dataPrevistaDevolucao < ?2",
                membro.id, LocalDate.now());
        if (atrasados > 0) {
            throw erro(409, "membro possui empréstimo em atraso");
        }
        long multasPendentes = Emprestimo.count("membroId = ?1 and multa > 0 and multaPaga = false", membro.id);
        if (multasPendentes > 0) {
            throw erro(409, "membro possui multa pendente");
        }

        Emprestimo emprestimo = new Emprestimo();
        emprestimo.livroId = livro.id;
        emprestimo.membroId = membro.id;
        emprestimo.dataEmprestimo = LocalDate.now();
        emprestimo.dataPrevistaDevolucao = LocalDate.now().plusDays(14);
        emprestimo.multa = null;
        emprestimo.multaPaga = false;
        emprestimo.persist();

        livro.exemplaresDisponiveis = livro.exemplaresDisponiveis - 1;
        return Response.status(201).entity(emprestimo).build();
    }

    @GET
    @Path("emprestimos")
    public List<Emprestimo> listarEmprestimos() {
        return Emprestimo.listAll();
    }

    @POST
    @Path("emprestimos/{id}/devolucao")
    @Transactional
    public Emprestimo devolver(@PathParam("id") Long id) {
        Emprestimo emprestimo = emprestimoOuErro(id);
        if (emprestimo.dataDevolucao != null) {
            throw erro(409, "empréstimo já devolvido");
        }
        LocalDate hoje = LocalDate.now();
        emprestimo.dataDevolucao = hoje;

        long diasAtraso = Math.max(0, ChronoUnit.DAYS.between(emprestimo.dataPrevistaDevolucao, hoje));
        emprestimo.multa = BigDecimal.valueOf(diasAtraso)
                .multiply(new BigDecimal("2.00"))
                .min(new BigDecimal("20.00"));

        Livro livro = livroOuErro(emprestimo.livroId);
        livro.exemplaresDisponiveis = livro.exemplaresDisponiveis + 1;
        return emprestimo;
    }

    @POST
    @Path("membros/{id}/pagamento-multas")
    @Transactional
    public Map<String, Object> pagarMultas(@PathParam("id") Long id) {
        membroOuErro(id);
        List<Emprestimo> pendentes = Emprestimo.list(
                "membroId = ?1 and multa > 0 and multaPaga = false", id);
        BigDecimal total = BigDecimal.ZERO;
        for (Emprestimo e : pendentes) {
            total = total.add(e.multa);
            e.multaPaga = true;
        }
        return Map.of("totalPago", total);
    }

    // ---------- Auxiliares ----------

    private Livro livroOuErro(Long id) {
        Livro livro = Livro.findById(id);
        if (livro == null) {
            throw erro(404, "livro não encontrado");
        }
        return livro;
    }

    private Membro membroOuErro(Long id) {
        Membro membro = Membro.findById(id);
        if (membro == null) {
            throw erro(404, "membro não encontrado");
        }
        return membro;
    }

    private Emprestimo emprestimoOuErro(Long id) {
        Emprestimo emprestimo = Emprestimo.findById(id);
        if (emprestimo == null) {
            throw erro(404, "empréstimo não encontrado");
        }
        return emprestimo;
    }

    private static boolean vazio(String texto) {
        return texto == null || texto.isBlank();
    }

    private WebApplicationException erro(int status, String mensagem) {
        return new WebApplicationException(
                Response.status(status)
                        .type(MediaType.APPLICATION_JSON)
                        .entity(Map.of("mensagem", mensagem))
                        .build());
    }
}
