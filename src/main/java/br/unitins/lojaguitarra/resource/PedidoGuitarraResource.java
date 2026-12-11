package br.unitins.lojaguitarra.resource;

import org.jboss.logging.Logger;

import br.unitins.lojaguitarra.dto.CriarPedidoGuitarraDTO;
import br.unitins.lojaguitarra.dto.PedidoGuitarraResponseDTO;
import br.unitins.lojaguitarra.model.PedidoGuitarra;
import br.unitins.lojaguitarra.model.Usuario;
import br.unitins.lojaguitarra.service.PedidoGuitarraService;
import br.unitins.lojaguitarra.service.UsuarioAutenticadoService;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/pedidos-guitarra")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@RolesAllowed("CLIENTE")
public class PedidoGuitarraResource {

    private static final Logger LOG = Logger.getLogger(PedidoGuitarraResource.class);

    @Inject
    PedidoGuitarraService service;

    @Inject
    UsuarioAutenticadoService usuarioAutenticadoService;

    @POST
    public Response comprar(@Valid CriarPedidoGuitarraDTO dto) {
        Usuario usuario = usuarioAutenticadoService.obter();
        LOG.infof("Usuario id=%d criando pedido de guitarra com %d item(ns)", usuario.getId(), dto.itens().size());
        PedidoGuitarra pedido = service.criar(usuario, dto);
        LOG.infof("Pedido de guitarra id=%d criado para o usuario id=%d (total=%.2f)",
                pedido.getId(), usuario.getId(), pedido.getTotal());
        return Response.status(Response.Status.CREATED).entity(PedidoGuitarraResponseDTO.fromEntity(pedido)).build();
    }

    @GET
    @Path("/me")
    public Response historico() {
        Usuario usuario = usuarioAutenticadoService.obter();
        LOG.infof("Historico de pedidos de guitarra do usuario id=%d", usuario.getId());
        return Response.ok(service.listarDoUsuario(usuario.getId()).stream()
                .map(PedidoGuitarraResponseDTO::fromEntity)
                .toList()).build();
    }

    @GET
    @Path("/{id}")
    public Response buscarPorId(@PathParam("id") Long id) {
        Usuario usuario = usuarioAutenticadoService.obter();
        LOG.infof("Usuario id=%d consultando pedido de guitarra id=%d", usuario.getId(), id);
        return Response.ok(PedidoGuitarraResponseDTO.fromEntity(service.buscarDoUsuario(id, usuario.getId()))).build();
    }
}
