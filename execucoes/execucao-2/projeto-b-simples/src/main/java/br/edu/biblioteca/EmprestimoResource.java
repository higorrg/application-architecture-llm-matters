package br.edu.biblioteca;

import jakarta.transaction.Transactional;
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

    @GET
    public List<Emprestimo> listar() {
        return Emprestimo.listAll();
    }

    @POST
    @Transactional
    public Response criar(Emprestimo dados) {
        if (dados == null || dados.livroId == null || dados.membroId == null) {
            throw new RegraException(400, "livroId e membroId são obrigatórios");
        }
        Livro livro = Livro.findById(dados.livroId);
        if (livro == null) throw new RegraException(404, "livro não encontrado");
        Membro membro = Membro.findById(dados.membroId);
        if (membro == null) throw new RegraException(404, "membro não encontrado");

        // regra 1: exemplar disponível
        if (livro.exemplaresDisponiveis < 1) {
            throw new RegraException(409, "livro sem exemplares disponíveis");
        }
        // regra 2: no máximo 3 empréstimos ativos
        if (Emprestimo.count("membroId = ?1 and dataDevolucao is null", dados.membroId) >= 3) {
            throw new RegraException(409, "membro já possui 3 empréstimos ativos");
        }
        // regra 3: sem empréstimo ativo atrasado
        LocalDate hoje = LocalDate.now();
        if (Emprestimo.count("membroId = ?1 and dataDevolucao is null and dataPrevistaDevolucao < ?2",
                dados.membroId, hoje) > 0) {
            throw new RegraException(409, "membro possui empréstimo atrasado");
        }
        // regra 6: multa pendente impede novo empréstimo
        if (Emprestimo.count("membroId = ?1 and multa > 0 and multaPaga = false", dados.membroId) > 0) {
            throw new RegraException(409, "membro possui multa pendente");
        }

        Emprestimo e = new Emprestimo();
        e.livroId = dados.livroId;
        e.membroId = dados.membroId;
        e.dataEmprestimo = hoje;
        e.dataPrevistaDevolucao = hoje.plusDays(14);
        e.persist();
        livro.exemplaresDisponiveis--;
        return Response.status(201).entity(e).build();
    }

    @POST
    @Path("{id}/devolucao")
    @Transactional
    public Emprestimo devolver(@PathParam("id") Long id) {
        Emprestimo e = Emprestimo.findById(id);
        if (e == null) throw new RegraException(404, "empréstimo não encontrado");
        if (e.dataDevolucao != null) throw new RegraException(409, "empréstimo já devolvido");

        LocalDate hoje = LocalDate.now();
        e.dataDevolucao = hoje;
        // regra 5: R$ 2,00 por dia de atraso, teto de R$ 20,00 por empréstimo
        long diasAtraso = Math.max(0, ChronoUnit.DAYS.between(e.dataPrevistaDevolucao, hoje));
        BigDecimal multa = new BigDecimal("2.00").multiply(BigDecimal.valueOf(diasAtraso));
        e.multa = multa.min(new BigDecimal("20.00"));
        // regra 4: devolve exemplar
        Livro livro = Livro.findById(e.livroId);
        livro.exemplaresDisponiveis++;
        return e;
    }
}
