package br.edu.biblioteca.adapter.in.rest.dto;

import br.edu.biblioteca.domain.model.Emprestimo;

import java.math.BigDecimal;
import java.time.LocalDate;

public record EmprestimoResponse(
        Long id,
        Long livroId,
        Long membroId,
        LocalDate dataEmprestimo,
        LocalDate dataPrevistaDevolucao,
        LocalDate dataDevolucao,
        BigDecimal multa) {

    public static EmprestimoResponse de(Emprestimo emprestimo) {
        return new EmprestimoResponse(emprestimo.getId(), emprestimo.getLivroId(), emprestimo.getMembroId(),
                emprestimo.getDataEmprestimo(), emprestimo.getDataPrevistaDevolucao(),
                emprestimo.getDataDevolucao(), emprestimo.getMulta());
    }
}
