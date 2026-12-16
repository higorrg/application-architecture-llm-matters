package br.edu.biblioteca.adaptador.saida.persistencia;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "membro")
public class MembroEntity extends PanacheEntity {

    public String nome;

    @Column(nullable = false, unique = true)
    public String email;
}
