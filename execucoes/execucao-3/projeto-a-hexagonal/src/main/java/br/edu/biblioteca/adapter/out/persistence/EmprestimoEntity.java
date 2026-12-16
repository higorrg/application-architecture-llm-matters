package br.edu.biblioteca.adapter.out.persistence;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "emprestimos")
public class EmprestimoEntity extends PanacheEntity {

    @Column(nullable = false)
    public Long livroId;

    @Column(nullable = false)
    public Long membroId;

    @Column(nullable = false)
    public LocalDate dataEmprestimo;

    @Column(nullable = false)
    public LocalDate dataPrevistaDevolucao;

    public LocalDate dataDevolucao;

    @Column(precision = 10, scale = 2)
    public BigDecimal multa;

    @Column(nullable = false)
    public boolean multaPaga;
}
