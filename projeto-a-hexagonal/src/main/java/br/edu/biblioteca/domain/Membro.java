package br.edu.biblioteca.domain;

public class Membro {

    private final Long id;
    private String nome;
    private String email;

    private Membro(Long id, String nome, String email) {
        this.id = id;
        this.nome = nome;
        this.email = email;
    }

    public static Membro novo(String nome, String email) {
        validarDados(nome, email);
        return new Membro(null, nome, email);
    }

    public static Membro reconstituir(Long id, String nome, String email) {
        return new Membro(id, nome, email);
    }

    public static void validarDados(String nome, String email) {
        if (estaVazio(nome) || estaVazio(email)) {
            throw ErroNegocio.invalido("dados inválidos");
        }
    }

    public void alterar(String nome, String email) {
        validarDados(nome, email);
        this.nome = nome;
        this.email = email;
    }

    private static boolean estaVazio(String texto) {
        return texto == null || texto.isBlank();
    }

    public Long getId() { return id; }
    public String getNome() { return nome; }
    public String getEmail() { return email; }
}
