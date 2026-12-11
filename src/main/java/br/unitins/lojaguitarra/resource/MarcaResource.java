package br.unitins.lojaguitarra.resource;

import br.unitins.lojaguitarra.dto.MarcaDTO;
import br.unitins.lojaguitarra.dto.MarcaResponseDTO;
import br.unitins.lojaguitarra.model.Marca;
import br.unitins.lojaguitarra.service.MarcaService;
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
@Path("/marcas")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class MarcaResource {

    private static final Logger LOG = Logger.getLogger(MarcaResource.class);

    @Inject
    MarcaService service;

    @GET
    public Response listar() {
        LOG.debugf("Marca: listar");
        return Response.ok(service.findAll().stream()
                .map(MarcaResponseDTO::fromEntity)
                .toList()).build();
    }

    @GET
    @Path("/{id}")
    public Response buscarPorId(@PathParam("id") Long id) {
        LOG.debugf("Marca: buscarPorId id=%s", id);
        return Response.ok(MarcaResponseDTO.fromEntity(service.findById(id))).build();
    }

    @GET
    @Path("/search")
    public Response buscarPorNome(@QueryParam("nome") String nome) {
        LOG.debugf("Marca: buscarPorNome nome=%s", nome);
        return Response.ok(service.findByNome(nome).stream()
                .map(MarcaResponseDTO::fromEntity)
                .toList()).build();
    }

    @POST
    public Response inserir(@Valid MarcaDTO dto) {
        LOG.infof("Marca: inserir");
        Marca marca = new Marca();
        marca.setNome(dto.nome());
        marca.setPaisOrigem(dto.paisOrigem());
        return Response.status(Response.Status.CREATED)
                .entity(MarcaResponseDTO.fromEntity(service.create(marca)))
                .build();
    }

    @PUT
    @Path("/{id}")
    public Response atualizar(@PathParam("id") Long id, @Valid MarcaDTO dto) {
        LOG.infof("Marca: atualizar id=%s", id);
        Marca marca = new Marca();
        marca.setNome(dto.nome());
        marca.setPaisOrigem(dto.paisOrigem());
        service.update(id, marca);
        return Response.noContent().build();
    }

    @DELETE
    @Path("/{id}")
    public Response excluir(@PathParam("id") Long id) {
        LOG.infof("Marca: excluir id=%s", id);
        service.delete(id);
        return Response.noContent().build();
    }
}
