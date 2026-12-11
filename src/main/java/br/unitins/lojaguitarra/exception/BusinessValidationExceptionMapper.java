package br.unitins.lojaguitarra.exception;

import org.jboss.logging.Logger;

import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class BusinessValidationExceptionMapper implements ExceptionMapper<BusinessValidationException> {

    private static final Logger LOG = Logger.getLogger(BusinessValidationExceptionMapper.class);

    private static final String TYPE = "/problems/validation-error";

    @Context
    UriInfo uriInfo;

    @Override
    public Response toResponse(BusinessValidationException exception) {
        LOG.warnf("Requisicao recusada (regra de negocio) em %s [%s]", uriInfo == null ? "?" : uriInfo.getPath(), exception.getClass().getSimpleName());
        return ProblemDetailFactory.build(
                exception.getStatus(),
                TYPE,
                "Erro de validacao",
                exception.getMessage(),
                uriInfo,
                exception.getViolations());
    }
}
