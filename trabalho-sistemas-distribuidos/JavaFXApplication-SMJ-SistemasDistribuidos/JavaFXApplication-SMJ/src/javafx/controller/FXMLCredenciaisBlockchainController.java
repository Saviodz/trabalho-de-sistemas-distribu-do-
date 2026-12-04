package javafx.controller;

import java.io.IOException;
import java.net.URL;
import java.sql.Connection;
import java.util.List;
import java.util.ResourceBundle;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.blockchain.BlockchainServiceClient;
import javafx.blockchain.BlockchainServiceClient.DadosMotoristaOnChain;
import javafx.blockchain.BlockchainServiceClient.StatusBlockchain;
import javafx.model.dao.MotoristaDAO;
import javafx.model.database.Database;
import javafx.model.database.DatabaseFactory;
import javafx.model.domain.Motorista;

/**
 * Controller da Tela 1: Emissão e Gestão de Credenciais na Blockchain Ethereum.
 * Comunica-se diretamente com o servidor externo independente (servidor-blockchain).
 */
public class FXMLCredenciaisBlockchainController implements Initializable {

    @FXML private Button buttonIrVerificacao;
    @FXML private Button buttonVoltar;

    // Barra de Status / Carteira
    @FXML private Label labelIndicadorServidor;
    @FXML private ComboBox<String> comboBoxCarteira;
    @FXML private Label labelResumoKpi;

    // Card 1: Emissão
    @FXML private ComboBox<String> comboBoxPresetMotorista;
    @FXML private TextField textFieldNomeMotorista;
    @FXML private TextField textFieldCpfMotorista;
    @FXML private TextField textFieldCnhMotorista;
    @FXML private ComboBox<String> comboBoxCategoriaCnh;
    @FXML private TextField textFieldValidadeCnh;
    @FXML private TextField textFieldValidadeCurso;
    @FXML private CheckBox checkBoxSemInfracao;
    @FXML private Button buttonEmitirMotorista;

    // Card 2: Consulta e Gestão
    @FXML private TextField textFieldIdBusca;
    @FXML private VBox boxDetalheMotorista;
    @FXML private Label labelNomeConsultado;
    @FXML private Label labelBadgeStatus;
    @FXML private Label labelDadosConsultados;
    @FXML private Label labelDiagnosticoConsultado;
    @FXML private Label labelFeedbackTx;

    private boolean inicializando = false;
    private int codigoSmjAtual = 8;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        inicializando = true;

        comboBoxCarteira.setItems(FXCollections.observableArrayList(
                "CONTA_0_ADMIN (Secretaria)",
                "CONTA_1_DETRAN (Emissor CNH)",
                "CONTA_2_VISTORIADOR (INMETRO)",
                "CONTA_3_CIDADAO (Sem Papel - Revert)",
                "METAMASK (Extensão Navegador)"
        ));
        comboBoxCarteira.getSelectionModel().select(0);

        comboBoxCategoriaCnh.setItems(FXCollections.observableArrayList("D", "E", "AE", "B"));
        comboBoxCategoriaCnh.getSelectionModel().select("D");

        carregarPresets();
        inicializando = false;

