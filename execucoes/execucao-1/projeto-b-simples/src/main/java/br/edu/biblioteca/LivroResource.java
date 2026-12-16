package br.edu.biblioteca;

import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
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
import java.util.List;

@Path("/livros")
@Produces(MediaType.APPLICATION_JSON)
public class LivroResource {

    public record LivroDto(
            @NotBlank String titulo,
            @NotBlank String autor,
            @NotBlank String isbn,
            @NotNull @Min(1) Integer totalExemplares) {
    }

    @POST
    @Transactional
    @Consumes(MediaType.APPLICATION_JSON)
    public Response criar(@Valid LivroDto d) {
        if (Livro.count("isbn", d.isbn()) > 0) {
            throw new ErroNegocio(409, "ISBN duplicado");
        }
        Livro l = new Livro();
        l.titulo = d.titulo();
        l.autor = d.autor();
        l.isbn = d.isbn();
        l.totalExemplares = d.totalExemplares();
        l.exemplaresDisponiveis = d.totalExemplares();
        l.persist();
        return Response.status(201).entity(l).build();
    }

    @GET
    public List<Livro> listar() {
        return Livro.listAll();
    }

    @GET
    @Path("{id}")
    public Livro buscar(@PathParam("id") Long id) {
        return achar(id);
    }

    @PUT
    @Path("{id}")
    @Transactional
    @Consumes(MediaType.APPLICATION_JSON)
    public Livro atualizar(@PathParam("id") Long id, @Valid LivroDto d) {
        Livro l = achar(id);
        if (Livro.count("isbn = ?1 and id <> ?2", d.isbn(), id) > 0) {
            throw new ErroNegocio(409, "ISBN duplicado");
        }
        long ativos = Emprestimo.count("livroId = ?1 and dataDevolucao is null", id);
        if (d.totalExemplares() < ativos) {
            throw new ErroNegocio(409, "totalExemplares nao pode ser menor que os emprestimos ativos (" + ativos + ")");
        }
        l.titulo = d.titulo();
        l.autor = d.autor();
        l.isbn = d.isbn();
        l.totalExemplares = d.totalExemplares();
        l.exemplaresDisponiveis = d.totalExemplares() - (int) ativos;
        return l;
    }

    @DELETE
    @Path("{id}")
    @Transactional
    public Response excluir(@PathParam("id") Long id) {
        Livro l = achar(id);
        if (Emprestimo.count("livroId = ?1 and dataDevolucao is null", id) > 0) {
            throw new ErroNegocio(409, "Livro possui emprestimo ativo");
        }
        l.delete();
        return Response.noContent().build();
    }

    private Livro achar(Long id) {
        Livro l = Livro.findById(id);
        if (l == null) {
            throw new ErroNegocio(404, "Livro nao encontrado");
        }
        return l;
    }
}
