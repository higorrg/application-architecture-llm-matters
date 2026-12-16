package br.edu.biblioteca;

import jakarta.transaction.Transactional;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Path("/membros")
@Produces(MediaType.APPLICATION_JSON)
public class MembroResource {

    @GET
    public List<Membro> listar() {
        return Membro.listAll();
    }

    @GET
    @Path("{id}")
    public Membro buscar(@PathParam("id") Long id) {
        Membro membro = Membro.findById(id);
        if (membro == null) throw new RegraException(404, "membro não encontrado");
        return membro;
    }

    @POST
    @Transactional
    public Response criar(Membro dados) {
        validar(dados);
        if (Membro.count("email = ?1", dados.email) > 0) throw new RegraException(409, "e-mail já cadastrado");
        Membro membro = new Membro();
        membro.nome = dados.nome;
        membro.email = dados.email;
        membro.persist();
        return Response.status(201).entity(membro).build();
    }

    @PUT
    @Path("{id}")
    @Transactional
    public Membro atualizar(@PathParam("id") Long id, Membro dados) {
        validar(dados);
        Membro membro = Membro.findById(id);
        if (membro == null) throw new RegraException(404, "membro não encontrado");
        if (Membro.count("email = ?1 and id <> ?2", dados.email, id) > 0) {
            throw new RegraException(409, "e-mail já cadastrado");
        }
        membro.nome = dados.nome;
        membro.email = dados.email;
        return membro;
    }

    @DELETE
    @Path("{id}")
    @Transactional
    public Response excluir(@PathParam("id") Long id) {
        Membro membro = Membro.findById(id);
        if (membro == null) throw new RegraException(404, "membro não encontrado");
        if (Emprestimo.count("membroId = ?1 and dataDevolucao is null", id) > 0) {
            throw new RegraException(409, "membro possui empréstimo ativo");
        }
        membro.delete();
        return Response.noContent().build();
    }

    @POST
    @Path("{id}/pagamento-multas")
    @Transactional
    public Map<String, Object> pagarMultas(@PathParam("id") Long id) {
        if (Membro.findById(id) == null) throw new RegraException(404, "membro não encontrado");
        List<Emprestimo> pendentes = Emprestimo.list("membroId = ?1 and multa > 0 and multaPaga = false", id);
        BigDecimal total = new BigDecimal("0.00");
        for (Emprestimo e : pendentes) {
            total = total.add(e.multa);
            e.multaPaga = true;
        }
        return Map.of("totalPago", total);
    }

    private static void validar(Membro m) {
        if (m == null) throw new RegraException(400, "corpo da requisição obrigatório");
        if (vazio(m.nome) || vazio(m.email)) {
            throw new RegraException(400, "nome e email são obrigatórios");
        }
    }

    private static boolean vazio(String s) {
        return s == null || s.isBlank();
    }
}
