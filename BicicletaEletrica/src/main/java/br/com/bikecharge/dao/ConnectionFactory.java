package br.com.bikecharge.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConnectionFactory {

    // URL atualizada com allowPublicKeyRetrieval
    private static final String URL =
        "jdbc:mysql://localhost:3306/bikecharge?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";

    private static final String USER = "root";  // Usuário SQL
    private static final String PASS = "1234";  // Senha SQL

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver"); // Carrega o driver do MySQL
            System.out.println("Driver JDBC do MySQL carregado com sucesso.");
        } catch (ClassNotFoundException e) {
            System.err.println("Erro ao carregar driver MySQL: " + e.getMessage());
        }
    }   

    // Método para obter uma conexão com o banco de dados
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }
}
