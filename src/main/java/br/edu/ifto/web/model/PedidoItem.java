package br.edu.ifto.web.model;

import java.io.Serializable;
import java.math.BigDecimal;

/** Linha de um pedido gravado (o preço unitário é o do momento da compra). */
public class PedidoItem implements Serializable {
    private static final long serialVersionUID = 1L;

    private final int produtoId;
    private final String produtoNome;
    private final int quantidade;
    private final BigDecimal precoUnitario;

    public PedidoItem(int produtoId, String produtoNome, int quantidade, BigDecimal precoUnitario) {
        this.produtoId = produtoId;
        this.produtoNome = produtoNome;
        this.quantidade = quantidade;
        this.precoUnitario = precoUnitario;
    }

    public int getProdutoId() { return produtoId; }
    public String getProdutoNome() { return produtoNome; }
    public int getQuantidade() { return quantidade; }
    public BigDecimal getPrecoUnitario() { return precoUnitario; }
    public BigDecimal getSubtotal() { return precoUnitario.multiply(BigDecimal.valueOf(quantidade)); }
}
