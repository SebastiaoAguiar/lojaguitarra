package br.unitins.lojaguitarra.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

@Entity
public class ItemPedidoGuitarra extends DefaultEntity {

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_guitarra", nullable = false)
    private Guitarra guitarra;

    @Column(nullable = false)
    private Integer quantidade;

    @Column(name = "preco_unitario", nullable = false)
    private Double precoUnitario;

    public Guitarra getGuitarra() {
        return guitarra;
    }

    public void setGuitarra(Guitarra guitarra) {
        this.guitarra = guitarra;
    }

    public Integer getQuantidade() {
        return quantidade;
    }

    public void setQuantidade(Integer quantidade) {
        this.quantidade = quantidade;
    }

    public Double getPrecoUnitario() {
        return precoUnitario;
    }

    public void setPrecoUnitario(Double precoUnitario) {
        this.precoUnitario = precoUnitario;
    }

    public Double getSubtotal() {
        return Math.round(precoUnitario * quantidade * 100.0) / 100.0;
    }
}
