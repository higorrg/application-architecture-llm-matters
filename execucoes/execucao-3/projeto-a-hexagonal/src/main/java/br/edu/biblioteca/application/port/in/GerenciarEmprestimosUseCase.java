package br.edu.biblioteca.application.port.in;

import br.edu.biblioteca.domain.model.Emprestimo;

import java.util.List;

public interface GerenciarEmprestimosUseCase {

    Emprestimo emprestar(Long livroId, Long membroId);

    List<Emprestimo> listar();

    Emprestimo devolver(Long emprestimoId);
}
