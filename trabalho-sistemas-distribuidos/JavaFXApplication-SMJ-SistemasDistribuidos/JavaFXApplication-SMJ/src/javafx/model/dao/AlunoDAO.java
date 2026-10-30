package javafx.model.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import javafx.model.domain.Aluno;

public class AlunoDAO {

    private Connection connection;

    public Connection getConnection() {
        return connection;
    }

    public void setConnection(Connection connection) {
        this.connection = connection;
    }

    public boolean inserir(Aluno aluno) {
        String sql = "INSERT INTO alunos(nome, cpf, data_nascimento, endereco, telefone, responsavel_legal, situacao_acesso, foto) "
                   + "VALUES(?,?,?,?,?,?,?,?)";

        try {
            PreparedStatement stmt = connection.prepareStatement(sql);

            stmt.setString(1, aluno.getNome());
            stmt.setString(2, aluno.getCpf());
            stmt.setDate(3, aluno.getDataNascimento());
            stmt.setString(4, aluno.getEndereco());
            stmt.setString(5, aluno.getTelefone());
            stmt.setString(6, aluno.getResponsavelLegal());
            stmt.setString(7, aluno.getSituacaoAcesso());
            stmt.setString(8, aluno.getFoto());

            stmt.execute();
            return true;

        } catch (SQLException ex) {
            Logger.getLogger(AlunoDAO.class.getName()).log(Level.SEVERE, null, ex);
            return false;
        }
    }

    public boolean alterar(Aluno aluno) {
        String sql = "UPDATE alunos SET nome=?, cpf=?, data_nascimento=?, endereco=?, telefone=?, "
                   + "responsavel_legal=?, situacao_acesso=?, foto=? WHERE codigo=?";

        try {
            PreparedStatement stmt = connection.prepareStatement(sql);

            stmt.setString(1, aluno.getNome());
            stmt.setString(2, aluno.getCpf());
            stmt.setDate(3, aluno.getDataNascimento());
            stmt.setString(4, aluno.getEndereco());
            stmt.setString(5, aluno.getTelefone());
            stmt.setString(6, aluno.getResponsavelLegal());
            stmt.setString(7, aluno.getSituacaoAcesso());
            stmt.setString(8, aluno.getFoto());
            stmt.setInt(9, aluno.getCodigo());

            stmt.execute();
            return true;

        } catch (SQLException ex) {
            Logger.getLogger(AlunoDAO.class.getName()).log(Level.SEVERE, null, ex);
            return false;
        }
    }

    public boolean remover(Aluno aluno) {
        String sql = "DELETE FROM alunos WHERE codigo=?";

        try {
            PreparedStatement stmt = connection.prepareStatement(sql);

            stmt.setInt(1, aluno.getCodigo());

            stmt.execute();
            return true;

        } catch (SQLException ex) {
            Logger.getLogger(AlunoDAO.class.getName()).log(Level.SEVERE, null, ex);
            return false;
        }
    }

    public List<Aluno> listar() {
        String sql = "SELECT * FROM alunos ORDER BY nome";

        List<Aluno> retorno = new ArrayList<>();

        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            ResultSet resultado = stmt.executeQuery();

            while (resultado.next()) {
                Aluno aluno = new Aluno();

                aluno.setCodigo(resultado.getInt("codigo"));
                aluno.setNome(resultado.getString("nome"));
                aluno.setCpf(resultado.getString("cpf"));
                aluno.setDataNascimento(resultado.getDate("data_nascimento"));
                aluno.setEndereco(resultado.getString("endereco"));
                aluno.setTelefone(resultado.getString("telefone"));
                aluno.setResponsavelLegal(resultado.getString("responsavel_legal"));
                aluno.setSituacaoAcesso(resultado.getString("situacao_acesso"));
                aluno.setFoto(resultado.getString("foto"));

                retorno.add(aluno);
            }

        } catch (SQLException ex) {
            Logger.getLogger(AlunoDAO.class.getName()).log(Level.SEVERE, null, ex);
        }

        return retorno;
    }

    public Aluno buscar(Aluno aluno) {
        String sql = "SELECT * FROM alunos WHERE codigo=?";

        Aluno retorno = null;

        try {
            PreparedStatement stmt = connection.prepareStatement(sql);

            stmt.setInt(1, aluno.getCodigo());

            ResultSet resultado = stmt.executeQuery();

            if (resultado.next()) {
                retorno = new Aluno();

                retorno.setCodigo(resultado.getInt("codigo"));
                retorno.setNome(resultado.getString("nome"));
                retorno.setCpf(resultado.getString("cpf"));
                retorno.setDataNascimento(resultado.getDate("data_nascimento"));
                retorno.setEndereco(resultado.getString("endereco"));
                retorno.setTelefone(resultado.getString("telefone"));
                retorno.setResponsavelLegal(resultado.getString("responsavel_legal"));
                retorno.setSituacaoAcesso(resultado.getString("situacao_acesso"));
                retorno.setFoto(resultado.getString("foto"));
            }

        } catch (SQLException ex) {
            Logger.getLogger(AlunoDAO.class.getName()).log(Level.SEVERE, null, ex);
        }

        return retorno;
    }
}