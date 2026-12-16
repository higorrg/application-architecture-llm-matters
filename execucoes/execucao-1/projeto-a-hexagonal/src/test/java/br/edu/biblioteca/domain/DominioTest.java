package br.edu.biblioteca.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import br.edu.biblioteca.domain.emprestimo.Emprestimo;
import br.edu.biblioteca.domain.emprestimo.PoliticaEmprestimo;
import br.edu.biblioteca.domain.excecao.ConflitoException;
import br.edu.biblioteca.domain.excecao.DadosInvalidosException;
import br.edu.biblioteca.domain.livro.Livro;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/** Testes unitários do domínio, sem framework. */
class DominioTest {

    private static final LocalDate HOJE = LocalDate.of(2025, 3, 10);

    @Test
    void livroNovoComecaComTodosOsExemplaresDisponiveis() {
        Livro livro = Livro.novo("Clean Code", "Robert C. Martin", "123", 3);

        assertEquals(3, livro.getExemplaresDisponiveis());
    }

    @Test
    void livroRejeitaCampoObrigatorioEmBranco() {
        assertThrows(DadosInvalidosException.class, () -> Livro.novo("   ", "autor", "123", 1));
    }

    @Test
    void livroRejeitaTotalMenorQueUm() {
        assertThrows(DadosInvalidosException.class, () -> Livro.novo("t", "a", "123", 0));
    }

    @Test
    void emprestarSemExemplarDisponivelLancaConflito() {
        Livro livro = Livro.reconstituir(1L, "t", "a", "123", 1, 0);

        assertThrows(ConflitoException.class, livro::emprestarExemplar);
    }

    @Test
    void reduzirTotalAbaixoDosEmprestimosAtivosLancaConflito() {
        Livro livro = Livro.reconstituir(1L, "t", "a", "123", 3, 1);

        assertThrows(ConflitoException.class,
                () -> livro.atualizarDados("t", "a", "123", 1, 2));
    }

    @Test
    void multaDeDoisReaisPorDiaDeAtrasoComTetoDeVinte() {
        Emprestimo emprestimo = Emprestimo.abrir(1L, 1L, HOJE);

        Emprestimo devolvido = emprestimo.devolver(HOJE.plusDays(17));

        assertEquals(0, new BigDecimal("6.00").compareTo(devolvido.getMulta()));
        assertEquals(0, new BigDecimal("20.00").compareTo(Emprestimo.abrir(1L, 1L, HOJE).devolver(HOJE.plusDays(60)).getMulta()));
        assertEquals(0, new BigDecimal("6.00").compareTo(devolvido.valorMultaPendente()));
    }

    @Test
    void devolucaoNoPrazoGeraMultaZero() {
        Emprestimo devolvido = Emprestimo.abrir(1L, 1L, HOJE).devolver(HOJE.plusDays(14));

        assertEquals(0, BigDecimal.ZERO.compareTo(devolvido.getMulta()));
        assertFalse(devolvido.possuiMultaPendente());
    }

    @Test
    void emprestimoJaDevolvidoNaoPodeSerDevolvidoNovamente() {
        Emprestimo devolvido = Emprestimo.abrir(1L, 1L, HOJE).devolver(HOJE);

        assertThrows(ConflitoException.class, () -> devolvido.devolver(HOJE));
    }

    @Test
    void politicaBloqueiaQuartoEmprestimoAtivo() {
        List<Emprestimo> ativos = List.of(
                Emprestimo.abrir(1L, 1L, HOJE),
                Emprestimo.abrir(2L, 1L, HOJE),
                Emprestimo.abrir(3L, 1L, HOJE));

        assertThrows(ConflitoException.class,
                () -> PoliticaEmprestimo.verificarElegibilidade(ativos, HOJE));
    }
}
