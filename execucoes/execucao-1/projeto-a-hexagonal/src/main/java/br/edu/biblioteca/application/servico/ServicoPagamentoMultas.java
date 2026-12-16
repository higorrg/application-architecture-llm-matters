package br.edu.biblioteca.application.servico;

import br.edu.biblioteca.application.porta.entrada.PagarMultas;
import br.edu.biblioteca.application.porta.saida.EmprestimoRepositorio;
import br.edu.biblioteca.application.porta.saida.MembroRepositorio;
import br.edu.biblioteca.domain.emprestimo.Emprestimo;
import br.edu.biblioteca.domain.excecao.RecursoNaoEncontradoException;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.math.BigDecimal;

@ApplicationScoped
@Transactional
public class ServicoPagamentoMultas implements PagarMultas {

    private final MembroRepositorio membros;
    private final EmprestimoRepositorio emprestimos;

    @Inject
    public ServicoPagamentoMultas(MembroRepositorio membros, EmprestimoRepositorio emprestimos) {
        this.membros = membros;
        this.emprestimos = emprestimos;
    }

    @Override
    public BigDecimal pagarMultas(Long membroId) {
        membros.buscarPorId(membroId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Membro " + membroId + " não encontrado"));

        BigDecimal totalPago = BigDecimal.ZERO.setScale(2);
        for (Emprestimo emprestimo : emprestimos.listarPorMembro(membroId)) {
            if (emprestimo.possuiMultaPendente()) {
                totalPago = totalPago.add(emprestimo.valorMultaPendente());
                emprestimos.salvar(emprestimo.quitarMulta());
            }
        }
        return totalPago;
    }
}
