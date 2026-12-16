package br.edu.biblioteca.domain.model;

public final class Membro {

    private final Long id;
    private String nome;
    private String email;

    private Membro(Long id, String nome, String email) {
        this.id = id;
        this.nome = nome;
        this.email = email;
    }

    public static Membro novo(String nome, String email) {
        return new Membro(null, Validacao.textoObrigatorio(nome, "nome"),
                Validacao.textoObrigatorio(email, "email"));
    }

    public static Membro reconstituir(Long id, String nome, String email) {
        return new Membro(id, nome, email);
    }

    public void atualizar(String nome, String email) {
        this.nome = Validacao.textoObrigatorio(nome, "nome");
        this.email = Validacao.textoObrigatorio(email, "email");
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
