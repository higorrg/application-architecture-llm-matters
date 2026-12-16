package br.edu.biblioteca.adapter.in.rest.dto;

import br.edu.biblioteca.domain.model.Membro;

public record MembroResponse(Long id, String nome, String email) {

    public static MembroResponse de(Membro membro) {
        return new MembroResponse(membro.getId(), membro.getNome(), membro.getEmail());
    }
}
