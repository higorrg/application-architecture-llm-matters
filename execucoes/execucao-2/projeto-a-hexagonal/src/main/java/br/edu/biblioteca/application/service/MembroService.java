package br.edu.biblioteca.application.service;

import br.edu.biblioteca.application.port.in.DadosMembro;
import br.edu.biblioteca.application.port.in.GerenciarMembrosUseCase;
import br.edu.biblioteca.application.port.out.EmprestimoRepositorio;
import br.edu.biblioteca.application.port.out.MembroRepositorio;
import br.edu.biblioteca.domain.exception.ErroDeNegocio;
import br.edu.biblioteca.domain.model.Membro;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.util.List;

@ApplicationScoped
public class MembroService implements GerenciarMembrosUseCase {

    private final MembroRepositorio membros;
    private final EmprestimoRepositorio emprestimos;

    @Inject
    public MembroService(MembroRepositorio membros, EmprestimoRepositorio emprestimos) {
        this.membros = membros;
        this.emprestimos = emprestimos;
    }

    @Override
    @Transactional
    public Membro cadastrar(DadosMembro dados) {
        Membro novo = Membro.novo(dados.nome(), dados.email());
        verificarEmailDisponivel(novo.getEmail(), null);
        return membros.salvar(novo);
    }

    @Override
    public List<Membro> listar() {
        return membros.listar();
    }

    @Override
    public Membro buscar(Long id) {
        return buscarOuFalhar(id);
    }

    @Override
    @Transactional
    public Membro atualizar(Long id, DadosMembro dados) {
        Membro membro = buscarOuFalhar(id);
        verificarEmailDisponivel(dados.email(), id);
        membro.atualizar(dados.nome(), dados.email());
        return membros.salvar(membro);
    }

    @Override
    @Transactional
    public void excluir(Long id) {
        buscarOuFalhar(id);
        if (!emprestimos.buscarAtivosPorMembro(id).isEmpty()) {
            throw ErroDeNegocio.conflito("O membro possui empréstimo ativo e não pode ser excluído.");
        }
        membros.excluir(id);
    }

    private Membro buscarOuFalhar(Long id) {
        return membros.buscarPorId(id)
                .orElseThrow(() -> ErroDeNegocio.naoEncontrado("Membro " + id + " não encontrado."));
    }

    private void verificarEmailDisponivel(String email, Long idIgnorado) {
        if (membros.existeEmailEmOutroMembro(email, idIgnorado)) {
            throw ErroDeNegocio.conflito("Já existe um membro cadastrado com o e-mail " + email + ".");
        }
    }
}
