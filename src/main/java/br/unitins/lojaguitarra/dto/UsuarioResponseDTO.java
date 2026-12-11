package br.unitins.lojaguitarra.dto;

import java.util.Set;
import br.unitins.lojaguitarra.model.Perfil;

public record UsuarioResponseDTO(
    Long id,
    String login,
    String nome,
    String email,
    String cpf,
    Set<Perfil> perfis
) {}
