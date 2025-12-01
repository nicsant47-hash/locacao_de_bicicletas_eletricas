package br.com.bikecharge.dao;

import br.com.bikecharge.model.Aluguel;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class AluguelDAOImpl implements AluguelDAO {

    // ========== IMPLEMENTAÇÕES DOS MÉTODOS DA INTERFACE ==========
    @Override
    // Salva um novo aluguel no banco de dados
    public Aluguel save(Aluguel aluguel) throws Exception {
        String sql = "INSERT INTO aluguel (cliente_id, bicicleta_id, data_inicio, data_fim_previsto, data_fim_real, valor_base, valor_multa, valor_total) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        // Conexão com o banco de dados
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                // Setando os parâmetros
            ps.setInt(1, aluguel.getClienteId());
            ps.setInt(2, aluguel.getBicicletaId());
            ps.setTimestamp(3, Timestamp.valueOf(aluguel.getDataInicio()));
            ps.setTimestamp(4, Timestamp.valueOf(aluguel.getDataFimPrevisto()));
                // data_fim_real pode ser null
            if (aluguel.getDataFimReal() != null) {
                ps.setTimestamp(5, Timestamp.valueOf(aluguel.getDataFimReal()));
            } else {
                ps.setNull(5, Types.TIMESTAMP);
            }
            // Setando os valores monetários
            ps.setBigDecimal(6, aluguel.getValorBase());
            ps.setBigDecimal(7, aluguel.getValorMulta());
            ps.setBigDecimal(8, aluguel.getValorTotal());

            ps.executeUpdate();
                // Obtendo o ID gerado
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next())
                    aluguel.setId(rs.getInt(1));
            }
        }
        // Retornando o aluguel com o ID setado
        return aluguel;
    }
    
    @Override
    // Busca um aluguel pelo ID
    public Optional<Aluguel> findById(Integer id) throws Exception {
        String sql = "SELECT * FROM aluguel WHERE id = ?";
        // Conexão com o banco de dados
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
                // Setando o parâmetro
            ps.setInt(1, id);
                // Executando a consulta
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapRow(rs));
            }
        }
        // Se não encontrar, retorna vazio
        return Optional.empty();
    }

    @Override
    // Busca todos os aluguéis
    public List<Aluguel> findAll() throws Exception {
        List<Aluguel> lista = new ArrayList<>();
        String sql = "SELECT * FROM aluguel ORDER BY id DESC";
        // Conexão com o banco de dados
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
                // Iterando sobre o ResultSet e mapeando os resultados
            while (rs.next()) lista.add(mapRow(rs));
        }
        // Retornando a lista de aluguéis
        return lista;
    }

    @Override
    // Verifica se existe um aluguel ativo para uma bicicleta específica
    public boolean existsActiveByBicicleta(Integer bicicletaId) throws Exception {
        String sql = "SELECT COUNT(*) AS qtd FROM aluguel WHERE bicicleta_id = ? AND data_fim_real IS NULL";
        // Conexão com o banco de dados
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
                // Setando o parâmetro
            ps.setInt(1, bicicletaId);
                // Executando a consulta
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("qtd") > 0;
                }
            }
        }
        // Se não encontrar, retorna falso
        return false;
    }

    @Override
    // Atualiza a devolução de um aluguel
    public void updateDevolucao(Aluguel aluguel) throws Exception {
        String sql = "UPDATE aluguel SET data_fim_real = ?, valor_multa = ?, valor_total = ? WHERE id = ?";
        // Conexão com o banco de dados
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            // Setando os parâmetros
            ps.setTimestamp(1, Timestamp.valueOf(aluguel.getDataFimReal()));
            ps.setBigDecimal(2, aluguel.getValorMulta());
            ps.setBigDecimal(3, aluguel.getValorTotal());
            ps.setInt(4, aluguel.getId());

            ps.executeUpdate();
        }
    }

    // ========== MAPEAMENTO DO RESULTSET PARA OBJETO ==========
    private Aluguel mapRow(ResultSet rs) throws SQLException {
        Aluguel a = new Aluguel();
        // Mapear os campos do ResultSet para o objeto Aluguel
        a.setId(rs.getInt("id"));
        a.setClienteId(rs.getInt("cliente_id"));
        a.setBicicletaId(rs.getInt("bicicleta_id"));
        // Convertendo Timestamp para LocalDateTime
        Timestamp inicio = rs.getTimestamp("data_inicio");
        if (inicio != null) a.setDataInicio(inicio.toLocalDateTime());
        
        Timestamp fimPrev = rs.getTimestamp("data_fim_previsto");
        if (fimPrev != null) a.setDataFimPrevisto(fimPrev.toLocalDateTime());

        Timestamp fimReal = rs.getTimestamp("data_fim_real");
        if (fimReal != null) a.setDataFimReal(fimReal.toLocalDateTime());

        BigDecimal vb = rs.getBigDecimal("valor_base");
        a.setValorBase(vb != null ? vb : BigDecimal.ZERO);

        BigDecimal vm = rs.getBigDecimal("valor_multa");
        a.setValorMulta(vm != null ? vm : BigDecimal.ZERO);

        BigDecimal vt = rs.getBigDecimal("valor_total");
        a.setValorTotal(vt != null ? vt : BigDecimal.ZERO);
        // Retornando o objeto mapeado
        return a;
    }
}
