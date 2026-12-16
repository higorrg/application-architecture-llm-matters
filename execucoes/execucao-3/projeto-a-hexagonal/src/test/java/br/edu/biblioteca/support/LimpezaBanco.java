package br.edu.biblioteca.support;

import br.edu.biblioteca.adapter.out.persistence.EmprestimoEntity;
import br.edu.biblioteca.adapter.out.persistence.LivroEntity;
import br.edu.biblioteca.adapter.out.persistence.MembroEntity;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

@ApplicationScoped
public class LimpezaBanco {

    @Transactional
    public void limpar() {
        EmprestimoEntity.deleteAll();
        LivroEntity.deleteAll();
        MembroEntity.deleteAll();
    }
}
