package br.com.bikecharge.dao;

import br.com.bikecharge.model.Cliente;

import java.util.List;
import java.util.Optional;

public interface ClienteDAO {

    Cliente save(Cliente cliente) throws Exception;

    void update(Cliente cliente) throws Exception;
    // Busca um cliente pelo ID
    Optional<Cliente> findById(Integer id) throws Exception;
    // Busca um cliente pelo CPF
    Optional<Cliente> findByCpf(String cpf) throws Exception;
    // Busca todos os clientes
    List<Cliente> findAll() throws Exception;
    // Deleta um cliente pelo ID
    void delete(Integer id) throws Exception;
}
