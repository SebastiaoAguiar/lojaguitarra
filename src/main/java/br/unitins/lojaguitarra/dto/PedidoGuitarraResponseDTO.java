package br.unitins.lojaguitarra.dto;

import java.time.LocalDateTime;
import java.util.List;

import br.unitins.lojaguitarra.model.PedidoGuitarra;

public record PedidoGuitarraResponseDTO(
    Long id,
    LocalDateTime dataPedido,
    String status,
    Double total,
    EnderecoResponseDTO enderecoEntrega,
    List<ItemPedidoGuitarraResponseDTO> itens) {

    public static PedidoGuitarraResponseDTO fromEntity(PedidoGuitarra pedido) {
        return new PedidoGuitarraResponseDTO(
            pedido.getId(),
            pedido.getDataPedido(),
            pedido.getStatus().name(),
            pedido.getTotal(),
            EnderecoResponseDTO.fromEntity(pedido.getEnderecoEntrega()),
            pedido.getItens().stream().map(ItemPedidoGuitarraResponseDTO::fromEntity).toList());
    }
}
