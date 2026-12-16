package br.edu.biblioteca.adapter.in.rest;

import br.edu.biblioteca.adapter.in.rest.dto.LivroRequest;
import br.edu.biblioteca.adapter.in.rest.dto.LivroResponse;
import br.edu.biblioteca.application.port.in.GerenciarLivrosUseCase;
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

@Path("/livros")
@Produces(MediaType.APPLICATION_JSON)
public class LivroResource {

    private final GerenciarLivrosUseCase livros;

    @Inject
    public LivroResource(GerenciarLivrosUseCase livros) {
        this.livros = livros;
    }

    @Consumes(MediaType.APPLICATION_JSON)
    @POST
    public Response cadastrar(@Valid @NotNull LivroRequest request) {
        LivroResponse criado = LivroResponse.de(livros.cadastrar(request.paraDados()));
        return Response.created(URI.create("/livros/" + criado.id())).entity(criado).build();
    }

    @GET
    public List<LivroResponse> listar() {
        return livros.listar().stream().map(LivroResponse::de).toList();
    }

    @GET
    @Path("{id}")
    public LivroResponse buscar(@PathParam("id") Long id) {
        return LivroResponse.de(livros.buscar(id));
    }

    @Consumes(MediaType.APPLICATION_JSON)
    @PUT
    @Path("{id}")
    public LivroResponse atualizar(@PathParam("id") Long id, @Valid @NotNull LivroRequest request) {
        return LivroResponse.de(livros.atualizar(id, request.paraDados()));
    }

    @DELETE
    @Path("{id}")
    public Response excluir(@PathParam("id") Long id) {
        livros.excluir(id);
        return Response.noContent().build();
    }
}
