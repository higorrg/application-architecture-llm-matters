package br.edu.biblioteca;

import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.validation.Validator;
import jakarta.validation.constraints.NotBlank;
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

    @Inject
    Validator validator;

    public record MembroDto(@NotBlank String nome, @NotBlank String email) {}

    @GET
    public List<Membro> listar() {
        return Membro.listAll();
    }

    @GET
    @Path("{id}")
    public Membro buscar(@PathParam("id") Long id) {
        return encontrar(id);
    }

    @POST
    @Transactional
    public Response criar(MembroDto dto) {
        validar(dto);
        if (Membro.count("email", dto.email()) > 0) {
            throw new Erro(409, "email duplicado");
        }
        Membro m = new Membro();
        m.nome = dto.nome();
        m.email = dto.email();
        m.persist();
        return Response.status(201).entity(m).build();
    }

    @PUT
    @Path("{id}")
    @Transactional
    public Membro atualizar(@PathParam("id") Long id, MembroDto dto) {
        validar(dto);
        Membro m = encontrar(id);
        if (Membro.count("email = ?1 and id <> ?2", dto.email(), id) > 0) {
            throw new Erro(409, "email duplicado");
        }
        m.nome = dto.nome();
        m.email = dto.email();
        return m;
    }

    @DELETE
    @Path("{id}")
    @Transactional
    public Response excluir(@PathParam("id") Long id) {
        Membro m = encontrar(id);
        if (Emprestimo.count("membroId = ?1 and dataDevolucao is null", id) > 0) {
            throw new Erro(409, "membro possui emprestimo ativo");
        }
        m.delete();
        return Response.noContent().build();
    }

    @POST
    @Path("{id}/pagamento-multas")
    @Transactional
    public Map<String, Object> pagarMultas(@PathParam("id") Long id) {
        encontrar(id);
        List<Emprestimo> pendentes = Emprestimo.list("membroId = ?1 and multa > 0 and multaPaga = false", id);
        BigDecimal total = BigDecimal.ZERO.setScale(2);
        for (Emprestimo e : pendentes) {
            total = total.add(e.multa);
            e.multaPaga = true;
        }
        return Map.of("totalPago", total);
    }

    static Membro encontrar(Long id) {
        Membro m = Membro.findById(id);
        if (m == null) {
            throw new Erro(404, "membro nao encontrado");
        }
        return m;
    }

    private void validar(Object dto) {
        if (dto == null || !validator.validate(dto).isEmpty()) {
            throw new Erro(400, "dados invalidos");
        }
    }
}
