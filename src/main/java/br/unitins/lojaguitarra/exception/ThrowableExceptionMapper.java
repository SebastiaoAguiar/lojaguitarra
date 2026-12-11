package br.unitins.lojaguitarra.exception;

import org.jboss.logging.Logger;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class ThrowableExceptionMapper implements ExceptionMapper<Throwable> {

    private static final Logger LOG = Logger.getLogger(ThrowableExceptionMapper.class);

    @Context
    UriInfo uriInfo;

    @Override
    public Response toResponse(Throwable exception) {
        String path = uriInfo == null ? "?" : uriInfo.getPath();

        if (exception instanceof WebApplicationException web) {
            Response response = web.getResponse();
            if (response.getStatus() >= 500) {
                LOG.errorf(exception, "Erro HTTP %d em %s", response.getStatus(), path);
            } else {
                LOG.warnf("Requisicao recusada (HTTP %d) em %s [%s]", response.getStatus(), path,
                        exception.getClass().getSimpleName());
            }
            return response;
        }

        LOG.errorf(exception, "Erro inesperado em %s", path);
        return ProblemDetailFactory.build(
                Response.Status.INTERNAL_SERVER_ERROR,
                "/problems/internal-error",
                "Erro interno",
                "Ocorreu um erro inesperado. Tente novamente mais tarde.",
                uriInfo);
    }
}
