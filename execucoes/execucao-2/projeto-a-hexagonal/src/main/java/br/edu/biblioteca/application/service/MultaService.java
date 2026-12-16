package br.edu.biblioteca.application.service;

import br.edu.biblioteca.application.port.in.PagarMultasUseCase;
import br.edu.biblioteca.application.port.out.EmprestimoRepositorio;
import br.edu.biblioteca.application.port.out.MembroRepositorio;
import br.edu.biblioteca.domain.exception.ErroDeNegocio;
import br.edu.biblioteca.domain.model.Emprestimo;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.math.BigDecimal;

@ApplicationScoped
public class MultaService implements PagarMultasUseCase {

    private final MembroRepositorio membros;
    private final EmprestimoRepositorio emprestimos;

    @Inject
    public MultaService(MembroRepositorio membros, EmprestimoRepositorio emprestimos) {
        this.membros = membros;
        this.emprestimos = emprestimos;
    }

    /** Regra 7: quita todas as multas pendentes do membro de uma vez. */
    @Override
    @Transactional
    public BigDecimal pagarMultas(Long membroId) {
        membros.buscarPorId(membroId)
                .orElseThrow(() -> ErroDeNegocio.naoEncontrado("Membro " + membroId + " não encontrado."));

        BigDecimal totalPago = BigDecimal.ZERO.setScale(2);
        for (Emprestimo emprestimo : emprestimos.buscarPorMembro(membroId)) {
            if (emprestimo.possuiMultaPendente()) {
                totalPago = totalPago.add(emprestimo.quitarMulta());
                emprestimos.salvar(emprestimo);
            }
        }
        return totalPago;
    }
}
