package br.edu.biblioteca;

import jakarta.transaction.Transactional;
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

    @GET
    public List<Livro> listar() {
        return Livro.listAll();
    }

    @GET
    @Path("{id}")
    public Livro buscar(@PathParam("id") Long id) {
        Livro livro = Livro.findById(id);
        if (livro == null) throw new RegraException(404, "livro não encontrado");
        return livro;
    }

    @POST
    @Transactional
    public Response criar(Livro dados) {
        validar(dados);
        if (Livro.count("isbn = ?1", dados.isbn) > 0) throw new RegraException(409, "ISBN já cadastrado");
        Livro livro = new Livro();
        livro.titulo = dados.titulo;
        livro.autor = dados.autor;
        livro.isbn = dados.isbn;
        livro.totalExemplares = dados.totalExemplares;
        livro.exemplaresDisponiveis = dados.totalExemplares;
        livro.persist();
        return Response.status(201).entity(livro).build();
    }

    @PUT
    @Path("{id}")
    @Transactional
    public Livro atualizar(@PathParam("id") Long id, Livro dados) {
        validar(dados);
        Livro livro = Livro.findById(id);
        if (livro == null) throw new RegraException(404, "livro não encontrado");
        if (Livro.count("isbn = ?1 and id <> ?2", dados.isbn, id) > 0) {
            throw new RegraException(409, "ISBN já cadastrado");
        }
        long emprestados = Emprestimo.count("livroId = ?1 and dataDevolucao is null", id);
        if (dados.totalExemplares < emprestados) {
            throw new RegraException(409, "totalExemplares não pode ser menor que os empréstimos ativos (" + emprestados + ")");
        }
        livro.titulo = dados.titulo;
        livro.autor = dados.autor;
        livro.isbn = dados.isbn;
        livro.totalExemplares = dados.totalExemplares;
        livro.exemplaresDisponiveis = (int) (dados.totalExemplares - emprestados);
        return livro;
    }

    @DELETE
    @Path("{id}")
    @Transactional
    public Response excluir(@PathParam("id") Long id) {
        Livro livro = Livro.findById(id);
        if (livro == null) throw new RegraException(404, "livro não encontrado");
        if (Emprestimo.count("livroId = ?1 and dataDevolucao is null", id) > 0) {
            throw new RegraException(409, "livro possui empréstimo ativo");
        }
        livro.delete();
        return Response.noContent().build();
    }

    private static void validar(Livro l) {
        if (l == null) throw new RegraException(400, "corpo da requisição obrigatório");
        if (vazio(l.titulo) || vazio(l.autor) || vazio(l.isbn)) {
            throw new RegraException(400, "titulo, autor e isbn são obrigatórios");
        }
        if (l.totalExemplares == null || l.totalExemplares < 1) {
            throw new RegraException(400, "totalExemplares deve ser no mínimo 1");
        }
    }

    private static boolean vazio(String s) {
        return s == null || s.isBlank();
    }
}
