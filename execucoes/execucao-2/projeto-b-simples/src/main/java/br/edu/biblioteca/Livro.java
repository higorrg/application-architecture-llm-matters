package br.edu.biblioteca;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;

@Entity
public class Livro extends PanacheEntity {
    public String titulo;
    public String autor;
    @Column(unique = true)
    public String isbn;
    public Integer totalExemplares;
    public int exemplaresDisponiveis;
}
