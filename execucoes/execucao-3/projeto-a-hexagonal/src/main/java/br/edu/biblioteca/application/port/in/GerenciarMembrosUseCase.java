package br.edu.biblioteca.application.port.in;

import br.edu.biblioteca.domain.model.Membro;

import java.util.List;

public interface GerenciarMembrosUseCase {

    Membro cadastrar(DadosMembro dados);

    List<Membro> listar();

    Membro buscar(Long id);

    Membro atualizar(Long id, DadosMembro dados);

    void excluir(Long id);

    record DadosMembro(String nome, String email) {
    }
}
