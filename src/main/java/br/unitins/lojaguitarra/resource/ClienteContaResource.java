package br.unitins.lojaguitarra.resource;

import br.unitins.lojaguitarra.dto.EnderecoResponseDTO;
import br.unitins.lojaguitarra.model.Cliente;
import br.unitins.lojaguitarra.model.Usuario;
import br.unitins.lojaguitarra.service.UsuarioAutenticadoService;
import org.jboss.logging.Logger;

import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.ws.rs.ForbiddenException;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/clientes/me")
@Produces(MediaType.APPLICATION_JSON)
@RolesAllowed("CLIENTE")
public class ClienteContaResource {

    private static final Logger LOG = Logger.getLogger(ClienteContaResource.class);

    @Inject
    UsuarioAutenticadoService usuarioAutenticadoService;

    @GET
    @Path("/enderecos")
    public Response listarEnderecos() {
        Usuario usuario = usuarioAutenticadoService.obter();
        LOG.infof("Listando enderecos do cliente do usuario id=%d", usuario.getId());
        if (!(usuario.getPessoa() instanceof Cliente cliente)) {
            LOG.warnf("Usuario id=%d sem perfil de cliente tentou listar enderecos", usuario.getId());
            throw new ForbiddenException("O usuario autenticado nao e um cliente.");
        }
        return Response.ok(cliente.getEnderecos().stream()
                .map(EnderecoResponseDTO::fromEntity)
                .toList()).build();
    }
}
