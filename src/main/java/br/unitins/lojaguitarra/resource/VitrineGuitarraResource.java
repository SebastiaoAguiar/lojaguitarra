package br.unitins.lojaguitarra.resource;

import org.jboss.logging.Logger;

import br.unitins.lojaguitarra.dto.GuitarraVitrineDTO;
import br.unitins.lojaguitarra.dto.GuitarraVitrineDetalheDTO;
import br.unitins.lojaguitarra.service.GuitarraService;
import jakarta.annotation.security.PermitAll;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/vitrine/guitarras")
@Produces(MediaType.APPLICATION_JSON)
@PermitAll
public class VitrineGuitarraResource {

    private static final Logger LOG = Logger.getLogger(VitrineGuitarraResource.class);

    @Inject
    GuitarraService service;

    @GET
    public Response buscar(@QueryParam("nome") String nome,
            @QueryParam("marca") String marca,
            @QueryParam("tipo") String tipo,
            @QueryParam("precoMin") Double precoMin,
            @QueryParam("precoMax") Double precoMax) {
        LOG.infof("Busca na vitrine: nome=%s marca=%s tipo=%s precoMin=%s precoMax=%s",
                nome, marca, tipo, precoMin, precoMax);
        var resultado = service.buscarParaVitrine(nome, marca, tipo, precoMin, precoMax).stream()
                .map(GuitarraVitrineDTO::fromEntity)
                .toList();
        LOG.debugf("Busca na vitrine retornou %d guitarras", resultado.size());
        return Response.ok(resultado).build();
    }

    @GET
    @Path("/{id}")
    public Response buscarPorId(@PathParam("id") Long id) {
        LOG.infof("Detalhe da guitarra na vitrine: id=%d", id);
        return Response.ok(GuitarraVitrineDetalheDTO.fromEntity(service.findById(id))).build();
    }
}
