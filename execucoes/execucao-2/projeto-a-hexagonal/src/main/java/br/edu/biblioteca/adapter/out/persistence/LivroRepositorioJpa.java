package br.edu.biblioteca.adapter.out.persistence;

import br.edu.biblioteca.application.port.out.LivroRepositorio;
import br.edu.biblioteca.domain.exception.ErroDeNegocio;
import br.edu.biblioteca.domain.model.Livro;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class LivroRepositorioJpa implements LivroRepositorio {

    private final LivroPanacheRepository panache;

    @Inject
    public LivroRepositorioJpa(LivroPanacheRepository panache) {
        this.panache = panache;
    }

    @Override
    public Livro salvar(Livro livro) {
        boolean novo = livro.getId() == null;
        LivroEntity entity = novo
                ? new LivroEntity()
                : panache.findByIdOptional(livro.getId())
                        .orElseThrow(() -> ErroDeNegocio.naoEncontrado("Livro " + livro.getId() + " não encontrado."));
        entity.setTitulo(livro.getTitulo());
        entity.setAutor(livro.getAutor());
        entity.setIsbn(livro.getIsbn());
        entity.setTotalExemplares(livro.getTotalExemplares());
        entity.setExemplaresDisponiveis(livro.getExemplaresDisponiveis());
        if (novo) {
            panache.persist(entity);
        }
        return toDomain(entity);
    }

    @Override
    public Optional<Livro> buscarPorId(Long id) {
        return panache.findByIdOptional(id).map(LivroRepositorioJpa::toDomain);
    }

    @Override
    public List<Livro> listar() {
        return panache.listAll().stream().map(LivroRepositorioJpa::toDomain).toList();
    }

    @Override
    public boolean existeIsbnEmOutroLivro(String isbn, Long idIgnorado) {
        long quantidade = idIgnorado == null
                ? panache.count("isbn = ?1", isbn)
                : panache.count("isbn = ?1 and id <> ?2", isbn, idIgnorado);
        return quantidade > 0;
    }

    @Override
    public void excluir(Long id) {
        panache.deleteById(id);
    }

    private static Livro toDomain(LivroEntity e) {
        return Livro.reconstituir(e.getId(), e.getTitulo(), e.getAutor(), e.getIsbn(),
                e.getTotalExemplares(), e.getExemplaresDisponiveis());
    }
}
