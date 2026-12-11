package br.unitins.lojaguitarra.dto;

import br.unitins.lojaguitarra.model.Guitarra;

public record GuitarraVitrineDTO(
    Long id,
    String nome,
    String marca,
    Double preco,
    String cor,
    String tipo) {

    public static GuitarraVitrineDTO fromEntity(Guitarra guitarra) {
        return new GuitarraVitrineDTO(
            guitarra.getId(),
            guitarra.getNome(),
            guitarra.getMarca().getNome(),
            guitarra.getPreco(),
            guitarra.getCor(),
            GuitarraResponseDTO.tipo(guitarra));
    }
}
