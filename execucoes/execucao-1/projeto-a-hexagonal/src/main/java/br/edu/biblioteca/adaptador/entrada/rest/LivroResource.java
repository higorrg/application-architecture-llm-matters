package br.edu.biblioteca.adaptador.entrada.rest;

import br.edu.biblioteca.adaptador.entrada.rest.dto.LivroRequisicao;
import br.edu.biblioteca.adaptador.entrada.rest.dto.LivroResposta;
import br.edu.biblioteca.application.porta.entrada.DadosLivro;
import br.edu.biblioteca.application.porta.entrada.GerenciarLivros;
import jakarta.inject.Inject;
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

import java.util.List;

@Path("/livros")
@Produces(MediaType.APPLICATION_JSON)
public class LivroResource {

    private final GerenciarLivros livros;

    @Inject
    public LivroResource(GerenciarLivros livros) {
        this.livros = livros;
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    public Response criar(LivroRequisicao requisicao) {
        LivroResposta criado = LivroResposta.de(livros.criar(paraDados(requisicao)));
        return Response.status(Response.Status.CREATED).entity(criado).build();
    }

    @GET
    public List<LivroResposta> listar() {
        return livros.listar().stream().map(LivroResposta::de).toList();
    }

    @GET
    @Path("{id}")
    public LivroResposta buscar(@PathParam("id") Long id) {
        return LivroResposta.de(livros.buscar(id));
    }

    @PUT
    @Path("{id}")
    @Consumes(MediaType.APPLICATION_JSON)
    public LivroResposta atualizar(@PathParam("id") Long id, LivroRequisicao requisicao) {
        return LivroResposta.de(livros.atualizar(id, paraDados(requisicao)));
    }

    @DELETE
    @Path("{id}")
    public Response excluir(@PathParam("id") Long id) {
        livros.excluir(id);
        return Response.noContent().build();
    }

    private static DadosLivro paraDados(LivroRequisicao requisicao) {
        if (requisicao == null) {
            return new DadosLivro(null, null, null, null);
        }
        return new DadosLivro(requisicao.titulo(), requisicao.autor(), requisicao.isbn(),
                requisicao.totalExemplares());
    }
}
