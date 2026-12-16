package br.edu.biblioteca.application.porta.entrada;

import br.edu.biblioteca.domain.emprestimo.Emprestimo;

import java.util.List;

/** Porta de entrada: empréstimos e devoluções. */
public interface GerenciarEmprestimos {

    Emprestimo emprestar(Long livroId, Long membroId);

    Emprestimo devolver(Long emprestimoId);

    List<Emprestimo> listar();
}
