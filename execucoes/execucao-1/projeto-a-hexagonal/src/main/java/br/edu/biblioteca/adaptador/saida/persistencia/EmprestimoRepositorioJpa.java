package br.edu.biblioteca.adaptador.saida.persistencia;

import br.edu.biblioteca.application.porta.saida.EmprestimoRepositorio;
import br.edu.biblioteca.domain.emprestimo.Emprestimo;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class EmprestimoRepositorioJpa implements EmprestimoRepositorio {

    @Override
    public Emprestimo salvar(Emprestimo emprestimo) {
        EmprestimoEntity entidade = emprestimo.getId() == null
                ? new EmprestimoEntity()
                : EmprestimoEntity.<EmprestimoEntity>findByIdOptional(emprestimo.getId())
                        .orElseGet(EmprestimoEntity::new);
        entidade.livroId = emprestimo.getLivroId();
        entidade.membroId = emprestimo.getMembroId();
        entidade.dataEmprestimo = emprestimo.getDataEmprestimo();
        entidade.dataPrevistaDevolucao = emprestimo.getDataPrevistaDevolucao();
        entidade.dataDevolucao = emprestimo.getDataDevolucao();
        entidade.multa = emprestimo.getMulta();
        entidade.multaPaga = emprestimo.isMultaPaga();
        entidade.persist();
        return toDomain(entidade);
    }

    @Override
    public Optional<Emprestimo> buscarPorId(Long id) {
        return EmprestimoEntity.<EmprestimoEntity>findByIdOptional(id).map(this::toDomain);
    }

    @Override
    public List<Emprestimo> listar() {
        return EmprestimoEntity.<EmprestimoEntity>list("order by id").stream().map(this::toDomain).toList();
    }

    @Override
    public List<Emprestimo> listarPorMembro(Long membroId) {
        return EmprestimoEntity.<EmprestimoEntity>list("membroId = ?1 order by id", membroId)
                .stream().map(this::toDomain).toList();
    }

    @Override
    public long contarAtivosPorLivro(Long livroId) {
        return EmprestimoEntity.count("livroId = ?1 and dataDevolucao is null", livroId);
    }

    @Override
    public long contarAtivosPorMembro(Long membroId) {
        return EmprestimoEntity.count("membroId = ?1 and dataDevolucao is null", membroId);
    }

    private Emprestimo toDomain(EmprestimoEntity e) {
        return Emprestimo.reconstituir(e.id, e.livroId, e.membroId, e.dataEmprestimo,
                e.dataPrevistaDevolucao, e.dataDevolucao, e.multa, e.multaPaga);
    }
}
