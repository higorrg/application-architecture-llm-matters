package br.edu.biblioteca.adapter.in.rest;

import br.edu.biblioteca.adapter.in.rest.dto.MembroRequest;
import br.edu.biblioteca.adapter.in.rest.dto.MembroResponse;
import br.edu.biblioteca.adapter.in.rest.dto.PagamentoMultasResponse;
import br.edu.biblioteca.application.port.in.GerenciarMembrosUseCase;
import br.edu.biblioteca.application.port.in.PagarMultasUseCase;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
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

import java.net.URI;
import java.util.List;

@Path("/membros")
@Produces(MediaType.APPLICATION_JSON)
public class MembroResource {

    private final GerenciarMembrosUseCase membros;
    private final PagarMultasUseCase multas;

    @Inject
    public MembroResource(GerenciarMembrosUseCase membros, PagarMultasUseCase multas) {
        this.membros = membros;
        this.multas = multas;
    }

    @Consumes(MediaType.APPLICATION_JSON)
    @POST
    public Response cadastrar(@Valid @NotNull MembroRequest request) {
        MembroResponse criado = MembroResponse.de(membros.cadastrar(request.paraDados()));
        return Response.created(URI.create("/membros/" + criado.id())).entity(criado).build();
    }

    @GET
    public List<MembroResponse> listar() {
        return membros.listar().stream().map(MembroResponse::de).toList();
    }

    @GET
    @Path("{id}")
    public MembroResponse buscar(@PathParam("id") Long id) {
        return MembroResponse.de(membros.buscar(id));
    }

    @Consumes(MediaType.APPLICATION_JSON)
    @PUT
    @Path("{id}")
    public MembroResponse atualizar(@PathParam("id") Long id, @Valid @NotNull MembroRequest request) {
        return MembroResponse.de(membros.atualizar(id, request.paraDados()));
    }

    @DELETE
    @Path("{id}")
    public Response excluir(@PathParam("id") Long id) {
        membros.excluir(id);
        return Response.noContent().build();
    }

    @POST
    @Path("{id}/pagamento-multas")
    public PagamentoMultasResponse pagarMultas(@PathParam("id") Long id) {
        return new PagamentoMultasResponse(multas.pagarMultas(id));
    }
}
