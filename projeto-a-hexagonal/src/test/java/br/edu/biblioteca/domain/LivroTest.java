package br.edu.biblioteca.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class LivroTest {

    @Test
    void reservarSemExemplarDisponivelFalha() {
        Livro livro = Livro.novo("T", "A", "123", 1);
        livro.reservarExemplar();
        assertThrows(ErroNegocio.class, livro::reservarExemplar);
    }

    @Test
    void totalNaoPodeFicarAbaixoDosEmprestimosAtivos() {
        Livro livro = Livro.novo("T", "A", "123", 3);
        assertThrows(ErroNegocio.class, () -> livro.alterar("T", "A", "123", 1, 2));
    }

    @Test
    void alterarRecalculaDisponiveisPelosEmprestimosAtivos() {
        Livro livro = Livro.novo("T", "A", "123", 3);
        livro.alterar("T", "A", "123", 5, 2);
        assertEquals(3, livro.getExemplaresDisponiveis());
    }

    @Test
    void totalDeveSerAoMenosUm() {
        assertThrows(ErroNegocio.class, () -> Livro.novo("T", "A", "123", 0));
    }
}
