package javafx.model.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import javafx.model.domain.Motorista;

public class MotoristaDAO {

    private Connection connection;

    public Connection getConnection() {
        return connection;
    }

    public void setConnection(Connection connection) {
        this.connection = connection;
    }

    public boolean inserir(Motorista motorista) {
        String sql = "INSERT INTO motoristas(nome, cpf, cnh, validade_cnh, categoria_cnh, telefone, situacao) VALUES(?,?,?,?,?,?,?)";
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setString(1, motorista.getNome());
            stmt.setString(2, motorista.getCpf());
            stmt.setString(3, motorista.getCnh());
            stmt.setDate(4, motorista.getValidadeCnh());
            stmt.setString(5, motorista.getCategoriaCnh());
            stmt.setString(6, motorista.getTelefone());
            stmt.setString(7, motorista.getSituacao());
            stmt.execute();
            return true;
        } catch (SQLException ex) {
            Logger.getLogger(MotoristaDAO.class.getName()).log(Level.SEVERE, null, ex);
            return false;
        }
    }

    public boolean alterar(Motorista motorista) {
        String sql = "UPDATE motoristas SET nome=?, cpf=?, cnh=?, validade_cnh=?, categoria_cnh=?, telefone=?, situacao=? WHERE codigo=?";
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setString(1, motorista.getNome());
            stmt.setString(2, motorista.getCpf());
            stmt.setString(3, motorista.getCnh());
            stmt.setDate(4, motorista.getValidadeCnh());
            stmt.setString(5, motorista.getCategoriaCnh());
            stmt.setString(6, motorista.getTelefone());
            stmt.setString(7, motorista.getSituacao());
            stmt.setInt(8, motorista.getCodigo());
            stmt.execute();
            return true;
        } catch (SQLException ex) {
            Logger.getLogger(MotoristaDAO.class.getName()).log(Level.SEVERE, null, ex);
            return false;
        }
    }

    public boolean remover(Motorista motorista) {
        String sql = "DELETE FROM motoristas WHERE codigo=?";
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, motorista.getCodigo());
            stmt.execute();
            return true;
        } catch (SQLException ex) {
            Logger.getLogger(MotoristaDAO.class.getName()).log(Level.SEVERE, null, ex);
            return false;
        }
    }

    public List<Motorista> listar() {
        String sql = "SELECT * FROM motoristas ORDER BY nome";
        List<Motorista> retorno = new ArrayList<>();
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            ResultSet resultado = stmt.executeQuery();
            while (resultado.next()) {
                Motorista motorista = new Motorista();
                motorista.setCodigo(resultado.getInt("codigo"));
                motorista.setNome(resultado.getString("nome"));
                motorista.setCpf(resultado.getString("cpf"));
                motorista.setCnh(resultado.getString("cnh"));
                motorista.setValidadeCnh(resultado.getDate("validade_cnh"));
                motorista.setCategoriaCnh(resultado.getString("categoria_cnh"));
                motorista.setTelefone(resultado.getString("telefone"));
                motorista.setSituacao(resultado.getString("situacao"));
                retorno.add(motorista);
            }
        } catch (SQLException ex) {
            Logger.getLogger(MotoristaDAO.class.getName()).log(Level.SEVERE, null, ex);
        }
        return retorno;
    }

    public Motorista buscar(Motorista motorista) {
        String sql = "SELECT * FROM motoristas WHERE codigo=?";
        Motorista retorno = null;
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, motorista.getCodigo());
            ResultSet resultado = stmt.executeQuery();
            if (resultado.next()) {
                retorno = new Motorista();
                retorno.setCodigo(resultado.getInt("codigo"));
                retorno.setNome(resultado.getString("nome"));
                retorno.setCpf(resultado.getString("cpf"));
                retorno.setCnh(resultado.getString("cnh"));
                retorno.setValidadeCnh(resultado.getDate("validade_cnh"));
                retorno.setCategoriaCnh(resultado.getString("categoria_cnh"));
                retorno.setTelefone(resultado.getString("telefone"));
                retorno.setSituacao(resultado.getString("situacao"));
            }
        } catch (SQLException ex) {
            Logger.getLogger(MotoristaDAO.class.getName()).log(Level.SEVERE, null, ex);
        }
        return retorno;
    }
}