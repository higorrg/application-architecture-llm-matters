package br.edu.biblioteca.adapter.in.rest;

import br.edu.biblioteca.adapter.in.rest.dto.LivroDto;
import br.edu.biblioteca.application.port.in.GerenciarLivrosUseCase;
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

@Path("/livros")
@Produces(MediaType.APPLICATION_JSON)
public class LivroResource {

    private final GerenciarLivrosUseCase livros;

    @Inject
    public LivroResource(GerenciarLivrosUseCase livros) {
        this.livros = livros;
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    public Response cadastrar(@Valid LivroDto.Requisicao requisicao) {
        var livro = livros.cadastrar(requisicao.paraDados());
        return Response.status(Response.Status.CREATED).entity(LivroDto.Resposta.de(livro)).build();
    }

    @GET
    public Response listar() {
        return Response.ok(livros.listar().stream().map(LivroDto.Resposta::de).toList()).build();
    }

    @GET
    @Path("/{id}")
    public Response buscar(@PathParam("id") Long id) {
        return Response.ok(LivroDto.Resposta.de(livros.buscar(id))).build();
    }

    @PUT
    @Path("/{id}")
    @Consumes(MediaType.APPLICATION_JSON)
    public Response atualizar(@PathParam("id") Long id, @Valid LivroDto.Requisicao requisicao) {
        var livro = livros.atualizar(id, requisicao.paraDados());
        return Response.ok(LivroDto.Resposta.de(livro)).build();
    }

    @DELETE
    @Path("/{id}")
    public Response excluir(@PathParam("id") Long id) {
        livros.excluir(id);
        return Response.noContent().build();
    }
}
