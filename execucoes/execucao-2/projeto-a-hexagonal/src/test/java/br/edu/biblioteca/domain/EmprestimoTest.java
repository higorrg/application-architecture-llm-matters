package br.edu.biblioteca.domain;

import br.edu.biblioteca.domain.exception.ErroDeNegocio;
import br.edu.biblioteca.domain.model.Emprestimo;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EmprestimoTest {

    private static final LocalDate HOJE = LocalDate.of(2026, 3, 1);

    @Test
    void prazoPrevistoEhQuatorzeDiasAposOEmprestimo() {
        Emprestimo emprestimo = Emprestimo.novo(1L, 2L, HOJE);
        assertEquals(HOJE, emprestimo.getDataEmprestimo());
        assertEquals(LocalDate.of(2026, 3, 15), emprestimo.getDataPrevistaDevolucao());
        assertTrue(emprestimo.estaAtivo());
        assertNull(emprestimo.getMulta());
    }

    @Test
    void atrasoSoExisteAposADataPrevista() {
        Emprestimo emprestimo = Emprestimo.novo(1L, 2L, HOJE);
        assertFalse(emprestimo.estaAtrasadoEm(LocalDate.of(2026, 3, 15)));
        assertTrue(emprestimo.estaAtrasadoEm(LocalDate.of(2026, 3, 16)));
    }

    @Test
    void emprestimoDevolvidoNaoEstaAtrasado() {
        Emprestimo emprestimo = Emprestimo.novo(1L, 2L, HOJE);
        emprestimo.registrarDevolucao(HOJE.plusDays(1));
        assertFalse(emprestimo.estaAtrasadoEm(HOJE.plusDays(30)));
    }

    @Test
    void devolucaoNoPrazoTemMultaZero() {
        Emprestimo emprestimo = Emprestimo.novo(1L, 2L, HOJE);
        emprestimo.registrarDevolucao(LocalDate.of(2026, 3, 15));
        assertEquals(0, emprestimo.getMulta().compareTo(BigDecimal.ZERO));
        assertFalse(emprestimo.possuiMultaPendente());
    }

    @Test
    void multaEhDoisReaisPorDiaDeAtraso() {
        Emprestimo emprestimo = Emprestimo.novo(1L, 2L, HOJE);
        emprestimo.registrarDevolucao(LocalDate.of(2026, 3, 18));
        assertEquals(0, emprestimo.getMulta().compareTo(new BigDecimal("6.00")));
        assertTrue(emprestimo.possuiMultaPendente());
    }

    @Test
    void quitarMultaMarcaComoPagaEDevolveOValor() {
        Emprestimo emprestimo = Emprestimo.novo(1L, 2L, HOJE);
        emprestimo.registrarDevolucao(LocalDate.of(2026, 3, 17));

        BigDecimal quitado = emprestimo.quitarMulta();

        assertEquals(0, quitado.compareTo(new BigDecimal("4.00")));
        assertFalse(emprestimo.possuiMultaPendente());
    }

    @Test
    void multaTemTetoDeVinteReais() {
        Emprestimo emprestimo = Emprestimo.novo(1L, 2L, HOJE);
        emprestimo.registrarDevolucao(HOJE.plusDays(60));
        assertEquals(0, emprestimo.getMulta().compareTo(new BigDecimal("20.00")));
    }

    @Test
    void devolverDuasVezesFalha() {
        Emprestimo emprestimo = Emprestimo.novo(1L, 2L, HOJE);
        emprestimo.registrarDevolucao(HOJE);
        ErroDeNegocio erro = assertThrows(ErroDeNegocio.class, () -> emprestimo.registrarDevolucao(HOJE));
        assertEquals(ErroDeNegocio.Categoria.CONFLITO, erro.getCategoria());
    }
}
