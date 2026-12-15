package br.edu.biblioteca.adapter.out.persistence;

import br.edu.biblioteca.application.port.out.LivroRepositorio;
import br.edu.biblioteca.domain.Livro;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class LivroPersistenceAdapter implements LivroRepositorio {

    private final EntityManager em;

    @Inject
    public LivroPersistenceAdapter(EntityManager em) {
        this.em = em;
    }

    @Override
    public Livro salvar(Livro livro) {
        LivroEntity entity = livro.getId() == null ? new LivroEntity() : em.find(LivroEntity.class, livro.getId());
        entity.titulo = livro.getTitulo();
        entity.autor = livro.getAutor();
        entity.isbn = livro.getIsbn();
        entity.totalExemplares = livro.getTotalExemplares();
        entity.exemplaresDisponiveis = livro.getExemplaresDisponiveis();
        if (livro.getId() == null) {
            em.persist(entity);
        }
        return paraDominio(entity);
    }

    @Override
    public Optional<Livro> buscarPorId(Long id) {
        return Optional.ofNullable(em.find(LivroEntity.class, id)).map(this::paraDominio);
    }

    @Override
    public Optional<Livro> buscarPorIsbn(String isbn) {
        return em.createQuery("select l from LivroEntity l where l.isbn = :isbn", LivroEntity.class)
                .setParameter("isbn", isbn)
                .getResultStream()
                .findFirst()
                .map(this::paraDominio);
    }

    @Override
    public List<Livro> listarTodos() {
        return em.createQuery("select l from LivroEntity l order by l.id", LivroEntity.class)
                .getResultList()
                .stream()
                .map(this::paraDominio)
                .toList();
    }

    @Override
    public void excluir(Long id) {
        LivroEntity entity = em.find(LivroEntity.class, id);
        if (entity != null) {
            em.remove(entity);
        }
    }

    private Livro paraDominio(LivroEntity e) {
        return Livro.reconstituir(e.id, e.titulo, e.autor, e.isbn, e.totalExemplares, e.exemplaresDisponiveis);
    }
}
