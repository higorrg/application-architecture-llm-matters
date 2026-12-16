package br.edu.biblioteca;

import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.validation.Validator;
import jakarta.validation.constraints.NotNull;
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

    @Inject
    Validator validator;

    public record EmprestimoDto(@NotNull Long livroId, @NotNull Long membroId) {}

    @GET
    public List<Emprestimo> listar() {
        return Emprestimo.listAll();
    }

    @POST
    @Transactional
    public Response criar(EmprestimoDto dto) {
        if (dto == null || !validator.validate(dto).isEmpty()) {
            throw new Erro(400, "dados invalidos");
        }
        Livro livro = LivroResource.encontrar(dto.livroId());
        Membro membro = MembroResource.encontrar(dto.membroId());
        LocalDate hoje = LocalDate.now();

        // Regra 1: exemplar disponivel
        if (livro.exemplaresDisponiveis < 1) {
            throw new Erro(409, "nao ha exemplares disponiveis");
        }
        // Regra 2: maximo de 3 emprestimos ativos
        if (Emprestimo.count("membroId = ?1 and dataDevolucao is null", membro.id) >= 3) {
            throw new Erro(409, "membro atingiu o limite de 3 emprestimos ativos");
        }
        // Regra 3: membro com emprestimo ativo atrasado
        if (Emprestimo.count("membroId = ?1 and dataDevolucao is null and dataPrevistaDevolucao < ?2",
                membro.id, hoje) > 0) {
            throw new Erro(409, "membro possui emprestimo em atraso");
        }
        // Regra 6: membro com multa pendente nao pode emprestar
        if (Emprestimo.count("membroId = ?1 and multa > 0 and multaPaga = false", membro.id) > 0) {
            throw new Erro(409, "membro possui multa pendente");
        }

        livro.exemplaresDisponiveis -= 1;
        Emprestimo e = new Emprestimo();
        e.livroId = livro.id;
        e.membroId = membro.id;
        e.dataEmprestimo = hoje;
        e.dataPrevistaDevolucao = hoje.plusDays(14);
        e.multa = null;
        e.multaPaga = false;
        e.persist();
        return Response.status(201).entity(e).build();
    }

    @POST
    @Path("{id}/devolucao")
    @Transactional
    public Emprestimo devolver(@PathParam("id") Long id) {
        Emprestimo e = Emprestimo.findById(id);
        if (e == null) {
            throw new Erro(404, "emprestimo nao encontrado");
        }
        if (e.dataDevolucao != null) {
            throw new Erro(409, "emprestimo ja devolvido");
        }
        LocalDate hoje = LocalDate.now();
        long atraso = Math.max(0, ChronoUnit.DAYS.between(e.dataPrevistaDevolucao, hoje));
        // Regra 5: R$ 2,00 por dia de atraso, com teto de R$ 20,00
        e.multa = BigDecimal.valueOf(Math.min(atraso * 2, 20)).setScale(2);
        e.dataDevolucao = hoje;
        // Regra 4: exemplar volta ao acervo
        Livro livro = Livro.findById(e.livroId);
        livro.exemplaresDisponiveis += 1;
        return e;
    }
}
