package br.edu.biblioteca;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.Entity;

@Entity
public class Membro extends PanacheEntity {
    public String nome;
    public String email;
}
