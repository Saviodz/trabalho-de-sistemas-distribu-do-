package javafx.model.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;
import javafx.model.domain.Login;

public class LoginDAO {

    private Connection connection;
    private String mensagemErro;

    public Connection getConnection() {
        return connection;
    }

    public void setConnection(Connection connection) {
        this.connection = connection;
    }
    
    public String getMensagemErro() {
        return mensagemErro;
    }

    public Login autenticar(String usuario, String senha) {
        String sql = "SELECT * FROM usuarios WHERE usuario=? AND senha=? AND ativo=true";

        Login login = null;

        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setString(1, usuario);
            stmt.setString(2, senha);

            ResultSet resultado = stmt.executeQuery();

            if (resultado.next()) {
                login = new Login();

                login.setCodigo(resultado.getInt("codigo"));
                login.setUsuario(resultado.getString("usuario"));
                login.setSenha(resultado.getString("senha"));
                login.setNome(resultado.getString("nome"));
                login.setPerfil(resultado.getString("perfil"));
                login.setAtivo(resultado.getBoolean("ativo"));
            }

        } catch (SQLException ex) {
            Logger.getLogger(LoginDAO.class.getName()).log(Level.SEVERE, null, ex);
            mensagemErro = "Erro ao autenticar usuário: " + ex.getMessage();
        }

        return login;
    }

    public boolean usuarioExiste(String usuario) {
        String sql = "SELECT codigo FROM usuarios WHERE usuario=?";

        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setString(1, usuario);

            ResultSet resultado = stmt.executeQuery();

            return resultado.next();

        } catch (SQLException ex) {
            Logger.getLogger(LoginDAO.class.getName()).log(Level.SEVERE, null, ex);
            mensagemErro = "Erro ao verificar usuário: " + ex.getMessage();
            return false;
        }
    }

    public boolean alterarSenha(String usuario, String senhaAtual, String novaSenha) {
        mensagemErro = null;
        
        // verificar senha atual
        String sqlVerificar = "SELECT codigo FROM usuarios WHERE usuario=? AND senha=?";
        try {
            PreparedStatement stmtVerificar = connection.prepareStatement(sqlVerificar);
            stmtVerificar.setString(1, usuario);
            stmtVerificar.setString(2, senhaAtual);
            ResultSet resultado = stmtVerificar.executeQuery();
            
            if (!resultado.next()) {
                mensagemErro = "Senha atual incorreta.";
                return false;
            }
        } catch (SQLException ex) {
            Logger.getLogger(LoginDAO.class.getName()).log(Level.SEVERE, null, ex);
            mensagemErro = "Erro ao verificar senha: " + ex.getMessage();
            return false;
        }
        
        // alterar a senha
        String sqlAlterar = "UPDATE usuarios SET senha=? WHERE usuario=?";
        try {
            PreparedStatement stmtAlterar = connection.prepareStatement(sqlAlterar);
            stmtAlterar.setString(1, novaSenha);
            stmtAlterar.setString(2, usuario);
            stmtAlterar.executeUpdate();
            return true;
        } catch (SQLException ex) {
            Logger.getLogger(LoginDAO.class.getName()).log(Level.SEVERE, null, ex);
            mensagemErro = "Erro ao alterar senha: " + ex.getMessage();
            return false;
        }
    }
}