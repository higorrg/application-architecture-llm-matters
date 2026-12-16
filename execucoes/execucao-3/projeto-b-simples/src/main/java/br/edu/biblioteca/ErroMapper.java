package br.edu.biblioteca;

import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import java.util.Map;

@Provider
public class ErroMapper implements ExceptionMapper<Erro> {
    @Override
    public Response toResponse(Erro e) {
        return Response.status(e.status).type(MediaType.APPLICATION_JSON)
                .entity(Map.of("mensagem", e.getMessage())).build();
    }
}
