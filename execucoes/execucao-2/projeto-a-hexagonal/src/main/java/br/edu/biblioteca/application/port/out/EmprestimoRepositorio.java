package br.edu.biblioteca.application.port.out;

import br.edu.biblioteca.domain.model.Emprestimo;

import java.util.List;
import java.util.Optional;

public interface EmprestimoRepositorio {

    Emprestimo salvar(Emprestimo emprestimo);

    Optional<Emprestimo> buscarPorId(Long id);

    List<Emprestimo> listar();

    List<Emprestimo> buscarAtivosPorMembro(Long membroId);

    List<Emprestimo> buscarPorMembro(Long membroId);

    long contarAtivosPorLivro(Long livroId);
}
