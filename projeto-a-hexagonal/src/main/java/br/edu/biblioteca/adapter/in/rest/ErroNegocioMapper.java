package br.edu.biblioteca.adapter.in.rest;

import br.edu.biblioteca.domain.ErroNegocio;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class ErroNegocioMapper implements ExceptionMapper<ErroNegocio> {

    @Override
    public Response toResponse(ErroNegocio erro) {
        return Response.status(statusPara(erro.getTipo()))
                .type(MediaType.APPLICATION_JSON)
                .entity(new ErroResponse(erro.getMessage()))
                .build();
    }

    private int statusPara(ErroNegocio.Tipo tipo) {
        return switch (tipo) {
            case INVALIDO -> 400;
            case NAO_ENCONTRADO -> 404;
            case CONFLITO -> 409;
        };
    }
}
