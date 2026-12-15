package br.edu.biblioteca.application.port.out;

import br.edu.biblioteca.domain.Emprestimo;
import java.util.List;
import java.util.Optional;

public interface EmprestimoRepositorio {
    Emprestimo salvar(Emprestimo emprestimo);
    Optional<Emprestimo> buscarPorId(Long id);
    List<Emprestimo> listarTodos();
    List<Emprestimo> listarAtivosPorMembro(Long membroId);
    List<Emprestimo> listarComMultaPendentePorMembro(Long membroId);
    long contarAtivosPorLivro(Long livroId);
}
