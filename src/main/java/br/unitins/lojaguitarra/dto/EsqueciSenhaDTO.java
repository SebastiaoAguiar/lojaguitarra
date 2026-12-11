package br.unitins.lojaguitarra.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record EsqueciSenhaDTO(
    @NotBlank(message = "O email deve ser informado.")
    @Email(message = "Email invalido.")
    String email) {
}
