package javafx.controller;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.blockchain.BlockchainServiceClient;
import javafx.blockchain.BlockchainServiceClient.ResultadoEmbarque;

/**
 * Controller limpo e intuitivo da Tela 2 do Trabalho 2:
 * Verificação Pública de Embarque Escolar na Blockchain Ethereum.
 */
public class FXMLVerificacaoBlockchainController implements Initializable {

    @FXML private Button buttonIrEmissao;
    @FXML private Button buttonVoltar;
    @FXML private Button buttonVerificar;

    // Campos de busca
    @FXML private TextField textFieldMotoristaId;
    @FXML private TextField textFieldPlaca;

    // Card de Veredito
    @FXML private VBox cardVeredito;
    @FXML private Label labelIconeVeredito;
    @FXML private Label labelTituloVeredito;
    @FXML private Label labelSubtituloVeredito;
    @FXML private Label labelIconeMotorista;
    @FXML private Label labelTextoMotorista;
    @FXML private Label labelIconeVeiculo;
    @FXML private Label labelTextoVeiculo;
    @FXML private Label labelIconeVinculo;
    @FXML private Label labelTextoVinculo;

    // Conferência LGPD
    @FXML private TextField textFieldCpfLgpd;
    @FXML private TextField textFieldCnhLgpd;
    @FXML private Label labelResultadoLgpd;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        executarConsulta(1, "ABC-1234", "111.222.333-44", "12345678900");
    }

    @FXML
    private void handleVerificarEmbarque() {
        int id = 1;
        try {
            id = Integer.parseInt(textFieldMotoristaId.getText().trim());
        } catch (Exception ignored) {}
        String placa = textFieldPlaca.getText().trim().toUpperCase();
        executarConsulta(id, placa, null, null);
    }

    @FXML
    private void handleCenario1Apto() {
        executarConsulta(1, "ABC-1234", "111.222.333-44", "12345678900");
    }

    @FXML
    private void handleCenario2Suspenso() {
        executarConsulta(2, "ABC-1234", "222.333.444-55", "23456789011");
    }

    @FXML
    private void handleCenario3Vencido() {
        executarConsulta(3, "XYZ-5678", "333.444.555-66", "34567890122");
    }

    @FXML
    private void handleCenario4Revogado() {
        executarConsulta(4, "ABC-1234", "444.555.666-77", "45678901233");
    }

    private void executarConsulta(final int id, final String placa, final String cpfSug, final String cnhSug) {
        textFieldMotoristaId.setText(String.valueOf(id));
        textFieldPlaca.setText(placa);
        if (cpfSug != null) textFieldCpfLgpd.setText(cpfSug);
        if (cnhSug != null) textFieldCnhLgpd.setText(cnhSug);

        labelTituloVeredito.setText("CONSULTANDO BLOCKCHAIN ETHEREUM...");
        labelSubtituloVeredito.setText("Verificando credenciais de motorista, veículo e vínculo operacional...");

        new Thread(() -> {
            try {
                final ResultadoEmbarque res = BlockchainServiceClient.verificarEmbarque(id, placa);
                Platform.runLater(() -> {
                    if (res.apto) {
                        cardVeredito.setStyle("-fx-background-color: #F0FDF4; -fx-border-color: #86EFAC; -fx-border-radius: 10px; -fx-background-radius: 10px; -fx-padding: 24px; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.04), 8, 0, 0, 2);");
                        labelIconeVeredito.setText("✔");
                        labelIconeVeredito.setStyle("-fx-font-size: 28px; -fx-text-fill: #166534; -fx-font-weight: bold;");
                        labelTituloVeredito.setText("EMBARQUE ESCOLAR AUTORIZADO");
                        labelTituloVeredito.setStyle("-fx-font-size: 19px; -fx-font-weight: bold; -fx-text-fill: #166534;");
                        labelSubtituloVeredito.setText(res.resumo);
                        labelSubtituloVeredito.setStyle("-fx-font-size: 13px; -fx-text-fill: #14532D;");
                    } else {
                        cardVeredito.setStyle("-fx-background-color: #FEF2F2; -fx-border-color: #FCA5A5; -fx-border-radius: 10px; -fx-background-radius: 10px; -fx-padding: 24px; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.04), 8, 0, 0, 2);");
                        labelIconeVeredito.setText("✖");
                        labelIconeVeredito.setStyle("-fx-font-size: 28px; -fx-text-fill: #991B1B; -fx-font-weight: bold;");
                        labelTituloVeredito.setText("EMBARQUE BLOQUEADO / IRREGULAR");
                        labelTituloVeredito.setStyle("-fx-font-size: 19px; -fx-font-weight: bold; -fx-text-fill: #991B1B;");
                        labelSubtituloVeredito.setText(res.resumo);
                        labelSubtituloVeredito.setStyle("-fx-font-size: 13px; -fx-text-fill: #7F1D1D;");
                    }

                    // Condutor
                    if (res.motoristaOk) {
                        labelIconeMotorista.setText("✔");
                        labelIconeMotorista.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #166534;");
                        labelTextoMotorista.setText(res.motoristaNome + " — CNH e Curso CONTRAN regulares perante o CTB Art. 138");
                    } else {
                        labelIconeMotorista.setText("✖");
                        labelIconeMotorista.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #991B1B;");
                        labelTextoMotorista.setText(res.motoristaNome + " — " + res.motoristaDetalhe);
                    }

                    // Veículo
                    if (res.veiculoOk) {
                        labelIconeVeiculo.setText("✔");
                        labelIconeVeiculo.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #166534;");
                        labelTextoVeiculo.setText(res.veiculoModelo + " (" + placa + ") — Vistoria em dia com tacógrafo e cintos aprovados");
                    } else {
                        labelIconeVeiculo.setText("✖");
                        labelIconeVeiculo.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #991B1B;");
                        labelTextoVeiculo.setText(res.veiculoModelo + " (" + placa + ") — " + res.veiculoDetalhe);
                    }

                    // Vínculo
                    if (res.vinculoOk) {
                        labelIconeVinculo.setText("✔");
                        labelIconeVinculo.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #166534;");
                        labelTextoVinculo.setText("Condutor formalmente vinculado a este veículo para a rota escolar");
                    } else {
                        labelIconeVinculo.setText("✖");
                        labelIconeVinculo.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #991B1B;");
                        labelTextoVinculo.setText("Sem vínculo operacional ativo entre o condutor e o veículo informado");
                    }
                });
            } catch (Exception ex) {
                Platform.runLater(() -> {
                    labelTituloVeredito.setText("SERVIDOR BLOCKCHAIN OFFLINE");
                    labelSubtituloVeredito.setText("Certifique-se de que o servidor-blockchain está em execução (Porta 3001).");
                });
            }
        }).start();
    }

    @FXML
    private void handleVerificarLgpd() {
        int id = 1;
        try {
            id = Integer.parseInt(textFieldMotoristaId.getText().trim());
        } catch (Exception ignored) {}

        final int idFinal = id;
        final String cpf = textFieldCpfLgpd.getText().trim();
        final String cnh = textFieldCnhLgpd.getText().trim();

        labelResultadoLgpd.setText("Validando hash na Blockchain...");
        new Thread(() -> {
            try {
                final boolean[] ok = BlockchainServiceClient.verificarLgpd(idFinal, cpf, cnh);
                Platform.runLater(() -> {
                    if (ok[0] && ok[1]) {
                        labelResultadoLgpd.setText("✔ Documentos autênticos! Os números conferem com os hashes da Blockchain.");
                        labelResultadoLgpd.setStyle("-fx-font-weight: bold; -fx-font-size: 12px; -fx-text-fill: #166534;");
                    } else {
                        labelResultadoLgpd.setText("✖ Documento divergente. Não coincide com o hash gravado na Blockchain.");
                        labelResultadoLgpd.setStyle("-fx-font-weight: bold; -fx-font-size: 12px; -fx-text-fill: #991B1B;");
                    }
                });
            } catch (Exception ex) {
                Platform.runLater(() -> labelResultadoLgpd.setText("Erro ao validar: " + ex.getMessage()));
            }
        }).start();
    }

    @FXML
    private void handleIrEmissao() {
        navegarPara("/javafx/view/FXMLCredenciaisBlockchain.fxml", "Credenciais de Transporte Escolar (Blockchain)");
    }

    @FXML
    private void handleVoltar() {
        navegarPara("/javafx/view/FXMLTelaInicial.fxml", "Sistema de Transporte Escolar");
    }

    private void navegarPara(String fxml, String titulo) {
        try {
            URL urlFXML = getClass().getResource(fxml);
            Parent root = FXMLLoader.load(urlFXML);
            Scene scene = new Scene(root);
            URL urlCSS = getClass().getResource("/javafx/view/fxmltelainicial.css");
            if (urlCSS != null) scene.getStylesheets().add(urlCSS.toExternalForm());
            Stage stage = (Stage) buttonVoltar.getScene().getWindow();
            stage.setTitle(titulo);
            stage.setScene(scene);
            stage.show();
        } catch (IOException ex) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Erro");
            alert.setHeaderText("Falha ao abrir tela");
            alert.setContentText(ex.getMessage());
            alert.show();
        }
    }
}
