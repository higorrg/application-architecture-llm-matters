package br.edu.biblioteca.domain.emprestimo;

import br.edu.biblioteca.domain.excecao.ConflitoException;

import java.time.LocalDate;
import java.util.Collection;

/**
 * Regras de elegibilidade do membro para novo empréstimo, na ordem:
 * limite de empréstimos ativos (regra 2), empréstimo em atraso (regra 3)
 * e multa pendente (regra 6).
 * A disponibilidade do exemplar (regra 1) é verificada em Livro.emprestarExemplar().
 */
public final class PoliticaEmprestimo {

    public static final int LIMITE_EMPRESTIMOS_ATIVOS = 3;

    private PoliticaEmprestimo() {
    }

    public static void verificarElegibilidade(Collection<Emprestimo> emprestimosDoMembro, LocalDate hoje) {
        long ativos = emprestimosDoMembro.stream().filter(Emprestimo::estaAtivo).count();
        if (ativos >= LIMITE_EMPRESTIMOS_ATIVOS) {
            throw new ConflitoException(
                    "Membro atingiu o limite de " + LIMITE_EMPRESTIMOS_ATIVOS + " empréstimos ativos");
        }
        if (emprestimosDoMembro.stream().anyMatch(e -> e.estaAtrasadoEm(hoje))) {
            throw new ConflitoException("Membro possui empréstimo atrasado e não pode realizar novos empréstimos");
        }
        if (emprestimosDoMembro.stream().anyMatch(Emprestimo::possuiMultaPendente)) {
            throw new ConflitoException("membro possui multa pendente");
        }
    }
}
