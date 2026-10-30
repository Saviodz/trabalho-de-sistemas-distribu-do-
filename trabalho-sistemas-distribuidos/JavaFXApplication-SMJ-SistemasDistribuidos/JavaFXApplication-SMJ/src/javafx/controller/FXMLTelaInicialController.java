package javafx.controller;

import java.io.IOException;
import java.net.URL;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.stage.Stage;

public class FXMLTelaInicialController {

    @FXML
    private Button buttonCadastrarAluno;

    @FXML
    private Button buttonCadastrarMotorista;

    @FXML
    private Button buttonRegistrarAcesso;

    @FXML
    private Button buttonRegistroViagem;

    @FXML
    private Button buttonGrafico;

    @FXML
    private Button buttonRelatorio;

    @FXML
    private Button buttonSair;

    @FXML
    private void handleCadastrarAluno() {
        abrirTela(
                "/javafx/view/FXMLCadastroAluno.fxml",
                "Cadastro de Alunos",
                "/javafx/view/CSSCadastroAluno.css"
        );
    }

    @FXML
    private void handleCadastrarMotorista() {
        abrirTela(
                "/javafx/view/FXMLCadastroMotorista.fxml",
                "Cadastro de Motoristas",
                "/javafx/view/CSSCadastroMotorista.css"
        );
    }

    @FXML
    private void handleRegistrarAcesso() {
        abrirTela(
                "/javafx/view/FXMLRegistroDeAcesso.fxml",
                "Registro de Acesso",
                "/javafx/view/fxmlregistrodeacesso.css"
        );
    }

    @FXML
    private void handleRegistroViagem() {
        abrirTela(
                "/javafx/view/FXMLRegistroDeViagem.fxml",
                "Registro de Viagem",
                "/javafx/view/CSSRegistroDeViagem.css"
        );
    }

    @FXML
    private void handleGrafico() {
        abrirTela(
                "/javafx/view/FXMLGrafico.fxml",
                "Gráfico - Registros de Acesso",
                "/javafx/view/fxmltelainicial.css"
        );
    }

    @FXML
    private void handleRelatorio() {
        abrirTela(
                "/javafx/view/FXMLRelatorio.fxml",
                "Relatório de Viagens",
                "/javafx/view/fxmltelainicial.css"
        );
    }

    @FXML
    private void handleConfiguracoes() {
        abrirTela(
                "/javafx/view/FXMLConfiguracoes.fxml",
                "Configurações",
                "/javafx/view/CSSConfiguracoes.css"
        );
    }

    @FXML
    private void handleMuralDeAvisos() {
        abrirTela(
                "/javafx/view/FXMLMuralDeAvisos.fxml",
                "Mural de Avisos",
                "/javafx/view/CSSMuralDeAvisos.css"
        );
    }

    @FXML
    private void handleConsultaGrpc() {
        abrirTela(
                "/javafx/view/FXMLConsultaGrpc.fxml",
                "Consulta via gRPC",
                "/javafx/view/CSSConfiguracoes.css"
        );
    }

    @FXML
    private void handleCredenciaisBlockchain() {
        abrirTela(
                "/javafx/view/FXMLCredenciaisBlockchain.fxml",
                "Credenciais Blockchain Ethereum (MetaMask — Escrita)",
                "/javafx/view/CSSConfiguracoes.css"
        );
    }

    @FXML
    private void handleVerificacaoBlockchain() {
        abrirTela(
                "/javafx/view/FXMLVerificacaoBlockchain.fxml",
                "Verificação e Auditoria Blockchain Ethereum (Leitura)",
                "/javafx/view/CSSConfiguracoes.css"
        );
    }

    @FXML
    private void handleSair() {
        Platform.exit();
    }

    private void abrirTela(String caminhoFXML, String titulo, String caminhoCSS) {
        try {
            URL urlFXML = getClass().getResource(caminhoFXML);

            if (urlFXML == null) {
                mostrarAlertaErro(
                        "Tela não encontrada",
                        "Não foi possível abrir a tela.",
                        "Arquivo não encontrado: " + caminhoFXML
                );
                return;
            }

            Parent root = FXMLLoader.load(urlFXML);
            Scene scene = new Scene(root);

            if (caminhoCSS != null) {
                URL urlCSS = getClass().getResource(caminhoCSS);

                if (urlCSS != null) {
                    scene.getStylesheets().add(urlCSS.toExternalForm());
                }
            }

            Stage stage = (Stage) buttonCadastrarAluno.getScene().getWindow();
            stage.setTitle(titulo);
            stage.setScene(scene);
            stage.show();

        } catch (IOException ex) {
            mostrarAlertaErro(
                    "Erro ao abrir tela",
                    "Ocorreu um erro ao carregar a tela.",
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