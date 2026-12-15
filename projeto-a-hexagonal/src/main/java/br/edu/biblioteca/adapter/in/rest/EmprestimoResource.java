package br.edu.biblioteca.adapter.in.rest;

import br.edu.biblioteca.application.port.in.GerenciarEmprestimosUseCase;
import br.edu.biblioteca.domain.Emprestimo;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.List;

@Path("/emprestimos")
@Produces(MediaType.APPLICATION_JSON)
public class EmprestimoResource {

    private final GerenciarEmprestimosUseCase emprestimos;

    @Inject
    public EmprestimoResource(GerenciarEmprestimosUseCase emprestimos) {
        this.emprestimos = emprestimos;
    }

    @POST
    public Response emprestar(EmprestimoDto.Requisicao requisicao) {
        Emprestimo emprestimo = emprestimos.emprestar(requisicao.livroId(), requisicao.membroId());
        return Response.status(201).entity(EmprestimoDto.Resposta.de(emprestimo)).build();
    }

    @GET
    public List<EmprestimoDto.Resposta> listar() {
        return emprestimos.listar().stream().map(EmprestimoDto.Resposta::de).toList();
    }

    @POST
    @Path("{id}/devolucao")
    public EmprestimoDto.Resposta devolver(@PathParam("id") Long id) {
        return EmprestimoDto.Resposta.de(emprestimos.devolver(id));
    }
}
