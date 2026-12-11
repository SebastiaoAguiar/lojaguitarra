package br.unitins.lojaguitarra.repository;

import java.util.List;
import java.util.Optional;

import br.unitins.lojaguitarra.model.TokenRecuperacao;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class TokenRecuperacaoRepository implements PanacheRepository<TokenRecuperacao> {

    public Optional<TokenRecuperacao> findByHash(String tokenHash) {
        return find("tokenHash", tokenHash).firstResultOptional();
    }

    public List<TokenRecuperacao> findPendentesDoUsuario(Long usuarioId) {
        return list("usuario.id = ?1 and usado = false", usuarioId);
    }
}
