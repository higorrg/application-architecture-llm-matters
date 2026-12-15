package br.edu.biblioteca.application.port.in;

import br.edu.biblioteca.domain.Membro;
import java.util.List;

public interface GerenciarMembrosUseCase {
    Membro criar(DadosMembro dados);
    List<Membro> listar();
    Membro buscar(Long id);
    Membro atualizar(Long id, DadosMembro dados);
    void excluir(Long id);
}
