package br.edu.biblioteca.adapter.out.persistence;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "emprestimo")
class EmprestimoEntity {
    @Id
    @GeneratedValue
    Long id;
    Long livroId;
    Long membroId;
    LocalDate dataEmprestimo;
    LocalDate dataPrevistaDevolucao;
    LocalDate dataDevolucao;
    BigDecimal multa;
    boolean multaPaga;
}
