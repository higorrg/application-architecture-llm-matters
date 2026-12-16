package br.edu.biblioteca.domain.model;

import br.edu.biblioteca.domain.exception.ConflitoException;
import br.edu.biblioteca.domain.exception.DadosInvalidosException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LivroTest {

    @Test
    void novoLivroComecaComTodosOsExemplaresDisponiveis() {
        Livro livro = Livro.novo("Clean Code", "Robert C. Martin", "978-0132350884", 3);

        assertEquals(3, livro.getTotalExemplares());
        assertEquals(3, livro.getExemplaresDisponiveis());
    }

    @Test
    void rejeitaTotalDeExemplaresMenorQueUm() {
        assertThrows(DadosInvalidosException.class,
                () -> Livro.novo("Clean Code", "Robert C. Martin", "978-0132350884", 0));
    }

    @Test
    void rejeitaTituloEmBranco() {
        assertThrows(DadosInvalidosException.class,
                () -> Livro.novo("   ", "Robert C. Martin", "978-0132350884", 1));
    }

    @Test
    void regra1_emprestimoReduzDisponiveisEmUm() {
        Livro livro = Livro.novo("Clean Code", "Robert C. Martin", "978-0132350884", 2);

        livro.registrarEmprestimo();

        assertEquals(1, livro.getExemplaresDisponiveis());
    }

    @Test
    void regra1_semExemplaresDisponiveisNaoEmprestaENaoAlteraEstado() {
        Livro livro = Livro.novo("Clean Code", "Robert C. Martin", "978-0132350884", 1);
        livro.registrarEmprestimo();

        assertThrows(ConflitoException.class, livro::registrarEmprestimo);
        assertEquals(0, livro.getExemplaresDisponiveis());
    }

    @Test
    void regra4_devolucaoAumentaDisponiveisEmUm() {
        Livro livro = Livro.novo("Clean Code", "Robert C. Martin", "978-0132350884", 2);
        livro.registrarEmprestimo();

        livro.registrarDevolucao();

        assertEquals(2, livro.getExemplaresDisponiveis());
    }

    @Test
    void regra9_totalNaoPodeFicarAbaixoDosEmprestimosAtivos() {
        Livro livro = Livro.novo("Clean Code", "Robert C. Martin", "978-0132350884", 3);

        ConflitoException erro = assertThrows(ConflitoException.class,
                () -> livro.atualizar("Clean Code", "Robert C. Martin", "978-0132350884", 1, 2));

        assertEquals(3, livro.getTotalExemplares());
        assertEquals(3, livro.getExemplaresDisponiveis());
        assertTrue(erro.getMessage().contains("empréstimos ativos"));
    }

    @Test
    void regra9_reducaoAteONumeroDeEmprestimosAtivosEhPermitida() {
        Livro livro = Livro.novo("Clean Code", "Robert C. Martin", "978-0132350884", 3);

        livro.atualizar("Clean Code", "Robert C. Martin", "978-0132350884", 2, 2);

        assertEquals(2, livro.getTotalExemplares());
        assertEquals(0, livro.getExemplaresDisponiveis());
    }

    @Test
    void regra8_livroComEmprestimoAtivoNaoEhExcluivel() {
        Livro livro = Livro.novo("Clean Code", "Robert C. Martin", "978-0132350884", 1);

        assertThrows(ConflitoException.class, () -> livro.garantirExcluivel(1));
        livro.garantirExcluivel(0);
    }
}
