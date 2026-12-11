package br.unitins.lojaguitarra.dto;

import java.util.List;

import br.unitins.lojaguitarra.model.Guitarra;
import br.unitins.lojaguitarra.model.GuitarraEletrica;

public record GuitarraVitrineDetalheDTO(
    Long id,
    String nome,
    String marca,
    String paisOrigemMarca,
    String modelo,
    Double preco,
    String cor,
    String tipo,
    String formatoCorpo,
    String madeiraCorpo,
    String madeiraEscala,
    Integer numeroTrastes,
    List<String> captadores) {

    public static GuitarraVitrineDetalheDTO fromEntity(Guitarra guitarra) {
        var especificacao = guitarra.getEspecificacao();
        List<String> captadores = guitarra instanceof GuitarraEletrica eletrica
                ? eletrica.getCaptadores().stream().map(c -> c.getNome() + " (" + c.getTipo() + ")").toList()
                : List.of();

        return new GuitarraVitrineDetalheDTO(
            guitarra.getId(),
            guitarra.getNome(),
            guitarra.getMarca().getNome(),
            guitarra.getMarca().getPaisOrigem(),
            guitarra.getModelo(),
            guitarra.getPreco(),
            guitarra.getCor(),
            GuitarraResponseDTO.tipo(guitarra),
            especificacao.getFormatoCorpo(),
            especificacao.getMadeiraCorpo(),
            especificacao.getMadeiraEscala(),
            especificacao.getNumeroTrastes(),
            captadores);
    }
}
