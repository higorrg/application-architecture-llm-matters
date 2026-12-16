package br.edu.biblioteca;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.Entity;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
public class Emprestimo extends PanacheEntity {
    public Long livroId;
    public Long membroId;
    public LocalDate dataEmprestimo;
    public LocalDate dataPrevistaDevolucao;
    public LocalDate dataDevolucao;
    public BigDecimal multa;
    public boolean multaPaga;
}
