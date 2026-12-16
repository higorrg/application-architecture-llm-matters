package br.edu.biblioteca.adapter.in.rest.dto;

import br.edu.biblioteca.domain.model.Emprestimo;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;

public final class EmprestimoDto {

    private EmprestimoDto() {
    }

    public record Requisicao(@NotNull Long livroId, @NotNull Long membroId) {
    }

    public record Resposta(Long id, Long livroId, Long membroId, LocalDate dataEmprestimo,
                           LocalDate dataPrevistaDevolucao, LocalDate dataDevolucao,
                           BigDecimal multa, boolean multaPaga) {

        public static Resposta de(Emprestimo emprestimo) {
            return new Resposta(emprestimo.getId(), emprestimo.getLivroId(), emprestimo.getMembroId(),
                    emprestimo.getDataEmprestimo(), emprestimo.getDataPrevistaDevolucao(),
                    emprestimo.getDataDevolucao(), emprestimo.getMulta(), emprestimo.isMultaPaga());
        }
    }
}
