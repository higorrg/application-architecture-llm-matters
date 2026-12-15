package br.edu.biblioteca.application.port.out;

import br.edu.biblioteca.domain.Membro;
import java.util.List;
import java.util.Optional;

public interface MembroRepositorio {
    Membro salvar(Membro membro);
    Optional<Membro> buscarPorId(Long id);
    Optional<Membro> buscarPorEmail(String email);
    List<Membro> listarTodos();
    void excluir(Long id);
}
