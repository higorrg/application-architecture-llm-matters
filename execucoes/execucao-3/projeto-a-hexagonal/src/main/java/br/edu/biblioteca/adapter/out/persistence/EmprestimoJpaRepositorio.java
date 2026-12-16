package br.edu.biblioteca.adapter.out.persistence;

import br.edu.biblioteca.application.port.out.EmprestimoRepositorio;
import br.edu.biblioteca.domain.model.Emprestimo;
import io.quarkus.panache.common.Sort;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class EmprestimoJpaRepositorio implements EmprestimoRepositorio {

    @Override
    public Emprestimo salvar(Emprestimo emprestimo) {
        EmprestimoEntity entity = emprestimo.getId() == null
                ? new EmprestimoEntity()
                : EmprestimoEntity.findById(emprestimo.getId());
        entity.livroId = emprestimo.getLivroId();
        entity.membroId = emprestimo.getMembroId();
        entity.dataEmprestimo = emprestimo.getDataEmprestimo();
        entity.dataPrevistaDevolucao = emprestimo.getDataPrevistaDevolucao();
        entity.dataDevolucao = emprestimo.getDataDevolucao();
        entity.multa = emprestimo.getMulta();
        entity.multaPaga = emprestimo.isMultaPaga();
        entity.persist();
        return toDomain(entity);
    }

    @Override
    public Optional<Emprestimo> buscarPorId(Long id) {
        return EmprestimoEntity.<EmprestimoEntity>findByIdOptional(id).map(EmprestimoJpaRepositorio::toDomain);
    }

    @Override
    public List<Emprestimo> listar() {
        return EmprestimoEntity.<EmprestimoEntity>listAll(Sort.by("id")).stream()
                .map(EmprestimoJpaRepositorio::toDomain)
                .toList();
    }

    @Override
    public List<Emprestimo> listarPorLivro(Long livroId) {
        List<EmprestimoEntity> entidades = EmprestimoEntity.list("livroId", Sort.by("id"), livroId);
        return entidades.stream().map(EmprestimoJpaRepositorio::toDomain).toList();
    }

    @Override
    public List<Emprestimo> listarPorMembro(Long membroId) {
        List<EmprestimoEntity> entidades = EmprestimoEntity.list("membroId", Sort.by("id"), membroId);
        return entidades.stream().map(EmprestimoJpaRepositorio::toDomain).toList();
    }

    private static Emprestimo toDomain(EmprestimoEntity entity) {
        return Emprestimo.reconstituir(entity.id, entity.livroId, entity.membroId, entity.dataEmprestimo,
                entity.dataPrevistaDevolucao, entity.dataDevolucao, entity.multa, entity.multaPaga);
    }
}
