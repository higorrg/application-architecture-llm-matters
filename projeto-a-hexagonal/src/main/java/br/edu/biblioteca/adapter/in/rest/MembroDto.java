package br.edu.biblioteca.adapter.in.rest;

import br.edu.biblioteca.application.port.in.DadosMembro;
import br.edu.biblioteca.domain.Membro;

public final class MembroDto {

    private MembroDto() {
    }

    public record Requisicao(String nome, String email) {
        DadosMembro paraDados() {
            return new DadosMembro(nome, email);
        }
    }

    public record Resposta(Long id, String nome, String email) {
        static Resposta de(Membro membro) {
            return new Resposta(membro.getId(), membro.getNome(), membro.getEmail());
        }
    }
}
