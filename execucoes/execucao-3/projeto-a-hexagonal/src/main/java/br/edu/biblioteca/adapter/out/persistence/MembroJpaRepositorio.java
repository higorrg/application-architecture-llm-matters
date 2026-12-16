package br.edu.biblioteca.adapter.out.persistence;

import br.edu.biblioteca.application.port.out.MembroRepositorio;
import br.edu.biblioteca.domain.model.Membro;
import io.quarkus.panache.common.Sort;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class MembroJpaRepositorio implements MembroRepositorio {

    @Override
    public Membro salvar(Membro membro) {
        MembroEntity entity = membro.getId() == null ? new MembroEntity() : MembroEntity.findById(membro.getId());
        entity.nome = membro.getNome();
        entity.email = membro.getEmail();
        entity.persist();
        return toDomain(entity);
    }

    @Override
    public Optional<Membro> buscarPorId(Long id) {
        return MembroEntity.<MembroEntity>findByIdOptional(id).map(MembroJpaRepositorio::toDomain);
    }

    @Override
    public List<Membro> listar() {
        return MembroEntity.<MembroEntity>listAll(Sort.by("id")).stream()
                .map(MembroJpaRepositorio::toDomain)
                .toList();
    }

    @Override
    public boolean existeEmailEmOutroMembro(String email, Long idIgnorado) {
        if (idIgnorado == null) {
            return MembroEntity.count("email", email) > 0;
        }
        return MembroEntity.count("email = ?1 and id <> ?2", email, idIgnorado) > 0;
    }

    @Override
    public void excluir(Long id) {
        MembroEntity.deleteById(id);
    }

    private static Membro toDomain(MembroEntity entity) {
        return Membro.reconstituir(entity.id, entity.nome, entity.email);
    }
}
