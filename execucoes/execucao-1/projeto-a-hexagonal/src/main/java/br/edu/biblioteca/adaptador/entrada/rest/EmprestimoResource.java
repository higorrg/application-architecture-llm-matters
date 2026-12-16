package br.edu.biblioteca.adaptador.entrada.rest;

import br.edu.biblioteca.adaptador.entrada.rest.dto.EmprestimoRequisicao;
import br.edu.biblioteca.adaptador.entrada.rest.dto.EmprestimoResposta;
import br.edu.biblioteca.application.porta.entrada.GerenciarEmprestimos;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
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

    private final GerenciarEmprestimos emprestimos;

    @Inject
    public EmprestimoResource(GerenciarEmprestimos emprestimos) {
        this.emprestimos = emprestimos;
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    public Response emprestar(EmprestimoRequisicao requisicao) {
        Long livroId = requisicao == null ? null : requisicao.livroId();
        Long membroId = requisicao == null ? null : requisicao.membroId();
        EmprestimoResposta criado = EmprestimoResposta.de(emprestimos.emprestar(livroId, membroId));
        return Response.status(Response.Status.CREATED).entity(criado).build();
    }

    @GET
    public List<EmprestimoResposta> listar() {
        return emprestimos.listar().stream().map(EmprestimoResposta::de).toList();
    }

    @POST
    @Path("{id}/devolucao")
    public EmprestimoResposta devolver(@PathParam("id") Long id) {
        return EmprestimoResposta.de(emprestimos.devolver(id));
    }
}
