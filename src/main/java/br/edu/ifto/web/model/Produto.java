package br.edu.ifto.web.model;

import java.io.Serializable;
import java.math.BigDecimal;

public class Produto implements Serializable {
    private static final long serialVersionUID = 1L;

    private final int id;
    private final String nome;
    private final String descricao;
    private final String icone;
    private final BigDecimal preco;

    public Produto(int id, String nome, String descricao, String icone, BigDecimal preco) {
        this.id = id;
        this.nome = nome;
        this.descricao = descricao;
        this.icone = icone;
        this.preco = preco;
    }

    public int getId() { return id; }
    public String getNome() { return nome; }
    public String getDescricao() { return descricao; }
    public String getIcone() { return icone; }
    public BigDecimal getPreco() { return preco; }
}
