package br.edu.biblioteca.adapter.in.rest.dto;

import jakarta.validation.constraints.NotNull;

public record EmprestimoRequest(@NotNull(message = "O campo 'livroId' é obrigatório.") Long livroId, @NotNull(message = "O campo 'membroId' é obrigatório.") Long membroId) {
}
