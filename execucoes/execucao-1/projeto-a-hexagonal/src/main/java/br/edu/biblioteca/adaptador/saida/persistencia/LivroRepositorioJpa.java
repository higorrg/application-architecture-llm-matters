package br.edu.biblioteca.adaptador.saida.persistencia;

import br.edu.biblioteca.application.porta.saida.LivroRepositorio;
import br.edu.biblioteca.domain.livro.Livro;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class LivroRepositorioJpa implements LivroRepositorio {

    @Override
    public Livro salvar(Livro livro) {
        LivroEntity entidade = livro.getId() == null
                ? new LivroEntity()
                : LivroEntity.<LivroEntity>findByIdOptional(livro.getId()).orElseGet(LivroEntity::new);
        entidade.titulo = livro.getTitulo();
        entidade.autor = livro.getAutor();
        entidade.isbn = livro.getIsbn();
        entidade.totalExemplares = livro.getTotalExemplares();
        entidade.exemplaresDisponiveis = livro.getExemplaresDisponiveis();
        entidade.persist();
        return toDomain(entidade);
    }

    @Override
    public Optional<Livro> buscarPorId(Long id) {
        return LivroEntity.<LivroEntity>findByIdOptional(id).map(this::toDomain);
    }

    @Override
    public Optional<Livro> buscarPorIsbn(String isbn) {
        return LivroEntity.<LivroEntity>find("isbn", isbn).firstResultOptional().map(this::toDomain);
    }

    @Override
    public List<Livro> listar() {
        return LivroEntity.<LivroEntity>list("order by id").stream().map(this::toDomain).toList();
    }

    @Override
    public void excluir(Long id) {
        LivroEntity.deleteById(id);
    }

    private Livro toDomain(LivroEntity e) {
        return Livro.reconstituir(e.id, e.titulo, e.autor, e.isbn,
                e.totalExemplares, e.exemplaresDisponiveis);
    }
}
