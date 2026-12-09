package br.edu.ifto.web.dao;

import br.edu.ifto.web.model.ItemCarrinho;
import br.edu.ifto.web.model.Pedido;
import br.edu.ifto.web.model.PedidoItem;
import br.edu.ifto.web.model.Usuario;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/** Acesso às tabelas "pedido" e "pedido_item" via JDBC. */
public class PedidoDAO {

    /**
     * Grava o pedido e todos os seus itens em UMA transação JDBC.
     * Se qualquer passo falhar, faz rollback() e relança a exceção (nada fica gravado pela metade).
     *
     * @return o id do pedido criado
     */
    public int salvar(Usuario usuario, Collection<ItemCarrinho> itens) {
        if (itens == null || itens.isEmpty()) {
            throw new IllegalArgumentException("Carrinho vazio.");
        }

        BigDecimal total = BigDecimal.ZERO;
        for (ItemCarrinho item : itens) total = total.add(item.getSubtotal());

        String sqlPedido = "INSERT INTO pedido (usuario_id, data_hora, total) VALUES (?, ?, ?)";
        String sqlItem = "INSERT INTO pedido_item (pedido_id, produto_id, quantidade, preco_unitario) VALUES (?, ?, ?, ?)";

        Connection con = null;
        try {
            con = new ConnectionFactory().getConnection();
            con.setAutoCommit(false);

            int pedidoId;
            try (PreparedStatement stmt = con.prepareStatement(sqlPedido, PreparedStatement.RETURN_GENERATED_KEYS)) {
                stmt.setInt(1, usuario.getId());
                stmt.setTimestamp(2, new Timestamp(System.currentTimeMillis()));
                stmt.setBigDecimal(3, total);
                stmt.executeUpdate();
                try (ResultSet keys = stmt.getGeneratedKeys()) {
                    if (!keys.next()) throw new SQLException("Pedido gravado sem id gerado.");
                    pedidoId = keys.getInt(1);
                }
            }

            try (PreparedStatement stmt = con.prepareStatement(sqlItem)) {
                for (ItemCarrinho item : itens) {
                    stmt.setInt(1, pedidoId);
                    stmt.setInt(2, item.getProduto().getId());
                    stmt.setInt(3, item.getQuantidade());
                    stmt.setBigDecimal(4, item.getProduto().getPreco());
                    stmt.addBatch();
                }
                stmt.executeBatch();
            }

            con.commit();
            return pedidoId;
        } catch (SQLException | RuntimeException e) {
            if (con != null) {
                try {
                    con.rollback();
                } catch (SQLException ex) {
                    e.addSuppressed(ex);
                }
            }
            throw new RuntimeException("Erro ao gravar o pedido", e);
        } finally {
            if (con != null) {
                try {
                    con.close();
                } catch (SQLException ignored) {
                    // nada a fazer: a conexão já era
                }
            }
        }
    }

    /** Busca um pedido (com itens) que pertença ao usuário informado; null se não existir ou for de outro usuário. */
    public Pedido buscarPorIdDoUsuario(int pedidoId, int usuarioId) {
        String sqlPedido = "SELECT id, usuario_id, data_hora, total FROM pedido WHERE id = ? AND usuario_id = ?";
        String sqlItens = "SELECT i.produto_id, p.nome, i.quantidade, i.preco_unitario " +
                          "FROM pedido_item i JOIN produto p ON p.id = i.produto_id " +
                          "WHERE i.pedido_id = ? ORDER BY i.id";
        try (Connection con = new ConnectionFactory().getConnection()) {
            int id;
            int dono;
            Timestamp dataHora;
            BigDecimal total;
            try (PreparedStatement stmt = con.prepareStatement(sqlPedido)) {
                stmt.setInt(1, pedidoId);
                stmt.setInt(2, usuarioId);
                try (ResultSet rs = stmt.executeQuery()) {
                    if (!rs.next()) return null;
                    id = rs.getInt("id");
                    dono = rs.getInt("usuario_id");
                    dataHora = rs.getTimestamp("data_hora");
                    total = rs.getBigDecimal("total");
                }
            }
            List<PedidoItem> itens = new ArrayList<>();
            try (PreparedStatement stmt = con.prepareStatement(sqlItens)) {
                stmt.setInt(1, pedidoId);
                try (ResultSet rs = stmt.executeQuery()) {
                    while (rs.next()) {
                        itens.add(new PedidoItem(rs.getInt("produto_id"), rs.getString("nome"),
                                rs.getInt("quantidade"), rs.getBigDecimal("preco_unitario")));
                    }
                }
            }
            return new Pedido(id, dono, dataHora, total, itens);
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar pedido", e);
        }
    }
}
