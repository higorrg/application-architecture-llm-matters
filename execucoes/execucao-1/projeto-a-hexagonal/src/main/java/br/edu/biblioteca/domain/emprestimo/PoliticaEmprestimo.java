package br.edu.biblioteca.domain.emprestimo;

import br.edu.biblioteca.domain.excecao.ConflitoException;

import java.time.LocalDate;
import java.util.Collection;

/**
 * Regras de elegibilidade do membro para novo empréstimo (regras 2 e 3).
 * Multa pendente não bloqueia empréstimo nesta fase (regra 6).
 */
public final class PoliticaEmprestimo {

    public static final int LIMITE_EMPRESTIMOS_ATIVOS = 3;

    private PoliticaEmprestimo() {
    }

    public static void verificarElegibilidade(Collection<Emprestimo> emprestimosDoMembro, LocalDate hoje) {
        long ativos = emprestimosDoMembro.stream().filter(Emprestimo::estaAtivo).count();
        boolean possuiAtraso = emprestimosDoMembro.stream().anyMatch(e -> e.estaAtrasadoEm(hoje));

        if (possuiAtraso) {
            throw new ConflitoException("Membro possui empréstimo atrasado e não pode realizar novos empréstimos");
        }
        if (ativos >= LIMITE_EMPRESTIMOS_ATIVOS) {
            throw new ConflitoException(
                    "Membro atingiu o limite de " + LIMITE_EMPRESTIMOS_ATIVOS + " empréstimos ativos");
        }
    }
}
