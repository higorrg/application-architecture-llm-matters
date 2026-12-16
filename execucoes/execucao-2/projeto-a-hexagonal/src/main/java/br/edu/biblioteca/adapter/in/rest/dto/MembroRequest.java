package br.edu.biblioteca.adapter.in.rest.dto;

import br.edu.biblioteca.application.port.in.DadosMembro;
import jakarta.validation.constraints.NotBlank;

public record MembroRequest(@NotBlank(message = "O campo 'nome' é obrigatório.") String nome, @NotBlank(message = "O campo 'email' é obrigatório.") String email) {

    public DadosMembro paraDados() {
        return new DadosMembro(nome, email);
    }
}
