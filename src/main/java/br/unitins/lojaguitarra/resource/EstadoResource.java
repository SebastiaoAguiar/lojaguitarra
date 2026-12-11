package br.unitins.lojaguitarra.resource;

import br.unitins.lojaguitarra.dto.EstadoDTO;
import br.unitins.lojaguitarra.dto.EstadoResponseDTO;
import br.unitins.lojaguitarra.model.Estado;
import br.unitins.lojaguitarra.model.Regiao;
import br.unitins.lojaguitarra.service.EstadoService;
import jakarta.annotation.security.RolesAllowed;
import org.jboss.logging.Logger;

import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@RolesAllowed("ADM")
@Path("/estados")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class EstadoResource {

    private static final Logger LOG = Logger.getLogger(EstadoResource.class);

    @Inject
    EstadoService service;

    @GET
    public Response listar() {
        LOG.debugf("Estado: listar");
        return Response.ok(service.findAll().stream()
                .map(EstadoResponseDTO::fromEntity)
                .toList()).build();
    }

    @GET
    @Path("/{id}")
    public Response buscarPorId(@PathParam("id") Long id) {
        LOG.debugf("Estado: buscarPorId id=%s", id);
        return Response.ok(EstadoResponseDTO.fromEntity(service.findById(id))).build();
    }

    @GET
    @Path("/search")
    public Response buscarPorNome(@QueryParam("nome") String nome) {
        LOG.debugf("Estado: buscarPorNome nome=%s", nome);
        return Response.ok(service.findByNome(nome).stream()
                .map(EstadoResponseDTO::fromEntity)
                .toList()).build();
    }

    @POST
    public Response inserir(@Valid EstadoDTO dto) {
        LOG.infof("Estado: inserir");
        Estado estado = new Estado();
        estado.setNome(dto.nome());
        estado.setSigla(dto.sigla());
        estado.setRegiao(Regiao.fromId(dto.idRegiao()));
        return Response.status(Response.Status.CREATED)
                .entity(EstadoResponseDTO.fromEntity(service.create(estado)))
                .build();
    }

    @PUT
    @Path("/{id}")
    public Response atualizar(@PathParam("id") Long id, @Valid EstadoDTO dto) {
        LOG.infof("Estado: atualizar id=%s", id);
        Estado estado = new Estado();
        estado.setNome(dto.nome());
        estado.setSigla(dto.sigla());
        estado.setRegiao(Regiao.fromId(dto.idRegiao()));
        service.update(id, estado);
        return Response.noContent().build();
    }

    @DELETE
    @Path("/{id}")
    public Response excluir(@PathParam("id") Long id) {
        LOG.infof("Estado: excluir id=%s", id);
        service.delete(id);
        return Response.noContent().build();
    }
}
