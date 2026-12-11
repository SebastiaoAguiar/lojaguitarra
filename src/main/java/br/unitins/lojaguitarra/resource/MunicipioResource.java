package br.unitins.lojaguitarra.resource;

import br.unitins.lojaguitarra.dto.MunicipioDTO;
import br.unitins.lojaguitarra.dto.MunicipioResponseDTO;
import br.unitins.lojaguitarra.model.Municipio;
import br.unitins.lojaguitarra.service.EstadoService;
import br.unitins.lojaguitarra.service.MunicipioService;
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
@Path("/municipios")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class MunicipioResource {

    private static final Logger LOG = Logger.getLogger(MunicipioResource.class);

    @Inject
    MunicipioService service;

    @Inject
    EstadoService estadoService;

    @GET
    public Response listar() {
        LOG.debugf("Municipio: listar");
        return Response.ok(service.findAll().stream()
                .map(MunicipioResponseDTO::fromEntity)
                .toList()).build();
    }

    @GET
    @Path("/{id}")
    public Response buscarPorId(@PathParam("id") Long id) {
        LOG.debugf("Municipio: buscarPorId id=%s", id);
        return Response.ok(MunicipioResponseDTO.fromEntity(service.findById(id))).build();
    }

    @GET
    @Path("/search")
    public Response buscarPorNome(@QueryParam("nome") String nome) {
        LOG.debugf("Municipio: buscarPorNome nome=%s", nome);
        return Response.ok(service.findByNome(nome).stream()
                .map(MunicipioResponseDTO::fromEntity)
                .toList()).build();
    }

    @POST
    public Response inserir(@Valid MunicipioDTO dto) {
        LOG.infof("Municipio: inserir");
        Municipio municipio = new Municipio();
        municipio.setNome(dto.nome());
        municipio.setEstado(estadoService.findById(dto.idEstado()));
        return Response.status(Response.Status.CREATED)
                .entity(MunicipioResponseDTO.fromEntity(service.create(municipio)))
                .build();
    }

    @PUT
    @Path("/{id}")
    public Response atualizar(@PathParam("id") Long id, @Valid MunicipioDTO dto) {
        LOG.infof("Municipio: atualizar id=%s", id);
        Municipio municipio = new Municipio();
        municipio.setNome(dto.nome());
        municipio.setEstado(estadoService.findById(dto.idEstado()));
        service.update(id, municipio);
        return Response.noContent().build();
    }

    @DELETE
    @Path("/{id}")
    public Response excluir(@PathParam("id") Long id) {
        LOG.infof("Municipio: excluir id=%s", id);
        service.delete(id);
        return Response.noContent().build();
    }
}
