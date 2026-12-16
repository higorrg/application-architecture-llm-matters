package br.edu.biblioteca;

import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.ws.rs.Consumes;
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

    public record MembroDto(@NotBlank String nome, @NotBlank String email) {
    }

    @POST
    @Transactional
    @Consumes(MediaType.APPLICATION_JSON)
    public Response criar(@Valid MembroDto d) {
        if (Membro.count("email", d.email()) > 0) {
            throw new ErroNegocio(409, "E-mail duplicado");
        }
        Membro m = new Membro();
        m.nome = d.nome();
        m.email = d.email();
        m.persist();
        return Response.status(201).entity(m).build();
    }

    @GET
    public List<Membro> listar() {
        return Membro.listAll();
    }

    @GET
    @Path("{id}")
    public Membro buscar(@PathParam("id") Long id) {
        return achar(id);
    }

    @PUT
    @Path("{id}")
    @Transactional
    @Consumes(MediaType.APPLICATION_JSON)
    public Membro atualizar(@PathParam("id") Long id, @Valid MembroDto d) {
        Membro m = achar(id);
        if (Membro.count("email = ?1 and id <> ?2", d.email(), id) > 0) {
            throw new ErroNegocio(409, "E-mail duplicado");
        }
        m.nome = d.nome();
        m.email = d.email();
        return m;
    }

    @DELETE
    @Path("{id}")
    @Transactional
    public Response excluir(@PathParam("id") Long id) {
        Membro m = achar(id);
        if (Emprestimo.count("membroId = ?1 and dataDevolucao is null", id) > 0) {
            throw new ErroNegocio(409, "Membro possui emprestimo ativo");
        }
        m.delete();
        return Response.noContent().build();
    }

    @POST
    @Path("{id}/pagamento-multas")
    @Transactional
    public Map<String, BigDecimal> pagarMultas(@PathParam("id") Long id) {
        achar(id);
        List<Emprestimo> pendentes = Emprestimo.list("membroId = ?1 and multa > 0 and multaPaga = false", id);
        BigDecimal total = BigDecimal.ZERO.setScale(2);
        for (Emprestimo e : pendentes) {
            total = total.add(e.multa);
            e.multaPaga = true;
        }
        return Map.of("totalPago", total);
    }

    private Membro achar(Long id) {
        Membro m = Membro.findById(id);
        if (m == null) {
            throw new ErroNegocio(404, "Membro nao encontrado");
        }
        return m;
    }
}
