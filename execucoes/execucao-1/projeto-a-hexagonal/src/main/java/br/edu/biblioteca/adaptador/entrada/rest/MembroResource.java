package br.edu.biblioteca.adaptador.entrada.rest;

import br.edu.biblioteca.adaptador.entrada.rest.dto.MembroRequisicao;
import br.edu.biblioteca.adaptador.entrada.rest.dto.MembroResposta;
import br.edu.biblioteca.adaptador.entrada.rest.dto.PagamentoResposta;
import br.edu.biblioteca.application.porta.entrada.DadosMembro;
import br.edu.biblioteca.application.porta.entrada.GerenciarMembros;
import br.edu.biblioteca.application.porta.entrada.PagarMultas;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;

@Path("/membros")
@Produces(MediaType.APPLICATION_JSON)
public class MembroResource {

    private final GerenciarMembros membros;
    private final PagarMultas pagarMultas;

    @Inject
    public MembroResource(GerenciarMembros membros, PagarMultas pagarMultas) {
        this.membros = membros;
        this.pagarMultas = pagarMultas;
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    public Response criar(MembroRequisicao requisicao) {
        MembroResposta criado = MembroResposta.de(membros.criar(paraDados(requisicao)));
        return Response.status(Response.Status.CREATED).entity(criado).build();
    }

    @GET
    public List<MembroResposta> listar() {
        return membros.listar().stream().map(MembroResposta::de).toList();
    }

    @GET
    @Path("{id}")
    public MembroResposta buscar(@PathParam("id") Long id) {
        return MembroResposta.de(membros.buscar(id));
    }

    @PUT
    @Path("{id}")
    @Consumes(MediaType.APPLICATION_JSON)
    public MembroResposta atualizar(@PathParam("id") Long id, MembroRequisicao requisicao) {
        return MembroResposta.de(membros.atualizar(id, paraDados(requisicao)));
    }

    @DELETE
    @Path("{id}")
    public Response excluir(@PathParam("id") Long id) {
        membros.excluir(id);
        return Response.noContent().build();
    }

    @POST
    @Path("{id}/pagamento-multas")
    public PagamentoResposta pagarMultas(@PathParam("id") Long id) {
        return new PagamentoResposta(pagarMultas.pagarMultas(id));
    }

    private static DadosMembro paraDados(MembroRequisicao requisicao) {
        if (requisicao == null) {
            return new DadosMembro(null, null);
        }
        return new DadosMembro(requisicao.nome(), requisicao.email());
    }
}
