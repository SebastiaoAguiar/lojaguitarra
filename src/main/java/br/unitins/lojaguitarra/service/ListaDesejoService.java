package br.unitins.lojaguitarra.service;

import java.util.List;

import br.unitins.lojaguitarra.exception.BusinessValidationException;
import br.unitins.lojaguitarra.model.DesejoGuitarra;
import br.unitins.lojaguitarra.model.Guitarra;
import br.unitins.lojaguitarra.model.Usuario;
import br.unitins.lojaguitarra.repository.DesejoGuitarraRepository;
import br.unitins.lojaguitarra.repository.GuitarraRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.Response;

@ApplicationScoped
public class ListaDesejoService {

    @Inject
    DesejoGuitarraRepository repository;

    @Inject
    GuitarraRepository guitarraRepository;

    public List<Guitarra> listar(Long usuarioId) {
        return repository.findByUsuario(usuarioId).stream()
                .map(DesejoGuitarra::getGuitarra)
                .toList();
    }

    @Transactional
    public void adicionar(Usuario usuario, Long guitarraId) {
        Guitarra guitarra = guitarraRepository.findById(guitarraId);
        if (guitarra == null) {
            throw new NotFoundException("Guitarra nao encontrada.");
        }
        if (repository.findByUsuarioAndGuitarra(usuario.getId(), guitarraId).isPresent()) {
            throw new BusinessValidationException(Response.Status.CONFLICT,
                    "A guitarra ja esta na lista de desejos.", null);
        }

        DesejoGuitarra desejo = new DesejoGuitarra();
        desejo.setUsuario(usuario);
        desejo.setGuitarra(guitarra);
        repository.persist(desejo);
    }

    @Transactional
    public void remover(Long usuarioId, Long guitarraId) {
        DesejoGuitarra desejo = repository.findByUsuarioAndGuitarra(usuarioId, guitarraId)
                .orElseThrow(() -> new NotFoundException("A guitarra nao esta na lista de desejos."));
        repository.delete(desejo);
    }
}
