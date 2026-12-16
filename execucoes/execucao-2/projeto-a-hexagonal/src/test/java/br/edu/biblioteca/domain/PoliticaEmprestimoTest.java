package br.edu.biblioteca.domain;

import br.edu.biblioteca.domain.exception.ErroDeNegocio;
import br.edu.biblioteca.domain.model.Emprestimo;
import br.edu.biblioteca.domain.model.PoliticaEmprestimo;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PoliticaEmprestimoTest {

    private static final LocalDate HOJE = LocalDate.of(2026, 5, 10);

    @Test
    void regra2BloqueiaQuartoEmprestimoAtivo() {
        List<Emprestimo> ativos = List.of(
                Emprestimo.novo(1L, 9L, HOJE), Emprestimo.novo(2L, 9L, HOJE), Emprestimo.novo(3L, 9L, HOJE));
        ErroDeNegocio erro = assertThrows(ErroDeNegocio.class,
                () -> PoliticaEmprestimo.validarNovoEmprestimo(ativos, HOJE));
        assertEquals(ErroDeNegocio.Categoria.CONFLITO, erro.getCategoria());
    }

    @Test
    void regra2PermiteAteTresEmprestimosAtivos() {
        List<Emprestimo> ativos = List.of(Emprestimo.novo(1L, 9L, HOJE), Emprestimo.novo(2L, 9L, HOJE));
        assertDoesNotThrow(() -> PoliticaEmprestimo.validarNovoEmprestimo(ativos, HOJE));
    }

    @Test
    void regra3BloqueiaMembroComAtraso() {
        List<Emprestimo> ativos = List.of(Emprestimo.novo(1L, 9L, HOJE.minusDays(20)));
        ErroDeNegocio erro = assertThrows(ErroDeNegocio.class,
                () -> PoliticaEmprestimo.validarNovoEmprestimo(ativos, HOJE));
        assertEquals(ErroDeNegocio.Categoria.CONFLITO, erro.getCategoria());
    }

    @Test
    void regra6BloqueiaMembroComMultaPendente() {
        Emprestimo devolvido = Emprestimo.novo(1L, 9L, HOJE);
        devolvido.registrarDevolucao(HOJE.plusDays(20));
        ErroDeNegocio erro = assertThrows(ErroDeNegocio.class,
                () -> PoliticaEmprestimo.validarNovoEmprestimo(List.of(devolvido), HOJE.plusDays(20)));
        assertEquals(ErroDeNegocio.Categoria.CONFLITO, erro.getCategoria());
        assertEquals("membro possui multa pendente", erro.getMessage());
    }

    @Test
    void regra6LiberaMembroDepoisDoPagamento() {
        Emprestimo devolvido = Emprestimo.novo(1L, 9L, HOJE);
        devolvido.registrarDevolucao(HOJE.plusDays(20));
        devolvido.quitarMulta();
        assertDoesNotThrow(() -> PoliticaEmprestimo.validarNovoEmprestimo(List.of(devolvido), HOJE.plusDays(20)));
    }

    @Test
    void regra3NaoBloqueiaComEmprestimoAindaNoPrazo() {
        List<Emprestimo> ativos = List.of(Emprestimo.novo(1L, 9L, HOJE));
        assertDoesNotThrow(() -> PoliticaEmprestimo.validarNovoEmprestimo(ativos, HOJE));
    }
}