        atualizarStatusServidor();
        handleBuscarMotorista();
    }

    private void carregarPresets() {
        comboBoxPresetMotorista.getItems().clear();
        comboBoxPresetMotorista.getItems().addAll(
                "SMJ #8 | André Pereira | CPF 444.555.666-77 | CNH 55443322110 | Cat. D | 2028-10-30",
                "SMJ #5 | Paulo Freitas | CPF 444.666.555-11 | CNH 11223344556 | Cat. D | 2027-11-30",
                "SMJ #3 | Carlos Magno (Cat. AE - Teste Revert) | CPF 333.222.111-99 | CNH 45612378999 | Cat. AE | 2028-05-15"
        );

        try {
            Database db = DatabaseFactory.getDatabase("postgresql");
            Connection conn = db.conectar();
            if (conn != null) {
                MotoristaDAO dao = new MotoristaDAO();
                dao.setConnection(conn);
                List<Motorista> lista = dao.listar();
                for (Motorista m : lista) {
                    comboBoxPresetMotorista.getItems().add(
                            "Banco SMJ #" + m.getCodigo() + " | " + m.getNome()
                            + " | CPF " + m.getCpf() + " | CNH " + m.getCnh()
                            + " | Cat. " + m.getCategoriaCnh() + " | " + m.getValidadeCnh()
                    );
                }
                db.desconectar(conn);
            }
        } catch (Exception e) {}
    }

    @FXML
    private void handleSelecionarPresetMotorista() {
        String sel = comboBoxPresetMotorista.getValue();
        if (sel == null) return;
        try {
            String[] partes = sel.split("\\|");
            if (partes.length >= 6) {
                String codStr = partes[0].replaceAll("\\D+", "");
                codigoSmjAtual = codStr.isEmpty() ? 8 : Integer.parseInt(codStr);
                textFieldNomeMotorista.setText(partes[1].trim());
                textFieldCpfMotorista.setText(partes[2].replace("CPF", "").trim());
                textFieldCnhMotorista.setText(partes[3].replace("CNH", "").trim());
                comboBoxCategoriaCnh.setValue(partes[4].replace("Cat.", "").trim());
                textFieldValidadeCnh.setText(partes[5].trim());
            }
        } catch (Exception e) {}
    }

    @FXML
    private void handleAtualizarEstado() {
        atualizarStatusServidor();
        handleBuscarMotorista();
    }

    private void atualizarStatusServidor() {
        new Thread(() -> {
            try {
                final StatusBlockchain st = BlockchainServiceClient.obterStatus();
                Platform.runLater(() -> {
                    if (st.online) {
                        labelIndicadorServidor.setText("● Online | " + st.accountLabel);
                        labelIndicadorServidor.setStyle("-fx-font-weight: bold; -fx-font-size: 13px; -fx-text-fill: #16A34A;");
                        labelResumoKpi.setText("Condutores: " + st.motoristasAptos + "/" + st.totalMotoristas + " aptos"
                                + " | Veículos: " + st.veiculosAptos + "/" + st.totalVeiculos + " aptos");
                        if (st.accountLabel != null && st.accountLabel.startsWith("MetaMask")) {
                            inicializando = true;
                            comboBoxCarteira.getSelectionModel().select(4);
                            inicializando = false;
                        }
                    } else {
                        labelIndicadorServidor.setText("● Servidor: Offline (Inicie o servidor em servidor-blockchain)");
                        labelIndicadorServidor.setStyle("-fx-font-weight: bold; -fx-font-size: 13px; -fx-text-fill: #DC2626;");
                        labelResumoKpi.setText("Aguardando servidor iniciar...");
                    }
                });
            } catch (Exception ex) {
                Platform.runLater(() -> {
                    labelIndicadorServidor.setText("● Servidor: Offline (Inicie o servidor em servidor-blockchain)");
                    labelIndicadorServidor.setStyle("-fx-font-weight: bold; -fx-font-size: 13px; -fx-text-fill: #DC2626;");
                });
            }
        }).start();
    }

    @FXML
    private void handleTrocarCarteira() {
        if (inicializando) return;
        String sel = comboBoxCarteira.getValue();
        if (sel == null) return;
        final String modo = sel.split(" ")[0].trim();
        new Thread(() -> {
            try {
                BlockchainServiceClient.selecionarCarteira(modo);
                Platform.runLater(this::atualizarStatusServidor);
            } catch (Exception ignored) {}
        }).start();
    }

    @FXML
    private void handleAbrirMetaMask() {
        try {
            BlockchainServiceClient.abrirPonteMetaMask();
        } catch (Exception ex) {
            mostrarAlerta("MetaMask", "Ponte MetaMask", "Abra no navegador: http://localhost:3001/metamask");
        }
    }

    @FXML
    private void handleEmitirMotorista() {
        final String nome = textFieldNomeMotorista.getText().trim();
        final String cpf = textFieldCpfMotorista.getText().trim();
        final String cnh = textFieldCnhMotorista.getText().trim();
        final String cat = comboBoxCategoriaCnh.getValue();
        final String valCnh = textFieldValidadeCnh.getText().trim();
        final String valCurso = textFieldValidadeCurso.getText().trim();
        final boolean semInf = checkBoxSemInfracao.isSelected();

        String carteiraSel = comboBoxCarteira.getValue();
        if (carteiraSel != null && carteiraSel.startsWith("METAMASK")) {
            labelFeedbackTx.setText("Aguardando confirmação da transação no popup do MetaMask...");
        } else {
            labelFeedbackTx.setText("Enviando transação para a rede Ethereum...");
        }
        new Thread(() -> {
            try {
                final String res = BlockchainServiceClient.cadastrarMotorista(
                        codigoSmjAtual, nome, cpf, cnh, cat, valCnh, valCurso, semInf
                );
                Platform.runLater(() -> {
                    labelFeedbackTx.setText(res.replace("SUCESSO|", ""));
                    atualizarStatusServidor();
                    handleBuscarMotorista();
                });
            } catch (Exception ex) {
                Platform.runLater(() -> labelFeedbackTx.setText("Erro: " + ex.getMessage()));
            }
        }).start();
    }

    @FXML
    private void handleBuscarMotorista() {
        int id = 1;
        try {
            id = Integer.parseInt(textFieldIdBusca.getText().trim());
        } catch (Exception ignored) {}

        final int idBusca = id;
        new Thread(() -> {
            try {
                final DadosMotoristaOnChain m = BlockchainServiceClient.consultarMotorista(idBusca);
                Platform.runLater(() -> {
                    if (m != null) {
                        labelNomeConsultado.setText(m.nome + " (ID #" + m.id + ")");
                        labelDadosConsultados.setText("Categoria: " + m.categoria + " | CNH até: " + m.validadeCnh + " | Curso: " + m.validadeCurso);
                        labelDiagnosticoConsultado.setText("Diagnóstico CTB: " + m.motivo);

                        if (m.apto) {
                            labelBadgeStatus.setText("● CREDENCIAL ATIVA");
                            labelBadgeStatus.setStyle("-fx-background-color: #DCFCE7; -fx-text-fill: #166534; -fx-font-weight: bold; -fx-font-size: 11px; -fx-padding: 4 10 4 10; -fx-background-radius: 12px;");
                        } else {
                            labelBadgeStatus.setText("● " + m.situacao);
                            labelBadgeStatus.setStyle("-fx-background-color: #FEE2E2; -fx-text-fill: #991B1B; -fx-font-weight: bold; -fx-font-size: 11px; -fx-padding: 4 10 4 10; -fx-background-radius: 12px;");
                        }
                    } else {
                        labelNomeConsultado.setText("Motorista #" + idBusca + " não encontrado");
                        labelDadosConsultados.setText("Nenhum registro on-chain localizado.");
                        labelDiagnosticoConsultado.setText("-");
                        labelBadgeStatus.setText("● INEXISTENTE");
                        labelBadgeStatus.setStyle("-fx-background-color: #F1F5F9; -fx-text-fill: #64748B; -fx-font-weight: bold; -fx-font-size: 11px; -fx-padding: 4 10 4 10; -fx-background-radius: 12px;");
                    }
                });
            } catch (Exception ignored) {}
        }).start();
    }

    @FXML
    private void handleSuspenderMotorista() {
        executarAcao("SUSPENDER", "Suspensão temporária pelo sistema administrativo");
    }

    @FXML
    private void handleRenovarMotorista() {
        executarAcao("RENOVAR", "Credencial renovada com nova validade");
    }

    @FXML
    private void handleRevogarMotorista() {
        executarAcao("REVOGAR", "Credencial revogada definitivamente por infração gravíssima");
    }

    private void executarAcao(final String acao, final String motivo) {
        int id = 1;
        try {
            id = Integer.parseInt(textFieldIdBusca.getText().trim());
        } catch (Exception ignored) {}

        final int idFinal = id;
        String carteiraSel = comboBoxCarteira.getValue();
        if (carteiraSel != null && carteiraSel.startsWith("METAMASK")) {
            labelFeedbackTx.setText("Aguardando assinatura de " + acao + " no popup do MetaMask...");
        } else {
            labelFeedbackTx.setText("Executando " + acao + " na Blockchain...");
        }
        new Thread(() -> {
            try {
                final String res = BlockchainServiceClient.alterarStatusMotorista(idFinal, acao, motivo);
                Platform.runLater(() -> {
                    labelFeedbackTx.setText(res.replace("SUCESSO|", ""));
                    handleBuscarMotorista();
                    atualizarStatusServidor();
                });
            } catch (Exception ex) {
                Platform.runLater(() -> labelFeedbackTx.setText("Erro: " + ex.getMessage()));
            }
        }).start();
    }

    @FXML
    private void handleIrVerificacao() {
        navegarPara("/javafx/view/FXMLVerificacaoBlockchain.fxml", "Verificação Pública de Embarque Escolar");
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
            mostrarAlerta("Erro", "Falha ao abrir tela", ex.getMessage());
        }
    }

    private void mostrarAlerta(String titulo, String cabecalho, String conteudo) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titulo);
        alert.setHeaderText(cabecalho);
        alert.setContentText(conteudo);
        alert.show();
    }
}
