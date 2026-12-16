package br.edu.biblioteca.adapter.in.rest;

import br.edu.biblioteca.application.port.in.PagarMultasUseCase;
import jakarta.inject.Inject;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.math.BigDecimal;

@Path("/membros/{id}/pagamento-multas")
@Produces(MediaType.APPLICATION_JSON)
public class PagamentoMultasResource {

    private final PagarMultasUseCase pagamentos;

    @Inject
    public PagamentoMultasResource(PagarMultasUseCase pagamentos) {
        this.pagamentos = pagamentos;
    }

    @POST
    public Response pagar(@PathParam("id") Long membroId) {
        BigDecimal totalPago = pagamentos.pagarMultas(membroId);
        return Response.ok(new PagamentoResposta(totalPago)).build();
    }

    public record PagamentoResposta(BigDecimal totalPago) {
    }
}
