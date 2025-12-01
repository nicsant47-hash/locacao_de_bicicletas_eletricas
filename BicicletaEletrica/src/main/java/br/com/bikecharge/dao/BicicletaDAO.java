package br.com.bikecharge.dao;

import br.com.bikecharge.model.Bicicleta;

import java.util.List;
import java.util.Optional;

public interface BicicletaDAO {
    // CRUD para Bicicleta
    Bicicleta save(Bicicleta bicicleta) throws Exception;
    // Atualiza uma bicicleta existente
    void update(Bicicleta bicicleta) throws Exception;
    // Busca uma bicicleta pelo ID
    Optional<Bicicleta> findById(Integer id) throws Exception;
    // Busca todas as bicicletas
    List<Bicicleta> findAll() throws Exception;
    // Atualiza o status da bicicleta (disponível, alugada, manutenção)
    void updateStatus(Integer id, String status) throws Exception;
    // Deleta uma bicicleta pelo ID
    void delete(Integer id) throws Exception;
}
