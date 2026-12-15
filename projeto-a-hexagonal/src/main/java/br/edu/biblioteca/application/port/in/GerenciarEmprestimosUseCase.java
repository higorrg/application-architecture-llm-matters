package br.edu.biblioteca.application.port.in;

import br.edu.biblioteca.domain.Emprestimo;
import java.math.BigDecimal;
import java.util.List;

public interface GerenciarEmprestimosUseCase {
    Emprestimo emprestar(Long livroId, Long membroId);
    List<Emprestimo> listar();
    Emprestimo devolver(Long emprestimoId);
    BigDecimal pagarMultas(Long membroId);
}
