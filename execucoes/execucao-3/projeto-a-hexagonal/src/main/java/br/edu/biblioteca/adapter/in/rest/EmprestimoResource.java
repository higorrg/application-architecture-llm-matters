package br.edu.biblioteca.adapter.in.rest;

import br.edu.biblioteca.adapter.in.rest.dto.EmprestimoDto;
import br.edu.biblioteca.application.port.in.GerenciarEmprestimosUseCase;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/emprestimos")
@Produces(MediaType.APPLICATION_JSON)
public class EmprestimoResource {

    private final GerenciarEmprestimosUseCase emprestimos;

    @Inject
    public EmprestimoResource(GerenciarEmprestimosUseCase emprestimos) {
        this.emprestimos = emprestimos;
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    public Response emprestar(@Valid EmprestimoDto.Requisicao requisicao) {
        var emprestimo = emprestimos.emprestar(requisicao.livroId(), requisicao.membroId());
        return Response.status(Response.Status.CREATED).entity(EmprestimoDto.Resposta.de(emprestimo)).build();
    }

    @GET
    public Response listar() {
        return Response.ok(emprestimos.listar().stream().map(EmprestimoDto.Resposta::de).toList()).build();
    }

    @POST
    @Path("/{id}/devolucao")
    public Response devolver(@PathParam("id") Long id) {
        return Response.ok(EmprestimoDto.Resposta.de(emprestimos.devolver(id))).build();
    }
}
