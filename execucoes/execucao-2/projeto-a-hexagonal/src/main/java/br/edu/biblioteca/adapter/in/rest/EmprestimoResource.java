package br.edu.biblioteca.adapter.in.rest;

import br.edu.biblioteca.adapter.in.rest.dto.EmprestimoRequest;
import br.edu.biblioteca.adapter.in.rest.dto.EmprestimoResponse;
import br.edu.biblioteca.application.port.in.GerenciarEmprestimosUseCase;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.net.URI;
import java.util.List;

@Path("/emprestimos")
@Produces(MediaType.APPLICATION_JSON)
public class EmprestimoResource {

    private final GerenciarEmprestimosUseCase emprestimos;

    @Inject
    public EmprestimoResource(GerenciarEmprestimosUseCase emprestimos) {
        this.emprestimos = emprestimos;
    }

    @Consumes(MediaType.APPLICATION_JSON)
    @POST
    public Response emprestar(@Valid @NotNull EmprestimoRequest request) {
        EmprestimoResponse criado = EmprestimoResponse.de(
                emprestimos.emprestar(request.livroId(), request.membroId()));
        return Response.created(URI.create("/emprestimos/" + criado.id())).entity(criado).build();
    }

    @GET
    public List<EmprestimoResponse> listar() {
        return emprestimos.listar().stream().map(EmprestimoResponse::de).toList();
    }

    @POST
    @Path("{id}/devolucao")
    public EmprestimoResponse devolver(@PathParam("id") Long id) {
        return EmprestimoResponse.de(emprestimos.devolver(id));
    }
}
