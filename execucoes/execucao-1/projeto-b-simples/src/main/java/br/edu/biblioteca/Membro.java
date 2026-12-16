package br.edu.biblioteca;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;

@Entity
public class Membro extends PanacheEntity {
    public String nome;
    @Column(unique = true, nullable = false)
    public String email;
}
