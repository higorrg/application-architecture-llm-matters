package br.edu.biblioteca.adaptador.entrada.rest;

import br.edu.biblioteca.adaptador.entrada.rest.dto.ErroResposta;
import br.edu.biblioteca.domain.excecao.ConflitoException;
import br.edu.biblioteca.domain.excecao.DadosInvalidosException;
import br.edu.biblioteca.domain.excecao.ErroDeDominio;
import br.edu.biblioteca.domain.excecao.RecursoNaoEncontradoException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class ErroDeDominioMapper implements ExceptionMapper<ErroDeDominio> {

    @Override
    public Response toResponse(ErroDeDominio erro) {
        return Response.status(statusDe(erro))
                .entity(new ErroResposta(erro.getMessage()))
                .build();
    }

    private static Response.Status statusDe(ErroDeDominio erro) {
        return switch (erro) {
            case DadosInvalidosException ignorada -> Response.Status.BAD_REQUEST;
            case RecursoNaoEncontradoException ignorada -> Response.Status.NOT_FOUND;
            case ConflitoException ignorada -> Response.Status.CONFLICT;
        };
    }
}
