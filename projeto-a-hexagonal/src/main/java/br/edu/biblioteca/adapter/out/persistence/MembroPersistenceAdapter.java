package br.edu.biblioteca.adapter.out.persistence;

import br.edu.biblioteca.application.port.out.MembroRepositorio;
import br.edu.biblioteca.domain.Membro;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class MembroPersistenceAdapter implements MembroRepositorio {

    private final EntityManager em;

    @Inject
    public MembroPersistenceAdapter(EntityManager em) {
        this.em = em;
    }

    @Override
    public Membro salvar(Membro membro) {
        MembroEntity entity = membro.getId() == null ? new MembroEntity() : em.find(MembroEntity.class, membro.getId());
        entity.nome = membro.getNome();
        entity.email = membro.getEmail();
        if (membro.getId() == null) {
            em.persist(entity);
        }
        return paraDominio(entity);
    }

    @Override
    public Optional<Membro> buscarPorId(Long id) {
        return Optional.ofNullable(em.find(MembroEntity.class, id)).map(this::paraDominio);
    }

    @Override
    public Optional<Membro> buscarPorEmail(String email) {
        return em.createQuery("select m from MembroEntity m where m.email = :email", MembroEntity.class)
                .setParameter("email", email)
                .getResultStream()
                .findFirst()
                .map(this::paraDominio);
    }

    @Override
    public List<Membro> listarTodos() {
        return em.createQuery("select m from MembroEntity m order by m.id", MembroEntity.class)
                .getResultList()
                .stream()
                .map(this::paraDominio)
                .toList();
    }

    @Override
    public void excluir(Long id) {
        MembroEntity entity = em.find(MembroEntity.class, id);
        if (entity != null) {
            em.remove(entity);
        }
    }

    private Membro paraDominio(MembroEntity e) {
        return Membro.reconstituir(e.id, e.nome, e.email);
    }
}
