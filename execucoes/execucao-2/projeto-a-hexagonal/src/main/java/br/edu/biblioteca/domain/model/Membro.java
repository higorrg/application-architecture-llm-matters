package br.edu.biblioteca.domain.model;

public final class Membro {

    private final Long id;
    private String nome;
    private String email;

    private Membro(Long id, String nome, String email) {
        this.id = id;
        this.nome = Validacoes.textoObrigatorio(nome, "nome");
        this.email = Validacoes.textoObrigatorio(email, "email");
    }

    public static Membro novo(String nome, String email) {
        return new Membro(null, nome, email);
    }

    public static Membro reconstituir(Long id, String nome, String email) {
        return new Membro(id, nome, email);
    }

    public void atualizar(String nome, String email) {
        Validacoes.textoObrigatorio(nome, "nome");
        Validacoes.textoObrigatorio(email, "email");
        this.nome = nome;
        this.email = email;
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
