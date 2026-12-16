package br.edu.biblioteca.adaptador.saida.persistencia;

import br.edu.biblioteca.application.porta.saida.MembroRepositorio;
import br.edu.biblioteca.domain.membro.Membro;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class MembroRepositorioJpa implements MembroRepositorio {

    @Override
    public Membro salvar(Membro membro) {
        MembroEntity entidade = membro.getId() == null
                ? new MembroEntity()
                : MembroEntity.<MembroEntity>findByIdOptional(membro.getId()).orElseGet(MembroEntity::new);
        entidade.nome = membro.getNome();
        entidade.email = membro.getEmail();
        entidade.persist();
        return toDomain(entidade);
    }

    @Override
    public Optional<Membro> buscarPorId(Long id) {
        return MembroEntity.<MembroEntity>findByIdOptional(id).map(this::toDomain);
    }

    @Override
    public Optional<Membro> buscarPorEmail(String email) {
        return MembroEntity.<MembroEntity>find("email", email).firstResultOptional().map(this::toDomain);
    }

    @Override
    public List<Membro> listar() {
        return MembroEntity.<MembroEntity>list("order by id").stream().map(this::toDomain).toList();
    }

    @Override
    public void excluir(Long id) {
        MembroEntity.deleteById(id);
    }

    private Membro toDomain(MembroEntity e) {
        return Membro.reconstituir(e.id, e.nome, e.email);
    }
}
