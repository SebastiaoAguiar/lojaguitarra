package br.unitins.lojaguitarra.service;

import java.time.Instant;
import java.util.Set;

import org.eclipse.microprofile.config.inject.ConfigProperty;

import io.smallrye.jwt.build.Jwt;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

@ApplicationScoped
public class TokenService {

    @Inject
    @ConfigProperty(name = "mp.jwt.verify.issuer")
    String issuer;

    public String gerarToken(Long usuarioId, String login, Set<String> papeis) {
        Instant now = Instant.now();
        Instant expiresAt = now.plusSeconds(3600); // 1 hora

        return Jwt.issuer(issuer)
                .upn(login)
                .subject(usuarioId.toString())
                .groups(papeis)
                .expiresAt(expiresAt)
                .issuedAt(now)
                .claim("aud", "lojaguitarra")
                .claim("userId", usuarioId)
                .sign();
    }

    public String gerarToken(Long usuarioId, String login, String... papeis) {
        return gerarToken(usuarioId, login, Set.of(papeis));
    }
}
