package br.edu.ifto.web.dao;

import br.edu.ifto.web.model.Produto;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Acesso à tabela "produto" via JDBC. Substitui o antigo ProdutoMemoriaRepository. */
public class ProdutoDAO {

    private static final String COLUNAS = "id, nome, descricao, icone, preco";

    public List<Produto> listarTodos() {
        String sql = "SELECT " + COLUNAS + " FROM produto WHERE ativo = TRUE ORDER BY id";
        List<Produto> produtos = new ArrayList<>();
        try (Connection con = new ConnectionFactory().getConnection();
             PreparedStatement stmt = con.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                produtos.add(mapear(rs));
            }
            return produtos;
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao listar produtos", e);
        }
    }

    /** Retorna o produto ou null se o id não existir. */
    public Produto buscarPorId(int id) {
        String sql = "SELECT " + COLUNAS + " FROM produto WHERE id = ? AND ativo = TRUE";
        try (Connection con = new ConnectionFactory().getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar produto", e);
        }
    }

    private Produto mapear(ResultSet rs) throws SQLException {
        return new Produto(
                rs.getInt("id"),
                rs.getString("nome"),
                rs.getString("descricao"),
                rs.getString("icone"),
                rs.getBigDecimal("preco"));
    }
}
