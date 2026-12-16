package br.edu.biblioteca.application.porta.saida;

import br.edu.biblioteca.domain.emprestimo.Emprestimo;

import java.util.List;
import java.util.Optional;

/** Porta de saída: persistência de empréstimos. */
public interface EmprestimoRepositorio {

    Emprestimo salvar(Emprestimo emprestimo);

    Optional<Emprestimo> buscarPorId(Long id);

    List<Emprestimo> listar();

    List<Emprestimo> listarPorMembro(Long membroId);

    long contarAtivosPorLivro(Long livroId);

    long contarAtivosPorMembro(Long membroId);
}
