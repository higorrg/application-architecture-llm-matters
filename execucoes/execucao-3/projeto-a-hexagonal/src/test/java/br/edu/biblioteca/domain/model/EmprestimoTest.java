package br.edu.biblioteca.domain.model;

import br.edu.biblioteca.domain.exception.ConflitoException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EmprestimoTest {

    private static final LocalDate HOJE = LocalDate.of(2026, 1, 10);

    @Test
    void prazoEhDeQuatorzeDiasAposAEmprestimo() {
        Emprestimo emprestimo = Emprestimo.abrir(1L, 1L, HOJE);

        assertEquals(HOJE, emprestimo.getDataEmprestimo());
        assertEquals(LocalDate.of(2026, 1, 24), emprestimo.getDataPrevistaDevolucao());
        assertTrue(emprestimo.estaAtivo());
        assertNull(emprestimo.getDataDevolucao());
        assertNull(emprestimo.getMulta());
    }

    @Test
    void regra3_atrasoSomenteAposODiaPrevisto() {
        Emprestimo emprestimo = Emprestimo.abrir(1L, 1L, HOJE);
        LocalDate prevista = emprestimo.getDataPrevistaDevolucao();

        assertFalse(emprestimo.estaAtrasadoEm(prevista));
        assertTrue(emprestimo.estaAtrasadoEm(prevista.plusDays(1)));
    }

    @Test
    void regra5_devolucaoNoPrazoGeraMultaZero() {
        Emprestimo emprestimo = Emprestimo.abrir(1L, 1L, HOJE);

        emprestimo.devolver(emprestimo.getDataPrevistaDevolucao());

        assertEquals(0, BigDecimal.ZERO.compareTo(emprestimo.getMulta()));
        assertFalse(emprestimo.temMultaPendente());
    }

    @Test
    void regra5_multaEhDoisReaisPorDiaDeAtraso() {
        Emprestimo emprestimo = Emprestimo.abrir(1L, 1L, HOJE);

        emprestimo.devolver(emprestimo.getDataPrevistaDevolucao().plusDays(3));

        assertEquals(0, new BigDecimal("6.00").compareTo(emprestimo.getMulta()));
        assertTrue(emprestimo.temMultaPendente());
    }

    @Test
    void regra5_multaTemTetoDeVinteReais() {
        Emprestimo emprestimo = Emprestimo.abrir(1L, 1L, HOJE);

        emprestimo.devolver(emprestimo.getDataPrevistaDevolucao().plusDays(365));

        assertEquals(0, new BigDecimal("20.00").compareTo(emprestimo.getMulta()));
    }

    @Test
    void regra6_multaPendenteNaoImpedeOutrasOperacoes() {
        Emprestimo emprestimo = Emprestimo.abrir(1L, 1L, HOJE);
        emprestimo.devolver(emprestimo.getDataPrevistaDevolucao().plusDays(2));

        assertTrue(emprestimo.temMultaPendente());
        assertEquals(0, new BigDecimal("4.00").compareTo(emprestimo.getMulta()));
    }

    @Test
    void regra7_pagarMultaQuitaAPendenciaEDevolveOValor() {
        Emprestimo emprestimo = Emprestimo.abrir(1L, 1L, HOJE);
        emprestimo.devolver(emprestimo.getDataPrevistaDevolucao().plusDays(4));

        BigDecimal pago = emprestimo.pagarMulta();

        assertEquals(0, new BigDecimal("8.00").compareTo(pago));
        assertTrue(emprestimo.isMultaPaga());
        assertFalse(emprestimo.temMultaPendente());
        assertEquals(0, BigDecimal.ZERO.compareTo(emprestimo.pagarMulta()));
    }

    @Test
    void devolverDuasVezesEhConflito() {
        Emprestimo emprestimo = Emprestimo.abrir(1L, 1L, HOJE);
        emprestimo.devolver(HOJE);

        assertThrows(ConflitoException.class, () -> emprestimo.devolver(HOJE));
    }
}
