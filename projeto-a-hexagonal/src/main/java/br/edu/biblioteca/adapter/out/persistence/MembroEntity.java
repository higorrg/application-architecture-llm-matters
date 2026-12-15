package br.edu.biblioteca.adapter.out.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "membro")
class MembroEntity {
    @Id
    @GeneratedValue
    Long id;
    String nome;
    @Column(unique = true)
    String email;
}
