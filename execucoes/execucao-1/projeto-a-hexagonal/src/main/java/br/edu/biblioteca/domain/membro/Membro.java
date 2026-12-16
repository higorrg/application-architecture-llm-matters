package br.edu.biblioteca.domain.membro;

import br.edu.biblioteca.domain.Validacao;

/** Agregado Membro. Imutável: as operações devolvem uma nova instância. */
public final class Membro {

    private final Long id;
    private final String nome;
    private final String email;

    private Membro(Long id, String nome, String email) {
        this.id = id;
        this.nome = nome;
        this.email = email;
    }

    public static Membro novo(String nome, String email) {
        return new Membro(null,
                Validacao.textoObrigatorio(nome, "nome"),
                Validacao.textoObrigatorio(email, "email"));
    }

    public static Membro reconstituir(Long id, String nome, String email) {
        return new Membro(id, nome, email);
    }

    public Membro atualizarDados(String novoNome, String novoEmail) {
        return new Membro(id,
                Validacao.textoObrigatorio(novoNome, "nome"),
                Validacao.textoObrigatorio(novoEmail, "email"));
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getEmail() {
        return email;
    }
}
