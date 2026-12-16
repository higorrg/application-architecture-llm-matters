package br.edu.biblioteca.application.port.out;

import br.edu.biblioteca.domain.model.Emprestimo;

import java.util.List;
import java.util.Optional;

public interface EmprestimoRepositorio {

    Emprestimo salvar(Emprestimo emprestimo);

    Optional<Emprestimo> buscarPorId(Long id);

    List<Emprestimo> listar();

    List<Emprestimo> listarPorLivro(Long livroId);

    List<Emprestimo> listarPorMembro(Long membroId);
}
