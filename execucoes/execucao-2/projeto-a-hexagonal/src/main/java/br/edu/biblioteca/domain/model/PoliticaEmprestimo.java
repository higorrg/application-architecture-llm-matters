package br.edu.biblioteca.domain.model;

import br.edu.biblioteca.domain.exception.ErroDeNegocio;

import java.time.LocalDate;
import java.util.List;

/** Regras de negócio de novo empréstimo que dependem do estado do membro (regras 2 e 3). */
public final class PoliticaEmprestimo {

    public static final int MAXIMO_EMPRESTIMOS_ATIVOS = 3;

    private PoliticaEmprestimo() {
    }

    public static void validarNovoEmprestimo(List<Emprestimo> emprestimosAtivosDoMembro, LocalDate hoje) {
        if (emprestimosAtivosDoMembro.size() >= MAXIMO_EMPRESTIMOS_ATIVOS) {
            throw ErroDeNegocio.conflito("O membro já possui " + MAXIMO_EMPRESTIMOS_ATIVOS
                    + " empréstimos ativos.");
        }
        boolean possuiAtraso = emprestimosAtivosDoMembro.stream()
                .anyMatch(emprestimo -> emprestimo.estaAtrasadoEm(hoje));
        if (possuiAtraso) {
            throw ErroDeNegocio.conflito("O membro possui empréstimo em atraso e não pode emprestar.");
        }
    }
}
