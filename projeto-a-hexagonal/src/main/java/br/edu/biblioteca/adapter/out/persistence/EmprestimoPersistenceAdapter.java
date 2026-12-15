package br.edu.biblioteca.adapter.out.persistence;

import br.edu.biblioteca.application.port.out.EmprestimoRepositorio;
import br.edu.biblioteca.domain.Emprestimo;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class EmprestimoPersistenceAdapter implements EmprestimoRepositorio {

    private final EntityManager em;

    @Inject
    public EmprestimoPersistenceAdapter(EntityManager em) {
        this.em = em;
    }

    @Override
    public Emprestimo salvar(Emprestimo emprestimo) {
        EmprestimoEntity entity = emprestimo.getId() == null
                ? new EmprestimoEntity()
                : em.find(EmprestimoEntity.class, emprestimo.getId());
        entity.livroId = emprestimo.getLivroId();
        entity.membroId = emprestimo.getMembroId();
        entity.dataEmprestimo = emprestimo.getDataEmprestimo();
        entity.dataPrevistaDevolucao = emprestimo.getDataPrevistaDevolucao();
        entity.dataDevolucao = emprestimo.getDataDevolucao();
        entity.multa = emprestimo.getMulta();
        entity.multaPaga = emprestimo.isMultaPaga();
        if (emprestimo.getId() == null) {
            em.persist(entity);
        }
        return paraDominio(entity);
    }

    @Override
    public Optional<Emprestimo> buscarPorId(Long id) {
        return Optional.ofNullable(em.find(EmprestimoEntity.class, id)).map(this::paraDominio);
    }

    @Override
    public List<Emprestimo> listarTodos() {
        return em.createQuery("select e from EmprestimoEntity e order by e.id", EmprestimoEntity.class)
                .getResultList()
                .stream()
                .map(this::paraDominio)
                .toList();
    }

    @Override
    public List<Emprestimo> listarAtivosPorMembro(Long membroId) {
        return em.createQuery(
                        "select e from EmprestimoEntity e where e.membroId = :membroId and e.dataDevolucao is null",
                        EmprestimoEntity.class)
                .setParameter("membroId", membroId)
                .getResultList()
                .stream()
                .map(this::paraDominio)
                .toList();
    }

    @Override
    public List<Emprestimo> listarComMultaPendentePorMembro(Long membroId) {
        return em.createQuery(
                        "select e from EmprestimoEntity e where e.membroId = :membroId and e.multa > 0 and e.multaPaga = false",
                        EmprestimoEntity.class)
                .setParameter("membroId", membroId)
                .getResultList()
                .stream()
                .map(this::paraDominio)
                .toList();
    }

    @Override
    public long contarAtivosPorLivro(Long livroId) {
        return em.createQuery(
                        "select count(e) from EmprestimoEntity e where e.livroId = :livroId and e.dataDevolucao is null",
                        Long.class)
                .setParameter("livroId", livroId)
                .getSingleResult();
    }

    private Emprestimo paraDominio(EmprestimoEntity e) {
        return Emprestimo.reconstituir(e.id, e.livroId, e.membroId, e.dataEmprestimo,
                e.dataPrevistaDevolucao, e.dataDevolucao, e.multa, e.multaPaga);
    }
}
