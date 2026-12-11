package br.unitins.lojaguitarra.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// cadastro rapido: o e-mail tambem e o login do usuario
public record CadastroSimplesDTO(
    @NotBlank(message = "O nome deve ser informado.")
    @Size(min = 2, max = 60, message = "O nome deve ter entre 2 e 60 caracteres.")
    String nome,

    @NotBlank(message = "O email deve ser informado.")
    @Email(message = "Email invalido.")
    @Size(max = 100, message = "O email deve ter no maximo 100 caracteres.")
    String email,

    @NotBlank(message = "A senha deve ser informada.")
    @Size(min = 6, max = 72, message = "A senha deve ter entre 6 e 72 caracteres.")
    String senha) {
}
