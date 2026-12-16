package br.edu.biblioteca.adaptador.entrada.rest.dto;

import br.edu.biblioteca.domain.emprestimo.Emprestimo;

import java.math.BigDecimal;
import java.time.LocalDate;

public record EmprestimoResposta(
        Long id,
        Long livroId,
        Long membroId,
        LocalDate dataEmprestimo,
        LocalDate dataPrevistaDevolucao,
        LocalDate dataDevolucao,
        BigDecimal multa) {

    public static EmprestimoResposta de(Emprestimo emprestimo) {
        return new EmprestimoResposta(
                emprestimo.getId(),
                emprestimo.getLivroId(),
                emprestimo.getMembroId(),
                emprestimo.getDataEmprestimo(),
                emprestimo.getDataPrevistaDevolucao(),
                emprestimo.getDataDevolucao(),
                emprestimo.getMulta());
    }
}
