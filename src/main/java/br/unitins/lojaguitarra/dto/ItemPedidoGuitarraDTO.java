package br.unitins.lojaguitarra.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record ItemPedidoGuitarraDTO(
    @NotNull(message = "A guitarra deve ser informada.")
    Long idGuitarra,

    @NotNull(message = "A quantidade deve ser informada.")
    @Min(value = 1, message = "A quantidade minima e 1.")
    @Max(value = 99, message = "A quantidade maxima e 99.")
    Integer quantidade) {
}
