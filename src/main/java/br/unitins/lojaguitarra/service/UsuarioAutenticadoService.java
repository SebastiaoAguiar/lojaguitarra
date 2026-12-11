package br.unitins.lojaguitarra.service;

import org.eclipse.microprofile.jwt.JsonWebToken;

import br.unitins.lojaguitarra.model.Usuario;
import br.unitins.lojaguitarra.repository.UsuarioRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.NotAuthorizedException;
import jakarta.ws.rs.NotFoundException;

@ApplicationScoped
public class UsuarioAutenticadoService {

    @Inject
    JsonWebToken jwt;

    @Inject
    UsuarioRepository usuarioRepository;

    // usuario logado, obtido sempre pelo "sub" do token (nunca por id vindo do cliente)
    public Usuario obter() {
        if (jwt == null || jwt.getSubject() == null) {
            throw new NotAuthorizedException("Usuário não autenticado");
        }
        final Long usuarioId;
        try {
            usuarioId = Long.parseLong(jwt.getSubject());
        } catch (NumberFormatException e) {
            throw new NotAuthorizedException("Token inválido");
        }

        Usuario usuario = usuarioRepository.findById(usuarioId);
        if (usuario == null) {
            throw new NotFoundException("Usuário não encontrado");
        }
        return usuario;
    }
}
