package br.edu.biblioteca.adapter.in.rest;

import br.edu.biblioteca.domain.exception.ConflitoException;
import br.edu.biblioteca.domain.exception.DadosInvalidosException;
import br.edu.biblioteca.domain.exception.ErroDeDominio;
import br.edu.biblioteca.domain.exception.RecursoNaoEncontradoException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

/** Traduz exceções de domínio para os códigos HTTP definidos na especificação. */
@Provider
public class ErroDeDominioMapper implements ExceptionMapper<ErroDeDominio> {

    @Override
    public Response toResponse(ErroDeDominio erro) {
        Response.Status status = switch (erro) {
            case RecursoNaoEncontradoException _ -> Response.Status.NOT_FOUND;
            case ConflitoException _ -> Response.Status.CONFLICT;
            case DadosInvalidosException _ -> Response.Status.BAD_REQUEST;
        };
        return resposta(status, erro.getMessage());
    }

    static Response resposta(Response.Status status, String mensagem) {
        return Response.status(status)
                .type(MediaType.APPLICATION_JSON)
                .entity(new ErroResponse(mensagem))
                .build();
    }
}
