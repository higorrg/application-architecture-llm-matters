package br.edu.biblioteca;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.Entity;

@Entity
public class Livro extends PanacheEntity {
    public String titulo;
    public String autor;
    public String isbn;
    public int totalExemplares;
    public int exemplaresDisponiveis;
}
