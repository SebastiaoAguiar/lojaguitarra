package br.unitins.lojaguitarra.resource;

import org.jboss.logging.Logger;

import br.unitins.lojaguitarra.dto.GuitarraVitrineDTO;
import br.unitins.lojaguitarra.model.Usuario;
import br.unitins.lojaguitarra.service.ListaDesejoService;
import br.unitins.lojaguitarra.service.UsuarioAutenticadoService;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/lista-desejos")
@Produces(MediaType.APPLICATION_JSON)
@RolesAllowed("CLIENTE")
public class ListaDesejoResource {

    private static final Logger LOG = Logger.getLogger(ListaDesejoResource.class);

    @Inject
    ListaDesejoService service;

    @Inject
    UsuarioAutenticadoService usuarioAutenticadoService;

    @GET
    public Response listar() {
        Usuario usuario = usuarioAutenticadoService.obter();
        LOG.infof("Listando lista de desejos do usuario id=%d", usuario.getId());
        return Response.ok(service.listar(usuario.getId()).stream()
                .map(GuitarraVitrineDTO::fromEntity)
                .toList()).build();
    }

    @POST
    @Path("/{idGuitarra}")
    public Response adicionar(@PathParam("idGuitarra") Long idGuitarra) {
        Usuario usuario = usuarioAutenticadoService.obter();
        LOG.infof("Usuario id=%d adicionando guitarra id=%d na lista de desejos", usuario.getId(), idGuitarra);
        service.adicionar(usuario, idGuitarra);
        return Response.status(Response.Status.CREATED).build();
    }

    @DELETE
    @Path("/{idGuitarra}")
    public Response remover(@PathParam("idGuitarra") Long idGuitarra) {
        Usuario usuario = usuarioAutenticadoService.obter();
        LOG.infof("Usuario id=%d removendo guitarra id=%d da lista de desejos", usuario.getId(), idGuitarra);
        service.remover(usuario.getId(), idGuitarra);
        return Response.noContent().build();
    }
}
