package br.com.fiap.SistemaHc.UsuarioHc.dao;

import br.com.fiap.SistemaHc.UsuarioHc.model.Usuario;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UsuarioDAO {

    private Connection conexao;

    public UsuarioDAO(Connection conexao) {
        this.conexao = conexao;
    }

    // Salvar usuário (ID gerado automaticamente pela trigger)
    public void salvar(Usuario usuario) {
        String sql = "INSERT INTO usuarios (nome) VALUES (?)";
        try (PreparedStatement stmt = conexao.prepareStatement(sql, new String[]{"id"})) {
            stmt.setString(1, usuario.getNome());
            stmt.executeUpdate();

            // Obter ID gerado
            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    usuario.setId(rs.getInt(1));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao salvar usuário: " + e.getMessage(), e);
        }
    }

    // Buscar usuário pelo ID
    public Usuario buscarPorId(int id) {
        String sql = "SELECT id, nome FROM usuarios WHERE id = ?";
        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Usuario u = new Usuario();
                    u.setId(rs.getInt("id"));
                    u.setNome(rs.getString("nome"));
                    return u;
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar usuário: " + e.getMessage(), e);
        }
        return null;
    }
}
