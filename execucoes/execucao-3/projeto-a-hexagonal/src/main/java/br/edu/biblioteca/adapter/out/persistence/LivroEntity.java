package br.edu.biblioteca.adapter.out.persistence;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "livros")
public class LivroEntity extends PanacheEntity {

    @Column(nullable = false)
    public String titulo;

    @Column(nullable = false)
    public String autor;

    @Column(nullable = false, unique = true)
    public String isbn;

    @Column(nullable = false)
    public int totalExemplares;

    @Column(nullable = false)
    public int exemplaresDisponiveis;
}
