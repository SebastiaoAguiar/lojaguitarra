package br.unitins.lojaguitarra.dto;

import java.util.Set;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

public record CriarUsuarioDTO(
    @NotBlank(message = "Login é obrigatório")
    String login,

    @NotBlank(message = "Senha é obrigatória")
    String senha,

    @NotNull(message = "Pessoa é obrigatória")
    Long pessoaId,

    @NotEmpty(message = "Informe ao menos um perfil")
    Set<String> perfis
) {}
