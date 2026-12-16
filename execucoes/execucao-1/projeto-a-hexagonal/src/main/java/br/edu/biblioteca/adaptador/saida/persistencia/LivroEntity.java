package br.edu.biblioteca.adaptador.saida.persistencia;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "livro")
public class LivroEntity extends PanacheEntity {

    public String titulo;
    public String autor;

    @Column(nullable = false, unique = true)
    public String isbn;

    public int totalExemplares;
    public int exemplaresDisponiveis;
}
