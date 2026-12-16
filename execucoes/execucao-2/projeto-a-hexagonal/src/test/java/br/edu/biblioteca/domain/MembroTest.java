package br.edu.biblioteca.domain;

import br.edu.biblioteca.domain.exception.ErroDeNegocio;
import br.edu.biblioteca.domain.model.Membro;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class MembroTest {

    @Test
    void criaMembroComNomeEEmail() {
        Membro membro = Membro.novo("Ana", "ana@teste.com");
        assertEquals("Ana", membro.getNome());
        assertEquals("ana@teste.com", membro.getEmail());
    }

    @Test
    void exigeNomeEEmailNaoVazios() {
        assertEquals(ErroDeNegocio.Categoria.DADOS_INVALIDOS,
                assertThrows(ErroDeNegocio.class, () -> Membro.novo("", "a@b.com")).getCategoria());
        assertEquals(ErroDeNegocio.Categoria.DADOS_INVALIDOS,
                assertThrows(ErroDeNegocio.class, () -> Membro.novo("Ana", "   ")).getCategoria());
    }
}
