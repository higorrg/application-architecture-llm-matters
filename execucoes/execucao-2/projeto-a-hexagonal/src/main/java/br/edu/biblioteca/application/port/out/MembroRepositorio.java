package br.edu.biblioteca.application.port.out;

import br.edu.biblioteca.domain.model.Membro;

import java.util.List;
import java.util.Optional;

public interface MembroRepositorio {

    Membro salvar(Membro membro);

    Optional<Membro> buscarPorId(Long id);

    List<Membro> listar();

    /** Indica se outro membro (diferente de {@code idIgnorado}) já usa o e-mail. */
    boolean existeEmailEmOutroMembro(String email, Long idIgnorado);

    void excluir(Long id);
}
