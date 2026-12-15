package br.edu.biblioteca.adapter.out.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "livro")
class LivroEntity {
    @Id
    @GeneratedValue
    Long id;
    String titulo;
    String autor;
    @Column(unique = true)
    String isbn;
    int totalExemplares;
    int exemplaresDisponiveis;
}
