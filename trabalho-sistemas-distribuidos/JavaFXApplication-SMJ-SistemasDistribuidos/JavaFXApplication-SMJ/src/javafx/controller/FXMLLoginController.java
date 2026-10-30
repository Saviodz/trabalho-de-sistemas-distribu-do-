package javafx.controller;

import java.io.IOException;
import java.net.URL;
import java.sql.Connection;
import java.util.ResourceBundle;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.model.dao.LoginDAO;
import javafx.model.database.Database;
import javafx.model.database.DatabaseFactory;
import javafx.model.domain.Login;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class FXMLLoginController implements Initializable {

    @FXML
    private TextField textFieldUsuario;

    @FXML
    private PasswordField passwordFieldSenha;

    @FXML
    private CheckBox checkBoxLembrar;

    @FXML
    private Button buttonEntrar;

    @FXML
    private Button buttonSair;

    private final Database database = DatabaseFactory.getDatabase("postgresql");
    private Connection connection;
    private final LoginDAO loginDAO = new LoginDAO();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        if (buttonEntrar != null) {
            buttonEntrar.setDefaultButton(true);
        }

        if (textFieldUsuario != null && passwordFieldSenha != null) {
            textFieldUsuario.setOnAction(e -> {
                if (passwordFieldSenha.getText() == null || passwordFieldSenha.getText().trim().isEmpty()) {
                    passwordFieldSenha.requestFocus();
                } else {
                    handleButtonEntrar();
                }
            });

            passwordFieldSenha.setOnAction(e -> handleButtonEntrar());
        }

        connection = database.conectar();

        if (connection == null) {
            mostrarAlertaErro(
                    "Erro de conexão",
                    "Não foi possível conectar ao banco PostgreSQL.",
                    "Verifique se o PostgreSQL está iniciado, se o banco SMJ-POO existe, se a senha é 1234 e se o driver JDBC foi adicionado."
            );
            return;
        }

        loginDAO.setConnection(connection);
    }

    @FXML
    private void handleButtonEntrar() {
        if (validouCampos()) {
            String usuario = textFieldUsuario.getText().trim();
            String senha = passwordFieldSenha.getText().trim();

            Login login = loginDAO.autenticar(usuario, senha);

            if (login != null) {
                abrirTelaInicial();
            } else {
                mostrarAlertaErro(
                        "Falha no login",
                        "Usuário ou senha inválidos.",
                        "Verifique os dados informados ou confirme se o usuário está ativo."
                );
            }
        }
    }

    @FXML
    private void handleButtonSair() {
        Platform.exit();
    }

    private boolean validouCampos() {
        String errorMessage = "";

        if (textFieldUsuario.getText() == null || textFieldUsuario.getText().trim().isEmpty()) {
            errorMessage += "Usuário é obrigatório!\n";
        }

        if (passwordFieldSenha.getText() == null || passwordFieldSenha.getText().trim().isEmpty()) {
            errorMessage += "Senha é obrigatória!\n";
        }

        if (errorMessage.isEmpty()) {
            return true;
        } else {
            mostrarAlertaErro(
                    "Erro no login",
                    "Campos obrigatórios não preenchidos.",
                    errorMessage
            );
            return false;
        }
    }

    private void abrirTelaInicial() {
        try {
            URL fxml = getClass().getResource("/javafx/view/FXMLTelaInicial.fxml");

            if (fxml == null) {
                mostrarAlertaErro(
                        "Tela não encontrada",
                        "Não foi possível abrir a tela inicial.",
                        "Arquivo não encontrado: /javafx/view/FXMLTelaInicial.fxml"
                );
                return;
            }

            Parent root = FXMLLoader.load(fxml);
            Scene scene = new Scene(root, 1200, 720);

            URL css = getClass().getResource("/javafx/view/fxmltelainicial.css");

            if (css != null) {
                scene.getStylesheets().add(css.toExternalForm());
            }

            Stage stage = (Stage) buttonEntrar.getScene().getWindow();
            stage.setTitle("Sistema de Transporte Escolar");
            stage.setScene(scene);
            stage.setMinWidth(1100);
            stage.setMinHeight(650);
            stage.show();

        } catch (IOException ex) {
            mostrarAlertaErro(
                    "Erro ao abrir tela",
                    "Não foi possível carregar a tela inicial.",
                    ex.getMessage()
            );
        }
    }

    private void mostrarAlertaErro(String titulo, String cabecalho, String conteudo) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(titulo);
        alert.setHeaderText(cabecalho);
        alert.setContentText(conteudo);
        alert.show();
    }
}