package br.edu.biblioteca.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class EmprestimoTest {

    private static final LocalDate HOJE = LocalDate.of(2026, 1, 20);

    @Test
    void devolucaoNoPrazoNaoGeraMulta() {
        Emprestimo e = Emprestimo.abrir(1L, 1L, HOJE);
        e.devolver(HOJE.plusDays(Emprestimo.PRAZO_DIAS));
        assertEquals(0, e.multaPendente().compareTo(BigDecimal.ZERO));
    }

    @Test
    void multaEhDoisReaisPorDiaDeAtraso() {
        Emprestimo e = Emprestimo.abrir(1L, 1L, HOJE);
        e.devolver(HOJE.plusDays(Emprestimo.PRAZO_DIAS + 5));
        assertEquals(0, e.multaPendente().compareTo(new BigDecimal("10.00")));
    }

    @Test
    void multaTemTetoDeVinteReais() {
        Emprestimo e = Emprestimo.abrir(1L, 1L, HOJE);
        e.devolver(HOJE.plusDays(Emprestimo.PRAZO_DIAS + 30));
        assertEquals(0, e.multaPendente().compareTo(new BigDecimal("20.00")));
    }

    @Test
    void multaPagaDeixaDeSerPendente() {
        Emprestimo e = Emprestimo.abrir(1L, 1L, HOJE);
        e.devolver(HOJE.plusDays(Emprestimo.PRAZO_DIAS + 2));
        e.pagarMulta();
        assertEquals(0, e.multaPendente().compareTo(BigDecimal.ZERO));
    }

    @Test
    void devolverDuasVezesFalha() {
        Emprestimo e = Emprestimo.abrir(1L, 1L, HOJE);
        e.devolver(HOJE);
        assertThrows(ErroNegocio.class, () -> e.devolver(HOJE));
    }

    @Test
    void membroComTresAtivosNaoPodeEmprestarNovamente() {
        Emprestimo ativo = Emprestimo.abrir(1L, 1L, HOJE);
        java.util.List<Emprestimo> tres = java.util.List.of(ativo, ativo, ativo);
        assertThrows(ErroNegocio.class, () -> Emprestimo.validarNovoEmprestimo(tres, java.util.List.of(), HOJE));
    }

    @Test
    void membroComMultaPendenteNaoPodeEmprestar() {
        Emprestimo comMulta = Emprestimo.abrir(1L, 1L, HOJE);
        comMulta.devolver(HOJE.plusDays(Emprestimo.PRAZO_DIAS + 1));
        java.util.List<Emprestimo> pendentes = java.util.List.of(comMulta);
        assertThrows(ErroNegocio.class, () -> Emprestimo.validarNovoEmprestimo(java.util.List.of(), pendentes, HOJE));
    }
}
