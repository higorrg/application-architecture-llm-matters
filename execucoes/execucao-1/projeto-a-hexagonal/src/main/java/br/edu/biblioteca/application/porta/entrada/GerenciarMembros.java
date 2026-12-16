package br.edu.biblioteca.application.porta.entrada;

import br.edu.biblioteca.domain.membro.Membro;

import java.util.List;

/** Porta de entrada: casos de uso de cadastro de membros. */
public interface GerenciarMembros {

    Membro criar(DadosMembro dados);

    List<Membro> listar();

    Membro buscar(Long id);

    Membro atualizar(Long id, DadosMembro dados);

    void excluir(Long id);
}
