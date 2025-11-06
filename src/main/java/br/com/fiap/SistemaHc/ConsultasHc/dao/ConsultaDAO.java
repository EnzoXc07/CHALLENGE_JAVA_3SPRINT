package br.com.fiap.SistemaHc.ConsultasHc.dao;

import br.com.fiap.SistemaHc.ConsultasHc.model.Consulta;

import java.sql.*;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class ConsultaDAO {

    private Connection conexao;

    public ConsultaDAO(Connection conexao) {
        this.conexao = conexao;
    }

    // --- Salvar consulta (INSERT) ---
    public void salvar(Consulta consulta) {
        String sql = "INSERT INTO consultas (tipo, data, horario, local, observacoes, confirmada, usuario_id) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";

        DateTimeFormatter horaFormat = DateTimeFormatter.ofPattern("HH:mm");

        try (PreparedStatement stmt = conexao.prepareStatement(sql, new String[]{"id"})) {
            stmt.setString(1, consulta.getTipo());
            stmt.setDate(2, Date.valueOf(consulta.getData()));
            stmt.setString(3, consulta.getHorario() != null ? consulta.getHorario().format(horaFormat) : null);
            stmt.setString(4, consulta.getLocal());
            stmt.setString(5, consulta.getObservacoes());
            stmt.setString(6, consulta.isConfirmada() ? "S" : "N");
            stmt.setInt(7, consulta.getUsuarioId());

            stmt.executeUpdate();

            // Obter ID gerado
            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    consulta.setId(rs.getInt(1));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao salvar consulta: " + e.getMessage(), e);
        }
    }

    // --- Atualizar consulta (UPDATE) ---
    public void atualizar(Consulta consulta) {
        String sql = "UPDATE consultas SET tipo = ?, data = ?, horario = ?, local = ?, observacoes = ?, confirmada = ?, usuario_id = ? " +
                "WHERE id = ?";

        DateTimeFormatter horaFormat = DateTimeFormatter.ofPattern("HH:mm");

        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
            stmt.setString(1, consulta.getTipo());
            stmt.setDate(2, Date.valueOf(consulta.getData()));
            stmt.setString(3, consulta.getHorario() != null ? consulta.getHorario().format(horaFormat) : null);
            stmt.setString(4, consulta.getLocal());
            stmt.setString(5, consulta.getObservacoes());
            stmt.setString(6, consulta.isConfirmada() ? "S" : "N");
            stmt.setInt(7, consulta.getUsuarioId());
            stmt.setInt(8, consulta.getId());

            int linhas = stmt.executeUpdate();
            if (linhas == 0) {
                throw new RuntimeException("Consulta com ID " + consulta.getId() + " não encontrada.");
            }

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao atualizar consulta: " + e.getMessage(), e);
        }
    }

    // --- Excluir consulta ---
    public void excluir(int id) {
        String sql = "DELETE FROM consultas WHERE id = ?";

        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
            stmt.setInt(1, id);
            int linhas = stmt.executeUpdate();
            if (linhas == 0) {
                throw new RuntimeException("Consulta com ID " + id + " não encontrada.");
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao excluir consulta: " + e.getMessage(), e);
        }
    }

    // --- Buscar todas consultas ---
    public List<Consulta> listarTodos() {
        List<Consulta> lista = new ArrayList<>();
        String sql = "SELECT id, tipo, data, horario, local, observacoes, confirmada, usuario_id FROM consultas";

        try (PreparedStatement stmt = conexao.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            DateTimeFormatter horaFormat = DateTimeFormatter.ofPattern("HH:mm");

            while (rs.next()) {
                Consulta c = new Consulta();
                c.setId(rs.getInt("id"));
                c.setTipo(rs.getString("tipo"));
                c.setData(rs.getDate("data").toLocalDate());

                String horaStr = rs.getString("horario");
                if (horaStr != null && !horaStr.isEmpty()) {
                    c.setHorario(LocalTime.parse(horaStr, horaFormat));
                }

                c.setLocal(rs.getString("local"));
                c.setObservacoes(rs.getString("observacoes"));
                c.setConfirmada("S".equalsIgnoreCase(rs.getString("confirmada")));
                c.setUsuarioId(rs.getInt("usuario_id"));
                lista.add(c);
            }

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao listar consultas: " + e.getMessage(), e);
        }

        return lista;
    }

    // --- Buscar consulta por ID ---
    public Consulta buscarPorId(int id) {
        String sql = "SELECT id, tipo, data, horario, local, observacoes, confirmada, usuario_id FROM consultas WHERE id = ?";
        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Consulta c = new Consulta();
                    c.setId(rs.getInt("id"));
                    c.setTipo(rs.getString("tipo"));
                    c.setData(rs.getDate("data").toLocalDate());

                    String horaStr = rs.getString("horario");
                    if (horaStr != null && !horaStr.isEmpty()) {
                        c.setHorario(LocalTime.parse(horaStr));
                    }

                    c.setLocal(rs.getString("local"));
                    c.setObservacoes(rs.getString("observacoes"));
                    c.setConfirmada("S".equalsIgnoreCase(rs.getString("confirmada")));
                    c.setUsuarioId(rs.getInt("usuario_id"));
                    return c;
                } else {
                    return null;
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar consulta: " + e.getMessage(), e);
        }
    }
}
