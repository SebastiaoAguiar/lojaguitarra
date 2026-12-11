package br.unitins.lojaguitarra.dto;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

public record CriarPedidoGuitarraDTO(
    @NotNull(message = "O endereco de entrega deve ser informado.")
    Long idEndereco,

    @NotEmpty(message = "Informe ao menos uma guitarra.")
    List<@Valid ItemPedidoGuitarraDTO> itens) {
}
