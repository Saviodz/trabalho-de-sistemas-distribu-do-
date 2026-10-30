package javafx.controller;

import java.io.IOException;
import java.net.URL;
import java.sql.Connection;
import java.util.ResourceBundle;
import java.util.logging.Level;
import java.util.logging.Logger;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.model.dao.LoginDAO;
import javafx.model.database.Database;
import javafx.model.database.DatabaseFactory;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.stage.Stage;

public class FXMLConfiguracoesController implements Initializable {

    @FXML
    private PasswordField passwordFieldSenhaAtual;

    @FXML
    private PasswordField passwordFieldNovaSenha;

    @FXML
    private PasswordField passwordFieldConfirmarSenha;

    @FXML
    private Button buttonAlterarSenha;

    @FXML
    private Button buttonVoltar;

    private final Database database = DatabaseFactory.getDatabase("postgresql");
    private Connection connection;
    private final LoginDAO loginDAO = new LoginDAO();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        connection = database.conectar();

        if (connection == null) {
            Logger.getLogger(FXMLConfiguracoesController.class.getName())
                    .log(Level.WARNING, "Não foi possível conectar ao banco PostgreSQL.");
            return;
        }

        loginDAO.setConnection(connection);
    }

    @FXML
    private void handleAlterarSenha() {
        String senhaAtual = passwordFieldSenhaAtual.getText();
        String novaSenha = passwordFieldNovaSenha.getText();
        String confirmarSenha = passwordFieldConfirmarSenha.getText();

        String errorMessage = "";

        if (senhaAtual == null || senhaAtual.trim().isEmpty()) {
            errorMessage += "Senha atual é obrigatória!\n";
        }

        if (novaSenha == null || novaSenha.trim().isEmpty()) {
            errorMessage += "Nova senha é obrigatória!\n";
        } else if (novaSenha.trim().length() < 4) {
            errorMessage += "A nova senha deve ter pelo menos 4 caracteres!\n";
        }

        if (confirmarSenha == null || confirmarSenha.trim().isEmpty()) {
            errorMessage += "Confirmação de senha é obrigatória!\n";
        } else if (!novaSenha.equals(confirmarSenha)) {
            errorMessage += "A nova senha e a confirmação não coincidem!\n";
        }

        if (!errorMessage.isEmpty()) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Erro na alteração de senha");
            alert.setHeaderText("Campos inválidos, por favor, corrija...");
            alert.setContentText(errorMessage);
            alert.show();
            return;
        }

        //alterar a senha
        boolean alterou = loginDAO.alterarSenha("admin", senhaAtual.trim(), novaSenha.trim());

        if (alterou) {
            passwordFieldSenhaAtual.setText("");
            passwordFieldNovaSenha.setText("");
            passwordFieldConfirmarSenha.setText("");

            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Configurações");
            alert.setHeaderText("Senha alterada com sucesso!");
            alert.setContentText("Sua senha foi atualizada. Use a nova senha no próximo login.");
            alert.show();
        } else {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Erro ao alterar senha");
            alert.setHeaderText("Não foi possível alterar a senha.");
            alert.setContentText(loginDAO.getMensagemErro());
            alert.show();
        }
    }

    @FXML
    private void handleButtonVoltar() {
        try {
            URL fxml = getClass().getResource("/javafx/view/FXMLTelaInicial.fxml");
            Parent root = FXMLLoader.load(fxml);
            Scene scene = new Scene(root);
            URL css = getClass().getResource("/javafx/view/fxmltelainicial.css");
            if (css != null) {
                scene.getStylesheets().add(css.toExternalForm());
            }
            Stage stage = (Stage) buttonVoltar.getScene().getWindow();
            stage.setTitle("Sistema de Transporte Escolar");
            stage.setScene(scene);
            stage.show();
        } catch (IOException ex) {
            Logger.getLogger(FXMLConfiguracoesController.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
}
