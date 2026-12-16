package br.edu.biblioteca.adaptador.entrada.rest.dto;

import br.edu.biblioteca.domain.membro.Membro;

public record MembroResposta(Long id, String nome, String email) {

    public static MembroResposta de(Membro membro) {
        return new MembroResposta(membro.getId(), membro.getNome(), membro.getEmail());
    }
}
