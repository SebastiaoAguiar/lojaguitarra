package br.unitins.lojaguitarra.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Optional;

import br.unitins.lojaguitarra.model.TokenRecuperacao;
import br.unitins.lojaguitarra.model.Usuario;
import br.unitins.lojaguitarra.repository.TokenRecuperacaoRepository;
import br.unitins.lojaguitarra.repository.UsuarioRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.BadRequestException;

@ApplicationScoped
public class RecuperacaoSenhaService {

    private static final long VALIDADE_MINUTOS = 30;
    private static final SecureRandom RANDOM = new SecureRandom();

    @Inject
    UsuarioRepository usuarioRepository;

    @Inject
    TokenRecuperacaoRepository tokenRepository;

    @Transactional
    public Optional<String> solicitar(String email) {
        Optional<Usuario> usuario = usuarioRepository.findByEmail(email.trim());
        if (usuario.isEmpty()) {
            return Optional.empty();
        }

        tokenRepository.findPendentesDoUsuario(usuario.get().getId()).forEach(t -> t.setUsado(true));

        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);

        TokenRecuperacao entidade = new TokenRecuperacao();
        entidade.setTokenHash(hash(token));
        entidade.setUsuario(usuario.get());
        entidade.setExpiracao(LocalDateTime.now().plusMinutes(VALIDADE_MINUTOS));
        tokenRepository.persist(entidade);
        return Optional.of(token);
    }

    @Transactional
    public void redefinir(String token, String novaSenha) {
        TokenRecuperacao entidade = tokenRepository.findByHash(hash(token))
                .filter(TokenRecuperacao::estaValido)
                .orElseThrow(() -> new BadRequestException("Token invalido ou expirado."));

        entidade.getUsuario().setSenha(Usuario.gerarHash(novaSenha));
        entidade.setUsado(true);
    }

    private static String hash(String token) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(token.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
