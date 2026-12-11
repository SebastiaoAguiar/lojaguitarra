package br.unitins.lojaguitarra.repository;

import java.util.Optional;

import br.unitins.lojaguitarra.model.Usuario;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class UsuarioRepository implements PanacheRepository<Usuario> {
    public Optional<Usuario> findByLogin(String login) {
        return find("login", login).firstResultOptional();
    }

    // o login do e-commerce e o e-mail, mas tambem aceitamos o e-mail da pessoa vinculada
    public Optional<Usuario> findByEmail(String email) {
        return find("lower(login) = lower(?1) or lower(pessoa.email) = lower(?1)", email).firstResultOptional();
    }
}
