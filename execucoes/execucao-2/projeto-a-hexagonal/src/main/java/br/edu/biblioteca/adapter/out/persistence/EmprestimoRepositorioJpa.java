package br.edu.biblioteca.adapter.out.persistence;

import br.edu.biblioteca.application.port.out.EmprestimoRepositorio;
import br.edu.biblioteca.domain.exception.ErroDeNegocio;
import br.edu.biblioteca.domain.model.Emprestimo;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class EmprestimoRepositorioJpa implements EmprestimoRepositorio {

    private final EmprestimoPanacheRepository panache;

    @Inject
    public EmprestimoRepositorioJpa(EmprestimoPanacheRepository panache) {
        this.panache = panache;
    }

    @Override
    public Emprestimo salvar(Emprestimo emprestimo) {
        boolean novo = emprestimo.getId() == null;
        EmprestimoEntity entity = novo
                ? new EmprestimoEntity()
                : panache.findByIdOptional(emprestimo.getId())
                        .orElseThrow(() -> ErroDeNegocio.naoEncontrado(
                                "Empréstimo " + emprestimo.getId() + " não encontrado."));
        entity.setLivroId(emprestimo.getLivroId());
        entity.setMembroId(emprestimo.getMembroId());
        entity.setDataEmprestimo(emprestimo.getDataEmprestimo());
        entity.setDataPrevistaDevolucao(emprestimo.getDataPrevistaDevolucao());
        entity.setDataDevolucao(emprestimo.getDataDevolucao());
        entity.setMulta(emprestimo.getMulta());
        entity.setMultaPaga(emprestimo.isMultaPaga());
        if (novo) {
            panache.persist(entity);
        }
        return toDomain(entity);
    }

    @Override
    public Optional<Emprestimo> buscarPorId(Long id) {
        return panache.findByIdOptional(id).map(EmprestimoRepositorioJpa::toDomain);
    }

    @Override
    public List<Emprestimo> listar() {
        return panache.listAll().stream().map(EmprestimoRepositorioJpa::toDomain).toList();
    }

    @Override
    public List<Emprestimo> buscarAtivosPorMembro(Long membroId) {
        return panache.list("membroId = ?1 and dataDevolucao is null", membroId)
                .stream().map(EmprestimoRepositorioJpa::toDomain).toList();
    }

    @Override
    public List<Emprestimo> buscarPorMembro(Long membroId) {
        return panache.list("membroId = ?1", membroId)
                .stream().map(EmprestimoRepositorioJpa::toDomain).toList();
    }

    @Override
    public long contarAtivosPorLivro(Long livroId) {
        return panache.count("livroId = ?1 and dataDevolucao is null", livroId);
    }

    private static Emprestimo toDomain(EmprestimoEntity e) {
        return Emprestimo.reconstituir(e.getId(), e.getLivroId(), e.getMembroId(), e.getDataEmprestimo(),
                e.getDataPrevistaDevolucao(), e.getDataDevolucao(), e.getMulta(), e.isMultaPaga());
    }
}
