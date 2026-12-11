package br.unitins.lojaguitarra.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// edicao dos proprios dados (CPF nao pode ser alterado); o telefone so se aplica a clientes
public record AtualizarPerfilDTO(
    @NotBlank(message = "O nome deve ser informado.")
    @Size(min = 2, max = 60, message = "O nome deve ter entre 2 e 60 caracteres.")
    String nome,

    @NotBlank(message = "O email deve ser informado.")
    @Email(message = "Email invalido.")
    @Size(max = 100, message = "O email deve ter no maximo 100 caracteres.")
    String email,

    @Size(min = 8, max = 20, message = "O telefone deve ter entre 8 e 20 caracteres.")
    String telefone) {
}
