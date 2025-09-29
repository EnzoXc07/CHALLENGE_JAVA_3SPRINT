package br.com.fiap.SistemaHc.dao;

import br.com.fiap.SistemaHc.model.Consulta;

import java.sql.*;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class ConsultaDAO {

    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");


    // CREATE
    public void salvar(Consulta consulta) {
        String sql = "INSERT INTO consultas (tipo, data, horario, local, observacoes, confirmada) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, consulta.getTipo());
            stmt.setDate(2, java.sql.Date.valueOf(consulta.getData()));
            stmt.setTime(3, java.sql.Time.valueOf(consulta.getHorario())); // LocalTime -> java.sql.Time
            stmt.setString(4, consulta.getLocal());

            if (consulta.getObservacoes() == null || consulta.getObservacoes().isBlank()) {
                stmt.setNull(5, Types.VARCHAR);
            } else {
                stmt.setString(5, consulta.getObservacoes());
            }

            stmt.setInt(6, consulta.isConfirmada() ? 1 : 0);

            int affectedRows = stmt.executeUpdate();

            if (affectedRows == 0) {
                throw new RuntimeException("Erro ao salvar consulta: nenhuma linha foi inserida.");
            }

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs != null && rs.next()) {
                    consulta.setId(rs.getInt(1));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao salvar consulta: " + e.getMessage(), e);
        }
    }

    // READ por id
    public Consulta buscarPorId(int id) {
        String sql = "SELECT * FROM consultas WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return criarConsultaFromResultSet(rs);
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar consulta: " + e.getMessage(), e);
        }
        return null;
    }

    // LIST ALL
    public List<Consulta> listarTodas() {
        String sql = "SELECT * FROM consultas ORDER BY data, horario";
        List<Consulta> consultas = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                consultas.add(criarConsultaFromResultSet(rs));
            }

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao listar consultas: " + e.getMessage(), e);
        }
        return consultas;
    }

    // CONSULTAS PARA HOJE
    public List<Consulta> consultasParaHoje() {
        String sql = "SELECT * FROM consultas WHERE TRUNC(data) = TRUNC(SYSDATE) ORDER BY horario";
        List<Consulta> consultas = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                consultas.add(criarConsultaFromResultSet(rs));
            }

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar consultas para hoje: " + e.getMessage(), e);
        }
        return consultas;
    }

    // CONSULTAS VENCIDAS
    public List<Consulta> consultasVencidas() {
        String sql = "SELECT * FROM consultas WHERE data < TRUNC(SYSDATE) AND confirmada = 0 ORDER BY data DESC";
        List<Consulta> consultas = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                consultas.add(criarConsultaFromResultSet(rs));
            }

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar consultas vencidas: " + e.getMessage(), e);
        }
        return consultas;
    }

    // CONSULTAS FUTURAS
    public List<Consulta> consultasFuturas() {
        String sql = "SELECT * FROM consultas WHERE data > TRUNC(SYSDATE) ORDER BY data, horario";
        List<Consulta> consultas = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                consultas.add(criarConsultaFromResultSet(rs));
            }

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar consultas futuras: " + e.getMessage(), e);
        }
        return consultas;
    }

    // UPDATE
    // UPDATE
    public void atualizar(Consulta consulta) {
        String sql = "UPDATE consultas SET tipo = ?, data = ?, horario = ?, local = ?, observacoes = ?, confirmada = ? WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, consulta.getTipo());
            stmt.setDate(2, java.sql.Date.valueOf(consulta.getData()));
            stmt.setTime(3, java.sql.Time.valueOf(consulta.getHorario()));
            stmt.setString(4, consulta.getLocal());

            if (consulta.getObservacoes() == null || consulta.getObservacoes().isBlank()) {
                stmt.setNull(5, Types.VARCHAR);
            } else {
                stmt.setString(5, consulta.getObservacoes());
            }

            stmt.setInt(6, consulta.isConfirmada() ? 1 : 0);
            stmt.setInt(7, consulta.getId());

            int affectedRows = stmt.executeUpdate();
            if (affectedRows == 0) {
                throw new RuntimeException("Erro ao atualizar consulta: consulta não encontrada.");
            }

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao atualizar consulta: " + e.getMessage(), e);
        }
    }

    // DELETE
    public void deletar(int id) {
        String sql = "DELETE FROM consultas WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            stmt.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao deletar consulta: " + e.getMessage(), e);
        }
    }

    // CONFIRMAR
    public boolean confirmarConsulta(int id) {
        String sql = "UPDATE consultas SET confirmada = 1 WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao confirmar consulta: " + e.getMessage(), e);
        }
    }

    // CONTAGEM
    public int contarConsultasConfirmadas() {
        String sql = "SELECT COUNT(*) FROM consultas WHERE confirmada = 1";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            if (rs.next()) return rs.getInt(1);

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao contar consultas confirmadas: " + e.getMessage(), e);
        }
        return 0;
    }

    // MOSTRAR ESTATÍSTICAS
    public void mostrarEstatisticas() {
        try {
            System.out.println("=== ESTATÍSTICAS DO SISTEMA ===");
            List<Consulta> todas = listarTodas();
            System.out.println("Total de consultas: " + todas.size());
            System.out.println("Consultas confirmadas: " + contarConsultasConfirmadas());
            System.out.println("Consultas vencidas: " + consultasVencidas().size());
            System.out.println("Consultas para hoje: " + consultasParaHoje().size());
            System.out.println("Consultas futuras: " + consultasFuturas().size());
        } catch (Exception e) {
            System.err.println("Erro ao gerar estatísticas: " + e.getMessage());
        }
    }

    // UTIL: cria objeto Consulta a partir do ResultSet
    private Consulta criarConsultaFromResultSet(ResultSet rs) throws SQLException {
        Consulta consulta = new Consulta();
        consulta.setId(rs.getInt("id"));
        consulta.setTipo(rs.getString("tipo"));
        Date sqlDate = rs.getDate("data");
        if (sqlDate != null) consulta.setData(sqlDate.toLocalDate());

        String horarioStr = rs.getString("horario");
        if (horarioStr != null && !horarioStr.isBlank()) {
            consulta.setHorario(LocalTime.parse(horarioStr, TIME_FORMATTER));
        }

        consulta.setLocal(rs.getString("local"));
        consulta.setObservacoes(rs.getString("observacoes"));
        consulta.setConfirmada(rs.getInt("confirmada") == 1);

        return consulta;
    }
}
