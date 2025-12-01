package br.com.bikecharge.dao;

import br.com.bikecharge.model.Bicicleta;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class BicicletaDAOImpl implements BicicletaDAO {

    @Override
    // Persiste uma nova bicicleta e retorna o objeto com id gerado.
    public Bicicleta save(Bicicleta bicicleta) throws Exception {
        String sql = "INSERT INTO bicicleta (modelo, autonomia_km, status) VALUES (?, ?, ?)";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                // Setando os parâmetros
            ps.setString(1, bicicleta.getModelo());
            if (bicicleta.getAutonomiaKm() != null) {
                ps.setInt(2, bicicleta.getAutonomiaKm());
            } else {
                ps.setNull(2, Types.INTEGER);
            }
            ps.setString(3, bicicleta.getStatus());
            // Executando o insert
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    bicicleta.setId(rs.getInt(1));
                }
            }
        }
        // Retornando o objeto com o ID gerado
        return bicicleta;
    }

    @Override
    // Atualiza os dados da bicicleta (modelo, autonomia, status).
    public void update(Bicicleta bicicleta) throws Exception {
        String sql = "UPDATE bicicleta SET modelo = ?, autonomia_km = ?, status = ? WHERE id = ?";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, bicicleta.getModelo());
            if (bicicleta.getAutonomiaKm() != null) {
                ps.setInt(2, bicicleta.getAutonomiaKm());
            } else {
                ps.setNull(2, Types.INTEGER);
            }
            ps.setString(3, bicicleta.getStatus());
            ps.setInt(4, bicicleta.getId());
            // Executando o update
            int updated = ps.executeUpdate();
            if (updated == 0) {
                throw new SQLException("Nenhuma bicicleta atualizada para id=" + bicicleta.getId());
            }
        }
    }

    @Override
    //  Busca por id.
    public Optional<Bicicleta> findById(Integer id) throws Exception {
        String sql = "SELECT * FROM bicicleta WHERE id = ?";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
                // Setando o parâmetro
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRowToBicicleta(rs));
                }
            }
        }
        // Se não encontrar, retorna vazio
        return Optional.empty();
    }

    @Override
    // Lista todas as bicicletas.
    public List<Bicicleta> findAll() throws Exception {
        List<Bicicleta> lista = new ArrayList<>();
        String sql = "SELECT * FROM bicicleta ORDER BY id";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
                // Iterando sobre o ResultSet e mapeando os resultados
            while (rs.next()) {
                lista.add(mapRowToBicicleta(rs));
            }
        }
        // Retornando a lista de bicicletas
        return lista;
    }

    @Override
    // Atualiza apenas o status da bicicleta (ex: disponivel, alugada, manutencao).
    public void updateStatus(Integer id, String status) throws Exception {
        String sql = "UPDATE bicicleta SET status = ? WHERE id = ?";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, id);
                // Executando o update
            int updated = ps.executeUpdate();
            if (updated == 0) {
                throw new SQLException("Nenhuma bicicleta atualizada para id=" + id);
            }
        }
    }

    @Override
    // Remove a bicicleta por id.
    public void delete(Integer id) throws Exception {
        String sql = "DELETE FROM bicicleta WHERE id = ?";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            int deleted = ps.executeUpdate();
            if (deleted == 0) {
                throw new SQLException("Nenhuma bicicleta removida para id=" + id);
            }
        }
    }

    // Mapeia uma linha do ResultSet para um objeto Bicicleta
    private Bicicleta mapRowToBicicleta(ResultSet rs) throws SQLException {
        Bicicleta b = new Bicicleta();
        b.setId(rs.getInt("id"));
        b.setModelo(rs.getString("modelo"));
        // Lidando com possível valor nulo para autonomia_km de forma que não lance exceção
        int autonomia = rs.getInt("autonomia_km");
        if (!rs.wasNull()) {
            b.setAutonomiaKm(autonomia);
        } else {
            b.setAutonomiaKm(null);
        }
        // Definindo o status
        b.setStatus(rs.getString("status"));
        return b;
    }
}
