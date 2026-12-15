package br.edu.biblioteca.adapter.in.rest;

import br.edu.biblioteca.application.port.in.GerenciarLivrosUseCase;
import br.edu.biblioteca.domain.Livro;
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

@Path("/livros")
@Produces(MediaType.APPLICATION_JSON)
public class LivroResource {

    private final GerenciarLivrosUseCase livros;

    @Inject
    public LivroResource(GerenciarLivrosUseCase livros) {
        this.livros = livros;
    }

    @POST
    public Response criar(LivroDto.Requisicao requisicao) {
        Livro livro = livros.criar(LivroDto.dados(requisicao));
        return Response.status(201).entity(LivroDto.Resposta.de(livro)).build();
    }

    @GET
    public List<LivroDto.Resposta> listar() {
        return livros.listar().stream().map(LivroDto.Resposta::de).toList();
    }

    @GET
    @Path("{id}")
    public LivroDto.Resposta buscar(@PathParam("id") Long id) {
        return LivroDto.Resposta.de(livros.buscar(id));
    }

    @PUT
    @Path("{id}")
    public LivroDto.Resposta atualizar(@PathParam("id") Long id, LivroDto.Requisicao requisicao) {
        return LivroDto.Resposta.de(livros.atualizar(id, LivroDto.dados(requisicao)));
    }

    @DELETE
    @Path("{id}")
    public Response excluir(@PathParam("id") Long id) {
        livros.excluir(id);
        return Response.noContent().build();
    }
}
