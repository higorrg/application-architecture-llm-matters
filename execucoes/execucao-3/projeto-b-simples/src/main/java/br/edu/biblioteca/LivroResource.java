package br.edu.biblioteca;

import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.validation.Validator;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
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

    @Inject
    Validator validator;

    public record LivroDto(@NotBlank String titulo, @NotBlank String autor,
                           @NotBlank String isbn, @NotNull @Min(1) Integer totalExemplares) {}

    @GET
    public List<Livro> listar() {
        return Livro.listAll();
    }

    @GET
    @Path("{id}")
    public Livro buscar(@PathParam("id") Long id) {
        return encontrar(id);
    }

    @POST
    @Transactional
    public Response criar(LivroDto dto) {
        validar(dto);
        if (Livro.count("isbn", dto.isbn()) > 0) {
            throw new Erro(409, "ISBN duplicado");
        }
        Livro l = new Livro();
        l.titulo = dto.titulo();
        l.autor = dto.autor();
        l.isbn = dto.isbn();
        l.totalExemplares = dto.totalExemplares();
        l.exemplaresDisponiveis = dto.totalExemplares();
        l.persist();
        return Response.status(201).entity(l).build();
    }

    @PUT
    @Path("{id}")
    @Transactional
    public Livro atualizar(@PathParam("id") Long id, LivroDto dto) {
        validar(dto);
        Livro l = encontrar(id);
        if (Livro.count("isbn = ?1 and id <> ?2", dto.isbn(), id) > 0) {
            throw new Erro(409, "ISBN duplicado");
        }
        long emprestados = Emprestimo.count("livroId = ?1 and dataDevolucao is null", id);
        if (dto.totalExemplares() < emprestados) {
            throw new Erro(409, "totalExemplares nao pode ser menor que o numero de emprestimos ativos");
        }
        l.titulo = dto.titulo();
        l.autor = dto.autor();
        l.isbn = dto.isbn();
        l.totalExemplares = dto.totalExemplares();
        l.exemplaresDisponiveis = (int) (dto.totalExemplares() - emprestados);
        return l;
    }

    @DELETE
    @Path("{id}")
    @Transactional
    public Response excluir(@PathParam("id") Long id) {
        Livro l = encontrar(id);
        if (Emprestimo.count("livroId = ?1 and dataDevolucao is null", id) > 0) {
            throw new Erro(409, "livro possui emprestimo ativo");
        }
        l.delete();
        return Response.noContent().build();
    }

    static Livro encontrar(Long id) {
        Livro l = Livro.findById(id);
        if (l == null) {
            throw new Erro(404, "livro nao encontrado");
        }
        return l;
    }

    private void validar(Object dto) {
        if (dto == null || !validator.validate(dto).isEmpty()) {
            throw new Erro(400, "dados invalidos");
        }
    }
}
