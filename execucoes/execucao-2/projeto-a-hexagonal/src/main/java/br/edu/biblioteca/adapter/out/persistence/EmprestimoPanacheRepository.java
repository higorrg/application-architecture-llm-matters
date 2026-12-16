package br.edu.biblioteca.adapter.out.persistence;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class EmprestimoPanacheRepository implements PanacheRepository<EmprestimoEntity> {
}
