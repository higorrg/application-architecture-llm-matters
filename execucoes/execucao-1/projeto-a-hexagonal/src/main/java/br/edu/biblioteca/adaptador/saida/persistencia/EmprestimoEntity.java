package br.edu.biblioteca.adaptador.saida.persistencia;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "emprestimo")
public class EmprestimoEntity extends PanacheEntity {

    public Long livroId;
    public Long membroId;
    public LocalDate dataEmprestimo;
    public LocalDate dataPrevistaDevolucao;
    public LocalDate dataDevolucao;
    public BigDecimal multa;
    public boolean multaPaga;
}
