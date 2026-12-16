package br.edu.biblioteca.adapter.out.persistence;

import br.edu.biblioteca.application.port.out.MembroRepositorio;
import br.edu.biblioteca.domain.exception.ErroDeNegocio;
import br.edu.biblioteca.domain.model.Membro;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class MembroRepositorioJpa implements MembroRepositorio {

    private final MembroPanacheRepository panache;

    @Inject
    public MembroRepositorioJpa(MembroPanacheRepository panache) {
        this.panache = panache;
    }

    @Override
    public Membro salvar(Membro membro) {
        boolean novo = membro.getId() == null;
        MembroEntity entity = novo
                ? new MembroEntity()
                : panache.findByIdOptional(membro.getId())
                        .orElseThrow(() -> ErroDeNegocio.naoEncontrado("Membro " + membro.getId() + " não encontrado."));
        entity.setNome(membro.getNome());
        entity.setEmail(membro.getEmail());
        if (novo) {
            panache.persist(entity);
        }
        return toDomain(entity);
    }

    @Override
    public Optional<Membro> buscarPorId(Long id) {
        return panache.findByIdOptional(id).map(MembroRepositorioJpa::toDomain);
    }

    @Override
    public List<Membro> listar() {
        return panache.listAll().stream().map(MembroRepositorioJpa::toDomain).toList();
    }

    @Override
    public boolean existeEmailEmOutroMembro(String email, Long idIgnorado) {
        long quantidade = idIgnorado == null
                ? panache.count("email = ?1", email)
                : panache.count("email = ?1 and id <> ?2", email, idIgnorado);
        return quantidade > 0;
    }

    @Override
    public void excluir(Long id) {
        panache.deleteById(id);
    }

    private static Membro toDomain(MembroEntity e) {
        return Membro.reconstituir(e.getId(), e.getNome(), e.getEmail());
    }
}
