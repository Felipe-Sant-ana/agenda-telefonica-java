package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

// Classe responsável pelo gerenciamento da conexão com o banco de dados MySQL
public class ConexaoDB {

    // Configurações de acesso ao banco de dados local
    private static final String URL = "jdbc:mysql://localhost:3306/agenda_telefonica";
    private static final String USUARIO = "root";
    private static final String SENHA = "sua_senha_aqui";

    // Estabelece uma nova conexão com o banco de dados configurado
    public static Connection conectar() {
        Connection conexao = null;
        try {
            conexao = DriverManager.getConnection(URL, USUARIO, SENHA);
            System.out.println("Conexão com o banco bem-sucedida!");
        } catch (SQLException e) {
            System.out.println("Erro ao conectar: " + e.getMessage());
        }
        return conexao;
    }

    // Encerra a conexão com o banco de dados de forma segura, se ela estiver ativa.
    public static void fechar(Connection conexao) {
        if (conexao != null) {
            try {
                conexao.close();
            } catch (SQLException e) {
                System.out.println("Erro ao fechar conexão: " + e.getMessage());
            }
        }
    }
}