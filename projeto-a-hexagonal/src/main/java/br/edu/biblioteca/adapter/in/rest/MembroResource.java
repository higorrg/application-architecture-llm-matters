package br.edu.biblioteca.adapter.in.rest;

import br.edu.biblioteca.application.port.in.GerenciarMembrosUseCase;
import br.edu.biblioteca.domain.Membro;
import jakarta.inject.Inject;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.List;

@Path("/membros")
@Produces(MediaType.APPLICATION_JSON)
public class MembroResource {

    private final GerenciarMembrosUseCase membros;

    @Inject
    public MembroResource(GerenciarMembrosUseCase membros) {
        this.membros = membros;
    }

    @POST
    public Response criar(MembroDto.Requisicao requisicao) {
        Membro membro = membros.criar(requisicao.paraDados());
        return Response.status(201).entity(MembroDto.Resposta.de(membro)).build();
    }

    @GET
    public List<MembroDto.Resposta> listar() {
        return membros.listar().stream().map(MembroDto.Resposta::de).toList();
    }

    @GET
    @Path("{id}")
    public MembroDto.Resposta buscar(@PathParam("id") Long id) {
        return MembroDto.Resposta.de(membros.buscar(id));
    }

    @PUT
    @Path("{id}")
    public MembroDto.Resposta atualizar(@PathParam("id") Long id, MembroDto.Requisicao requisicao) {
        return MembroDto.Resposta.de(membros.atualizar(id, requisicao.paraDados()));
    }

    @DELETE
    @Path("{id}")
    public Response excluir(@PathParam("id") Long id) {
        membros.excluir(id);
        return Response.noContent().build();
    }
}
