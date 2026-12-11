package br.unitins.lojaguitarra.dto;

import br.unitins.lojaguitarra.model.ItemPedidoGuitarra;

public record ItemPedidoGuitarraResponseDTO(
    Long idGuitarra,
    String nome,
    String marca,
    Integer quantidade,
    Double precoUnitario,
    Double subtotal) {

    public static ItemPedidoGuitarraResponseDTO fromEntity(ItemPedidoGuitarra item) {
        return new ItemPedidoGuitarraResponseDTO(
            item.getGuitarra().getId(),
            item.getGuitarra().getNome(),
            item.getGuitarra().getMarca().getNome(),
            item.getQuantidade(),
            item.getPrecoUnitario(),
            item.getSubtotal());
    }
}
