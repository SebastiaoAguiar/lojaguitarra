package br.unitins.lojaguitarra.dto;

import java.util.Set;

import br.unitins.lojaguitarra.model.Perfil;

public record TokenResponseDTO(
    String token,
    String login,
    Set<Perfil> perfis,
    Long usuarioId
) {}
