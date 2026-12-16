package br.edu.biblioteca.application.porta.saida;

import br.edu.biblioteca.domain.membro.Membro;

import java.util.List;
import java.util.Optional;

/** Porta de saída: persistência de membros. */
public interface MembroRepositorio {

    Membro salvar(Membro membro);

    Optional<Membro> buscarPorId(Long id);

    Optional<Membro> buscarPorEmail(String email);

    List<Membro> listar();

    void excluir(Long id);
}
