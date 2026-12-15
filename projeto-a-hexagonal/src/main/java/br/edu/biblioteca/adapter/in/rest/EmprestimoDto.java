package br.edu.biblioteca.adapter.in.rest;

import br.edu.biblioteca.domain.Emprestimo;
import java.math.BigDecimal;
import java.time.LocalDate;

public final class EmprestimoDto {

    private EmprestimoDto() {
    }

    public record Requisicao(Long livroId, Long membroId) {
    }

    public record Resposta(Long id, Long livroId, Long membroId, LocalDate dataEmprestimo,
                           LocalDate dataPrevistaDevolucao, LocalDate dataDevolucao,
                           BigDecimal multa, boolean multaPaga) {
        static Resposta de(Emprestimo e) {
            return new Resposta(e.getId(), e.getLivroId(), e.getMembroId(), e.getDataEmprestimo(),
                    e.getDataPrevistaDevolucao(), e.getDataDevolucao(), e.getMulta(), e.isMultaPaga());
        }
    }

    public record PagamentoResposta(BigDecimal totalPago) {
    }
}
