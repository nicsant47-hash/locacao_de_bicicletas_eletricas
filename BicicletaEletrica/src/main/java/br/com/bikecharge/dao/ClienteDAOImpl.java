package br.com.bikecharge.dao;

import br.com.bikecharge.model.Cliente;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ClienteDAOImpl implements ClienteDAO {

    @Override
    // Persiste um novo cliente e retorna o objeto com id gerado.
    public Cliente save(Cliente cliente) throws Exception {
        String sql = "INSERT INTO cliente (nome, cpf, data_nascimento, telefone) VALUES (?, ?, ?, ?)";
        // Executando o insert
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, cliente.getNome());
            ps.setString(2, cliente.getCpf());
                // Lidando com possível valor nulo para data_nascimento
            if (cliente.getDataNascimento() != null) {
                ps.setDate(3, Date.valueOf(cliente.getDataNascimento()));
            } else {
                ps.setNull(3, Types.DATE);
            }   

            // Lidando com possível valor nulo para telefone
            if (cliente.getTelefone() != null) {
                ps.setString(4, cliente.getTelefone());
            } else {
                ps.setNull(4, Types.VARCHAR);
            }

            ps.executeUpdate();
            // Obtendo o ID gerado
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next())
                    cliente.setId(rs.getInt(1));
            }
        }
        // Retornando o objeto com o ID gerado
        return cliente;
    }

    @Override
    // Atualiza os dados do cliente.
    public void update(Cliente cliente) throws Exception {
        String sql = "UPDATE cliente SET nome = ?, cpf = ?, data_nascimento = ?, telefone = ? WHERE id = ?";

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, cliente.getNome());
            ps.setString(2, cliente.getCpf());
                // Lidando com possível valor nulo para data_nascimento
            if (cliente.getDataNascimento() != null) {
                ps.setDate(3, Date.valueOf(cliente.getDataNascimento()));
            } else {
                ps.setNull(3, Types.DATE);
            }
            // Lidando com possível valor nulo para telefone
            if (cliente.getTelefone() != null) {
                ps.setString(4, cliente.getTelefone());
            } else {
                ps.setNull(4, Types.VARCHAR);
            }

            ps.setInt(5, cliente.getId());
            // Executando o update
            int updated = ps.executeUpdate();
            if (updated == 0)
                throw new SQLException("Nenhum cliente atualizado! ID inválido: " + cliente.getId());
        }
    }

    @Override
    // Busca por id.
    public Optional<Cliente> findById(Integer id) throws Exception {
        String sql = "SELECT * FROM cliente WHERE id = ?";

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
                // Setando o parâmetro
            ps.setInt(1, id);
                // Executando a consulta
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next())
                    return Optional.of(mapRow(rs));
            }
        }
        // Se não encontrar, retorna vazio
        return Optional.empty();
    }

    @Override
    // Busca por CPF.
    public Optional<Cliente> findByCpf(String cpf) throws Exception {
        String sql = "SELECT * FROM cliente WHERE cpf = ?";

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
                // Setando o parâmetro
            ps.setString(1, cpf);
                // Executando a consulta
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next())
                    return Optional.of(mapRow(rs));
            }
        }
        // Se não encontrar, retorna vazio
        return Optional.empty();
    }

    @Override
    // Busca todos os clientes.
    public List<Cliente> findAll() throws Exception {
        List<Cliente> lista = new ArrayList<>();
        String sql = "SELECT * FROM cliente ORDER BY nome";

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
                // Iterando sobre o ResultSet e mapeando os resultados
            while (rs.next()) {
                lista.add(mapRow(rs));
            }
        }
        // Retornando a lista de clientes
        return lista;
    }

    @Override
    // Remove o cliente por id.
    public void delete(Integer id) throws Exception {
        String sql = "DELETE FROM cliente WHERE id = ?";

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
                // Executando o delete
            int deleted = ps.executeUpdate();
            if (deleted == 0)
                throw new SQLException("Nenhum cliente removido! ID inválido: " + id);
        }
    }

    // Mapeia uma linha do ResultSet para um objeto Cliente
    private Cliente mapRow(ResultSet rs) throws SQLException {
        Cliente c = new Cliente();
        // Populando os campos do cliente
        c.setId(rs.getInt("id"));
        c.setNome(rs.getString("nome"));
        c.setCpf(rs.getString("cpf"));
        // Lidando com possível valor nulo para data_nascimento
        Date d = rs.getDate("data_nascimento");
        if (d != null) c.setDataNascimento(d.toLocalDate());
        // Lidando com possível valor nulo para telefone
        String tel = rs.getString("telefone");
        c.setTelefone(tel);
        // Retornando o objeto cliente populado
        return c;
    }
}
