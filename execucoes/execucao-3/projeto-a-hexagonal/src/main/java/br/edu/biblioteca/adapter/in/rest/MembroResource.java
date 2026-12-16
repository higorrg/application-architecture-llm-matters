package br.edu.biblioteca.adapter.in.rest;

import br.edu.biblioteca.adapter.in.rest.dto.MembroDto;
import br.edu.biblioteca.application.port.in.GerenciarMembrosUseCase;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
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

@Path("/membros")
@Produces(MediaType.APPLICATION_JSON)
public class MembroResource {

    private final GerenciarMembrosUseCase membros;

    @Inject
    public MembroResource(GerenciarMembrosUseCase membros) {
        this.membros = membros;
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    public Response cadastrar(@Valid MembroDto.Requisicao requisicao) {
        var membro = membros.cadastrar(requisicao.paraDados());
        return Response.status(Response.Status.CREATED).entity(MembroDto.Resposta.de(membro)).build();
    }

    @GET
    public Response listar() {
        return Response.ok(membros.listar().stream().map(MembroDto.Resposta::de).toList()).build();
    }

    @GET
    @Path("/{id}")
    public Response buscar(@PathParam("id") Long id) {
        return Response.ok(MembroDto.Resposta.de(membros.buscar(id))).build();
    }

    @PUT
    @Path("/{id}")
    @Consumes(MediaType.APPLICATION_JSON)
    public Response atualizar(@PathParam("id") Long id, @Valid MembroDto.Requisicao requisicao) {
        var membro = membros.atualizar(id, requisicao.paraDados());
        return Response.ok(MembroDto.Resposta.de(membro)).build();
    }

    @DELETE
    @Path("/{id}")
    public Response excluir(@PathParam("id") Long id) {
        membros.excluir(id);
        return Response.noContent().build();
    }
}
