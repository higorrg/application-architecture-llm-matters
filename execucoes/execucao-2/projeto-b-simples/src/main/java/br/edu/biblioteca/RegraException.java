package br.edu.biblioteca;

import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

import java.util.Map;

public class RegraException extends RuntimeException {
    public final int status;

    public RegraException(int status, String mensagem) {
        super(mensagem);
        this.status = status;
    }

    @Provider
    public static class Mapper implements ExceptionMapper<RegraException> {
        @Override
        public Response toResponse(RegraException e) {
            return Response.status(e.status)
                    .type(MediaType.APPLICATION_JSON)
                    .entity(Map.of("mensagem", e.getMessage()))
                    .build();
        }
    }
}
