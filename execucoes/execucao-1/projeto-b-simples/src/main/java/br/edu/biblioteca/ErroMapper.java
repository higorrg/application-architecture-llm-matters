package br.edu.biblioteca;

import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import jakarta.validation.ConstraintViolationException;
import java.util.Map;
import java.util.stream.Collectors;

@Provider
public class ErroMapper implements ExceptionMapper<Exception> {

    @Override
    public Response toResponse(Exception ex) {
        int status;
        String msg;
        if (ex instanceof ErroNegocio e) {
            status = e.status;
            msg = e.getMessage();
        } else if (ex instanceof ConstraintViolationException cve) {
            status = 400;
            msg = cve.getConstraintViolations().stream()
                    .map(v -> v.getPropertyPath() + " " + v.getMessage())
                    .collect(Collectors.joining("; "));
        } else if (ex instanceof jakarta.ws.rs.WebApplicationException w) {
            status = w.getResponse().getStatus();
            msg = w.getMessage();
        } else {
            status = 500;
            msg = String.valueOf(ex.getMessage());
        }
        return Response.status(status)
                .type(MediaType.APPLICATION_JSON)
                .entity(Map.of("mensagem", String.valueOf(msg)))
                .build();
    }
}
