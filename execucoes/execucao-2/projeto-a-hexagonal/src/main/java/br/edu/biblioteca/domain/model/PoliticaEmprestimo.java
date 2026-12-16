package br.edu.biblioteca.domain.model;

import br.edu.biblioteca.domain.exception.ErroDeNegocio;

import java.time.LocalDate;
import java.util.List;

/**
 * Regras de negócio de novo empréstimo que dependem do histórico do membro:
 * limite de ativos (regra 2), atraso (regra 3) e multa pendente (regra 6).
 * A verificação de exemplar disponível (regra 1) pertence ao próprio {@link Livro}.
 */
public final class PoliticaEmprestimo {

    public static final int MAXIMO_EMPRESTIMOS_ATIVOS = 3;

    private PoliticaEmprestimo() {
    }

    public static void validarNovoEmprestimo(List<Emprestimo> emprestimosDoMembro, LocalDate hoje) {
        List<Emprestimo> ativos = emprestimosDoMembro.stream().filter(Emprestimo::estaAtivo).toList();

        if (ativos.size() >= MAXIMO_EMPRESTIMOS_ATIVOS) {
            throw ErroDeNegocio.conflito("O membro já possui " + MAXIMO_EMPRESTIMOS_ATIVOS
                    + " empréstimos ativos.");
        }
        if (ativos.stream().anyMatch(emprestimo -> emprestimo.estaAtrasadoEm(hoje))) {
            throw ErroDeNegocio.conflito("O membro possui empréstimo em atraso e não pode emprestar.");
        }
        if (emprestimosDoMembro.stream().anyMatch(Emprestimo::possuiMultaPendente)) {
            throw ErroDeNegocio.conflito("membro possui multa pendente");
        }
    }
}
