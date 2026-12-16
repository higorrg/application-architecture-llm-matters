package br.edu.biblioteca.adapter.out.persistence;

import br.edu.biblioteca.application.port.out.LivroRepositorio;
import br.edu.biblioteca.domain.model.Livro;
import io.quarkus.panache.common.Sort;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class LivroJpaRepositorio implements LivroRepositorio {

    @Override
    public Livro salvar(Livro livro) {
        LivroEntity entity = livro.getId() == null ? new LivroEntity() : LivroEntity.findById(livro.getId());
        entity.titulo = livro.getTitulo();
        entity.autor = livro.getAutor();
        entity.isbn = livro.getIsbn();
        entity.totalExemplares = livro.getTotalExemplares();
        entity.exemplaresDisponiveis = livro.getExemplaresDisponiveis();
        entity.persist();
        return toDomain(entity);
    }

    @Override
    public Optional<Livro> buscarPorId(Long id) {
        return LivroEntity.<LivroEntity>findByIdOptional(id).map(LivroJpaRepositorio::toDomain);
    }

    @Override
    public List<Livro> listar() {
        return LivroEntity.<LivroEntity>listAll(Sort.by("id")).stream()
                .map(LivroJpaRepositorio::toDomain)
                .toList();
    }

    @Override
    public boolean existeIsbnEmOutroLivro(String isbn, Long idIgnorado) {
        if (idIgnorado == null) {
            return LivroEntity.count("isbn", isbn) > 0;
        }
        return LivroEntity.count("isbn = ?1 and id <> ?2", isbn, idIgnorado) > 0;
    }

    @Override
    public void excluir(Long id) {
        LivroEntity.deleteById(id);
    }

    private static Livro toDomain(LivroEntity entity) {
        return Livro.reconstituir(entity.id, entity.titulo, entity.autor, entity.isbn,
                entity.totalExemplares, entity.exemplaresDisponiveis);
    }
}
