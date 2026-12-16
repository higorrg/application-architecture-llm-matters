package br.edu.biblioteca;

import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Path("/emprestimos")
@Produces(MediaType.APPLICATION_JSON)
public class EmprestimoResource {

    public record EmprestimoDto(@NotNull Long livroId, @NotNull Long membroId) {
    }

    @POST
    @Transactional
    @Consumes(MediaType.APPLICATION_JSON)
    public Response criar(@Valid EmprestimoDto d) {
        Livro livro = Livro.findById(d.livroId());
        if (livro == null) {
            throw new ErroNegocio(404, "Livro nao encontrado");
        }
        Membro membro = Membro.findById(d.membroId());
        if (membro == null) {
            throw new ErroNegocio(404, "Membro nao encontrado");
        }
        if (livro.exemplaresDisponiveis < 1) {
            throw new ErroNegocio(409, "Nenhum exemplar disponivel");
        }
        if (Emprestimo.count("membroId = ?1 and dataDevolucao is null", membro.id) >= 3) {
            throw new ErroNegocio(409, "Membro ja possui 3 emprestimos ativos");
        }
        LocalDate hoje = LocalDate.now();
        if (Emprestimo.count("membroId = ?1 and dataDevolucao is null and dataPrevistaDevolucao < ?2", membro.id, hoje) > 0) {
            throw new ErroNegocio(409, "Membro possui emprestimo atrasado");
        }
        Emprestimo e = new Emprestimo();
        e.livroId = livro.id;
        e.membroId = membro.id;
        e.dataEmprestimo = hoje;
        e.dataPrevistaDevolucao = hoje.plusDays(14);
        if (Emprestimo.count("membroId = ?1 and multa > 0 and multaPaga = false", membro.id) > 0) {
            throw new ErroNegocio(409, "membro possui multa pendente");
        }
        e.persist();
        livro.exemplaresDisponiveis--;
        return Response.status(201).entity(e).build();
    }

    @GET
    public List<Emprestimo> listar() {
        return Emprestimo.listAll();
    }

    @POST
    @Path("{id}/devolucao")
    @Transactional
    public Emprestimo devolver(@PathParam("id") Long id) {
        Emprestimo e = Emprestimo.findById(id);
        if (e == null) {
            throw new ErroNegocio(404, "Emprestimo nao encontrado");
        }
        if (e.dataDevolucao != null) {
            throw new ErroNegocio(409, "Emprestimo ja devolvido");
        }
        LocalDate hoje = LocalDate.now();
        e.dataDevolucao = hoje;
        long diasAtraso = ChronoUnit.DAYS.between(e.dataPrevistaDevolucao, hoje);
        BigDecimal multa = new BigDecimal("2.00").multiply(BigDecimal.valueOf(Math.max(diasAtraso, 0)));
        e.multa = multa.min(new BigDecimal("20.00")).setScale(2);
        Livro livro = Livro.findById(e.livroId);
        livro.exemplaresDisponiveis++;
        return e;
    }
}
