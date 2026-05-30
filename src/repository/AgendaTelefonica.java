package repository;

import database.ConexaoDB;
import model.Contato;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

// Classe responsável por gerenciar a persistência de dados e as operações de CRUD dos contatos no banco de dados
public class AgendaTelefonica {

    // Método: responsável por adicionar um novo contato
    public void adicionarContato(Contato contato) {
        String sql = "INSERT INTO contatos (nome, telefone, email) VALUES (?, ?, ?)";

        Connection conexao = ConexaoDB.conectar();
        try {
            PreparedStatement stmt = conexao.prepareStatement(sql);
            stmt.setString(1, contato.getNome());
            stmt.setString(2, contato.getTelefone());
            stmt.setString(3, contato.getEmail());
            stmt.executeUpdate();
            System.out.println("Contato adicionado com sucesso!");
        } catch (SQLException e) {
            System.out.println("Erro ao adicionar contato: " + e.getMessage());
        } finally {
            ConexaoDB.fechar(conexao);
        }
    }

    // Método: responsável por listar todos os contatos existentes ordenados alfabeticamente
    public List<Contato> listarContatos() {
        List<Contato> lista = new ArrayList<>();
        String sql = "SELECT * FROM contatos ORDER BY nome";

        Connection conexao = ConexaoDB.conectar();
        try {
            Statement stmt = conexao.createStatement();
            ResultSet resultado = stmt.executeQuery(sql);

            while (resultado.next()) {
                Contato c = new Contato(
                        resultado.getInt("id"),
                        resultado.getString("nome"),
                        resultado.getString("telefone"),
                        resultado.getString("email")
                );
                lista.add(c);
            }
        } catch (SQLException e) {
            System.out.println("Erro ao listar contatos: " + e.getMessage());
        } finally {
            ConexaoDB.fechar(conexao);
        }
        return lista;
    }

    // Método: responsável por buscar por um contato cujo nome contenha o termo pesquisado
    public List<Contato> buscarContato(String nome) {
        List<Contato> lista = new ArrayList<>();
        String sql = "SELECT * FROM contatos WHERE nome LIKE ?";

        Connection conexao = ConexaoDB.conectar();
        try {
            PreparedStatement stmt = conexao.prepareStatement(sql);
            stmt.setString(1, "%" + nome + "%");
            ResultSet resultado = stmt.executeQuery();

            while (resultado.next()) {
                Contato c = new Contato(
                        resultado.getInt("id"),
                        resultado.getString("nome"),
                        resultado.getString("telefone"),
                        resultado.getString("email")
                );
                lista.add(c);
            }
        } catch (SQLException e) {
            System.out.println("Erro ao buscar contato: " + e.getMessage());
        } finally {
            ConexaoDB.fechar(conexao);
        }
        return lista;
    }

    // Método: responsável por atualizar dados de um contato existente com base no ID
    public void atualizarContato(Contato contato) {
        String sql = "UPDATE contatos SET nome=?, telefone=?, email=? WHERE id=?";

        Connection conexao = ConexaoDB.conectar();
        try {
            PreparedStatement stmt = conexao.prepareStatement(sql);
            stmt.setString(1, contato.getNome());
            stmt.setString(2, contato.getTelefone());
            stmt.setString(3, contato.getEmail());
            stmt.setInt(4, contato.getId());
            stmt.executeUpdate();
            System.out.println("Contato atualizado com sucesso!");
        } catch (SQLException e) {
            System.out.println("Erro ao atualizar contato: " + e.getMessage());
        } finally {
            ConexaoDB.fechar(conexao);
        }
    }

    // Método DELETE: responsável por deletar um contato existente utilizando o nome informado
    public void removerContato(String nome) {
        String sql = "DELETE FROM contatos WHERE nome = ?";

        Connection conexao = ConexaoDB.conectar();
        try {
            PreparedStatement stmt = conexao.prepareStatement(sql);
            stmt.setString(1, nome);
            int linhasAfetadas = stmt.executeUpdate();

            if (linhasAfetadas > 0) {
                System.out.println("Contato removido com sucesso!");
            } else {
                System.out.println("Nenhum contato encontrado com esse nome.");
            }
        } catch (SQLException e) {
            System.out.println("Erro ao remover contato: " + e.getMessage());
        } finally {
            ConexaoDB.fechar(conexao);
        }
    }
}