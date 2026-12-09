package br.edu.ifto.web.dao;

import br.edu.ifto.web.model.Usuario;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/** Acesso à tabela "usuario" via JDBC. Substitui o antigo UsuarioMemoriaRepository. */
public class UsuarioDAO {

    /**
     * Retorna o usuário se e-mail e senha conferem; caso contrário, null.
     * A comparação da senha é feita pelo próprio banco: crypt(senhaDigitada, hashGuardado) = hashGuardado.
     */
    public Usuario autenticar(String email, String senha) {
        if (email == null || senha == null) return null;
        String sql = "SELECT id, nome, email FROM usuario " +
                     "WHERE LOWER(email) = LOWER(?) AND ativo = TRUE AND senha = crypt(?, senha)";
        try (Connection con = new ConnectionFactory().getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setString(1, email.trim());
            stmt.setString(2, senha);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new Usuario(rs.getInt("id"), rs.getString("nome"), rs.getString("email"));
                }
                return null;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao autenticar usuário", e);
        }
    }
}
