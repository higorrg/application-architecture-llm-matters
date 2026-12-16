package br.edu.biblioteca.application.service;

import br.edu.biblioteca.application.port.in.PagarMultasUseCase;
import br.edu.biblioteca.application.port.out.EmprestimoRepositorio;
import br.edu.biblioteca.application.port.out.MembroRepositorio;
import br.edu.biblioteca.domain.exception.RecursoNaoEncontradoException;
import br.edu.biblioteca.domain.model.Emprestimo;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

import java.math.BigDecimal;

@ApplicationScoped
public class MultaService implements PagarMultasUseCase {

    private final MembroRepositorio membros;
    private final EmprestimoRepositorio emprestimos;

    public MultaService(MembroRepositorio membros, EmprestimoRepositorio emprestimos) {
        this.membros = membros;
        this.emprestimos = emprestimos;
    }

    @Override
    @Transactional
    public BigDecimal pagarMultas(Long membroId) {
        membros.buscarPorId(membroId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Membro", membroId));

        BigDecimal total = BigDecimal.ZERO.setScale(2);
        for (Emprestimo emprestimo : emprestimos.listarPorMembro(membroId)) {
            total = total.add(emprestimo.pagarMulta());
            emprestimos.salvar(emprestimo);
        }
        return total;
    }
}
