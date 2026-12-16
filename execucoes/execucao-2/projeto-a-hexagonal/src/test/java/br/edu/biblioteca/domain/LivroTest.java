package br.edu.biblioteca.domain;

import br.edu.biblioteca.domain.exception.ErroDeNegocio;
import br.edu.biblioteca.domain.model.Livro;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

class LivroTest {

    @Test
    void novoLivroTemTodosOsExemplaresDisponiveis() {
        Livro livro = Livro.novo("Titulo", "Autor", "isbn", 4);
        assertEquals(4, livro.getExemplaresDisponiveis());
    }

    @Test
    void novoLivroExigeTituloAutorEIsbn() {
        assertEquals(ErroDeNegocio.Categoria.DADOS_INVALIDOS,
                assertThrows(ErroDeNegocio.class, () -> Livro.novo(null, "A", "i", 1)).getCategoria());
        assertEquals(ErroDeNegocio.Categoria.DADOS_INVALIDOS,
                assertThrows(ErroDeNegocio.class, () -> Livro.novo("T", " ", "i", 1)).getCategoria());
        assertEquals(ErroDeNegocio.Categoria.DADOS_INVALIDOS,
                assertThrows(ErroDeNegocio.class, () -> Livro.novo("T", "A", "", 1)).getCategoria());
    }

    @Test
    void novoLivroExigeAoMenosUmExemplar() {
        assertEquals(ErroDeNegocio.Categoria.DADOS_INVALIDOS,
                assertThrows(ErroDeNegocio.class, () -> Livro.novo("T", "A", "i", 0)).getCategoria());
    }

    @Test
    void regra1NaoEmprestaSemExemplarDisponivel() {
        Livro livro = Livro.reconstituir(1L, "T", "A", "i", 1, 0);
        ErroDeNegocio erro = assertThrows(ErroDeNegocio.class, livro::emprestarExemplar);
        assertEquals(ErroDeNegocio.Categoria.CONFLITO, erro.getCategoria());
        assertFalse(livro.possuiExemplarDisponivel());
    }

    @Test
    void emprestarERetornarAjustamDisponiveis() {
        Livro livro = Livro.novo("T", "A", "i", 2);
        livro.emprestarExemplar();
        assertEquals(1, livro.getExemplaresDisponiveis());
        livro.devolverExemplar();
        assertEquals(2, livro.getExemplaresDisponiveis());
    }

    @Test
    void regra9NaoPermiteTotalMenorQueEmprestimosAtivos() {
        Livro livro = Livro.reconstituir(1L, "T", "A", "i", 5, 2);
        ErroDeNegocio erro = assertThrows(ErroDeNegocio.class,
                () -> livro.atualizar("T", "A", "i", 2, 3));
        assertEquals(ErroDeNegocio.Categoria.CONFLITO, erro.getCategoria());
        assertEquals(5, livro.getTotalExemplares());
    }

    @Test
    void atualizacaoRecalculaDisponiveisPeloNovoTotal() {
        Livro livro = Livro.reconstituir(1L, "T", "A", "i", 5, 3);
        livro.atualizar("Novo", "Autor", "i2", 6, 2);
        assertEquals(6, livro.getTotalExemplares());
        assertEquals(4, livro.getExemplaresDisponiveis());
        assertEquals("Novo", livro.getTitulo());
    }
}
