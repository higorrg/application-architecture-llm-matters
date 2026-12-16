package br.edu.biblioteca.adapter.in.rest.dto;

import br.edu.biblioteca.application.port.in.GerenciarMembrosUseCase.DadosMembro;
import br.edu.biblioteca.domain.model.Membro;
import jakarta.validation.constraints.NotBlank;

public final class MembroDto {

    private MembroDto() {
    }

    public record Requisicao(@NotBlank String nome, @NotBlank String email) {

        public DadosMembro paraDados() {
            return new DadosMembro(nome, email);
        }
    }

    public record Resposta(Long id, String nome, String email) {

        public static Resposta de(Membro membro) {
            return new Resposta(membro.getId(), membro.getNome(), membro.getEmail());
        }
    }
}
