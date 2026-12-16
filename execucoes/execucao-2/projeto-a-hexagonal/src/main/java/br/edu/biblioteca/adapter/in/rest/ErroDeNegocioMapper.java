package br.edu.biblioteca.adapter.in.rest;

import br.edu.biblioteca.adapter.in.rest.dto.ErroResponse;
import br.edu.biblioteca.domain.exception.ErroDeNegocio;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class ErroDeNegocioMapper implements ExceptionMapper<ErroDeNegocio> {

    @Override
    public Response toResponse(ErroDeNegocio erro) {
        return Response.status(statusDe(erro.getCategoria()))
                .type(MediaType.APPLICATION_JSON)
                .entity(new ErroResponse(erro.getMessage()))
                .build();
    }

    private static Response.Status statusDe(ErroDeNegocio.Categoria categoria) {
        return switch (categoria) {
            case DADOS_INVALIDOS -> Response.Status.BAD_REQUEST;
            case NAO_ENCONTRADO -> Response.Status.NOT_FOUND;
            case CONFLITO -> Response.Status.CONFLICT;
        };
    }
}
