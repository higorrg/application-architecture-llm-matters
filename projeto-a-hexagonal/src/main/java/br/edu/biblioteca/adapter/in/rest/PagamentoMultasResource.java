package br.edu.biblioteca.adapter.in.rest;

import br.edu.biblioteca.application.port.in.GerenciarEmprestimosUseCase;
import jakarta.inject.Inject;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

@Path("/membros/{id}/pagamento-multas")
@Produces(MediaType.APPLICATION_JSON)
public class PagamentoMultasResource {

    private final GerenciarEmprestimosUseCase emprestimos;

    @Inject
    public PagamentoMultasResource(GerenciarEmprestimosUseCase emprestimos) {
        this.emprestimos = emprestimos;
    }

    @POST
    public EmprestimoDto.PagamentoResposta pagar(@PathParam("id") Long membroId) {
        return new EmprestimoDto.PagamentoResposta(emprestimos.pagarMultas(membroId));
    }
}
