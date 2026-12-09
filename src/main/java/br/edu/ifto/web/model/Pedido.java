package br.edu.ifto.web.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/** Pedido gravado no banco, com seus itens. */
public class Pedido implements Serializable {
    private static final long serialVersionUID = 1L;

    private final int id;
    private final int usuarioId;
    private final Date dataHora;
    private final BigDecimal total;
    private final List<PedidoItem> itens;

    public Pedido(int id, int usuarioId, Date dataHora, BigDecimal total, List<PedidoItem> itens) {
        this.id = id;
        this.usuarioId = usuarioId;
        this.dataHora = dataHora;
        this.total = total;
        this.itens = itens;
    }

    public int getId() { return id; }
    public int getUsuarioId() { return usuarioId; }
    public Date getDataHora() { return dataHora; }
    public BigDecimal getTotal() { return total; }
    public List<PedidoItem> getItens() { return itens; }
}
