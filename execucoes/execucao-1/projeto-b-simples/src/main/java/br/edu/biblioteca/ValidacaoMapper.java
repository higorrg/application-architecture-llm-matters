package br.edu.biblioteca;

import jakarta.validation.ConstraintViolationException;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import jakarta.ws.rs.core.Response;

@Provider
public class ValidacaoMapper implements ExceptionMapper<ConstraintViolationException> {

    private final ErroMapper erro = new ErroMapper();

    @Override
    public Response toResponse(ConstraintViolationException ex) {
        return erro.toResponse(ex);
    }
}
