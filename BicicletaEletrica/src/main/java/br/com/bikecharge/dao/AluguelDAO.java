package br.com.bikecharge.dao;

import br.com.bikecharge.model.Aluguel;
import java.util.List;
import java.util.Optional;

// Interface para operações de Aluguel
public interface AluguelDAO {
    // Salva um novo aluguel no banco de dados
    Aluguel save(Aluguel aluguel) throws Exception;
    // Busca um aluguel pelo ID
    Optional<Aluguel> findById(Integer id) throws Exception;
    // Busca todos os aluguéis
    List<Aluguel> findAll() throws Exception;
    // Verifica se existe um aluguel ativo para uma bicicleta específica
    boolean existsActiveByBicicleta(Integer bicicletaId) throws Exception;
    // Atualiza a devolução de um aluguel
    void updateDevolucao(Aluguel aluguel) throws Exception;
}
