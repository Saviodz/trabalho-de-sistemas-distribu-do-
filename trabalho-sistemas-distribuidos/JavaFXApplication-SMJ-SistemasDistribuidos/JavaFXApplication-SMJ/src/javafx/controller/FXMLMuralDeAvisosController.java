package javafx.controller;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

import javafx.application.Platform;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.stage.Stage;

import sockets.thread.AvisoGrupo;
import sockets.thread.ContadorGrupo;
import sockets.thread.RespostaMural;

public class FXMLMuralDeAvisosController implements Initializable {

    private static final String SERVIDOR_HOST = "localhost";
    private static final int SERVIDOR_PORTA = 12345;

    @FXML
    private Button buttonVoltar;

    @FXML
    private ComboBox<String> comboGrupo;

    @FXML
    private Button buttonConectar;

    @FXML
    private Label labelGrupoAtual;

    @FXML
    private Label labelGrupoTema;

    @FXML
    private Label labelStatusTitulo;

    @FXML
    private Label labelStatusDetalhe;

    @FXML
    private Label labelStatusConexao;

    @FXML
    private TableView<ContadorGrupo> tableRanking;

    @FXML
    private TableColumn<ContadorGrupo, Number> colPos;

    @FXML
    private TableColumn<ContadorGrupo, String> colGrupo;

    @FXML
    private TableColumn<ContadorGrupo, Number> colAcessos;

    @FXML
    private Label labelDestaqueTitulo;

    @FXML
    private Label labelDestaqueMensagem;

    @FXML
    private Label labelDestaqueTimestamp;

    @FXML
    private Label labelDestaqueCounter;

    @FXML
    private ListView<String> listMensagens;

    private List<AvisoGrupo> avisosGrupo;
    private volatile boolean threadRodando = false;
    private Thread threadDestaque;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        ObservableList<String> opcoes = FXCollections.observableArrayList();
        for (int i = 1; i <= 10; i++) {
            opcoes.add("Grupo " + i);
        }
        comboGrupo.setItems(opcoes);
        comboGrupo.getSelectionModel().selectFirst();

        colPos.setCellValueFactory(cellData -> {
            int index = tableRanking.getItems().indexOf(cellData.getValue()) + 1;
            return new SimpleIntegerProperty(index);
        });

        colGrupo.setCellValueFactory(cellData -> {
            ContadorGrupo cg = cellData.getValue();
            return new SimpleStringProperty(cg.getIdGrupo() + " - " + cg.getNomeGrupo());
        });

        colAcessos.setCellValueFactory(cellData ->
                new SimpleIntegerProperty(cellData.getValue().getQuantidadeUtilizacoes()));
    }

    @FXML
    private void handleConectar() {
        int selectedIndex = comboGrupo.getSelectionModel().getSelectedIndex();
        if (selectedIndex < 0) {
            mostrarAlerta("Atenção", "Selecione um grupo", "Por favor, selecione um grupo no ComboBox.");
            return;
        }

        int idGrupo = selectedIndex + 1;

        pararThreadDestaque();

        labelStatusTitulo.setText("Conectando via Socket...");
        labelStatusDetalhe.setText("Enviando requisição ao servidor na porta " + SERVIDOR_PORTA + "...");
        labelStatusConexao.setText("\u25CF Conectando...");
        labelStatusConexao.getStyleClass().setAll("label", "status-offline");
        buttonConectar.setDisable(true);

        Thread threadConexao = new Thread(() -> {
            try (
                Socket socket = new Socket(SERVIDOR_HOST, SERVIDOR_PORTA);
                ObjectOutputStream saida = new ObjectOutputStream(socket.getOutputStream());
                ObjectInputStream entrada = new ObjectInputStream(socket.getInputStream())
            ) {
                saida.writeObject(idGrupo);
                saida.flush();

                RespostaMural resposta = (RespostaMural) entrada.readObject();

                Platform.runLater(() -> preencherTela(resposta));
            } catch (Exception ex) {
                Platform.runLater(() -> {
                    mostrarAlerta("Erro de Conexão", "Não foi possível conectar ao servidor de sockets",
                            "Verifique se o Servidor.java está rodando em "
                            + SERVIDOR_HOST + ":" + SERVIDOR_PORTA
                            + "\n\nDetalhes: " + ex.getMessage());
                    resetarStatus();
                });
            }
        });

        threadConexao.setDaemon(true);
        threadConexao.setName("Thread-Socket-Mural");
        threadConexao.start();
    }

    private void preencherTela(RespostaMural resposta) {
        labelGrupoAtual.setText("Grupo atual: " + resposta.getIdGrupo() + " - " + resposta.getNomeGrupo());
        labelGrupoTema.setText("Tema carregado: " + resposta.getNomeGrupo());
        labelStatusTitulo.setText("Mensagens carregadas (via Socket)");
        labelStatusDetalhe.setText("Dados recebidos em: " + resposta.getUltimaAtualizacao());
        labelStatusConexao.setText("\u25CF Conectado (Socket)");
        labelStatusConexao.getStyleClass().setAll("label", "status-online");
        buttonConectar.setDisable(false);

        if (resposta.getRanking() != null) {
            ObservableList<ContadorGrupo> rankingData = FXCollections.observableArrayList(resposta.getRanking());
            tableRanking.setItems(rankingData);
        }

        avisosGrupo = resposta.getAvisosGrupo();
        if (avisosGrupo != null && !avisosGrupo.isEmpty()) {
            ObservableList<String> mensagensFormatadas = FXCollections.observableArrayList();
            for (AvisoGrupo aviso : avisosGrupo) {
                mensagensFormatadas.add(
                        aviso.getTimestamp() + " - " + aviso.getTitulo() + ": " + aviso.getMensagem()
                );
            }
            listMensagens.setItems(mensagensFormatadas);

            labelDestaqueCounter.setText(avisosGrupo.size() + " avisos recebidos");
            exibirAvisoDestaque(0);
            iniciarThreadDestaque();
        } else {
            listMensagens.setItems(FXCollections.observableArrayList("Nenhuma mensagem disponível."));
            labelDestaqueTitulo.setText("Sem avisos");
            labelDestaqueMensagem.setText("Nenhuma mensagem disponível para este grupo.");
            labelDestaqueTimestamp.setText("");
            labelDestaqueCounter.setText("0 avisos recebidos");
        }
    }

    private void exibirAvisoDestaque(int indice) {
        if (avisosGrupo == null || avisosGrupo.isEmpty()) return;

        AvisoGrupo aviso = avisosGrupo.get(indice);
        labelDestaqueTitulo.setText(aviso.getTitulo());
        labelDestaqueMensagem.setText(aviso.getMensagem());
        labelDestaqueTimestamp.setText("Recebido em " + aviso.getTimestamp());
    }

    private void iniciarThreadDestaque() {
        threadRodando = true;

        threadDestaque = new Thread(() -> {
            int indice = 0;

            while (threadRodando && avisosGrupo != null && !avisosGrupo.isEmpty()) {
                try {
                    Thread.sleep(4000);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }

                if (!threadRodando) break;

                indice = (indice + 1) % avisosGrupo.size();
                final int indiceFinal = indice;

                Platform.runLater(() -> exibirAvisoDestaque(indiceFinal));
            }
        });

        threadDestaque.setDaemon(true);
        threadDestaque.setName("Thread-Destaque-Mural");
        threadDestaque.start();
    }

    private void pararThreadDestaque() {
        threadRodando = false;
        if (threadDestaque != null) {
            threadDestaque.interrupt();
            threadDestaque = null;
        }
    }

    private void resetarStatus() {
        labelStatusTitulo.setText("Erro na conexão");
        labelStatusDetalhe.setText("Não foi possível obter dados do servidor de sockets");
        labelStatusConexao.setText("\u25CF Desconectado");
        labelStatusConexao.getStyleClass().setAll("label", "status-offline");
        buttonConectar.setDisable(false);
    }

    @FXML
    private void handleVoltar() {
        pararThreadDestaque();

        try {
            URL urlFXML = getClass().getResource("/javafx/view/FXMLTelaInicial.fxml");

            if (urlFXML == null) {
                mostrarAlerta("Erro", "Tela não encontrada",
                        "Arquivo não encontrado: /javafx/view/FXMLTelaInicial.fxml");
                return;
            }

            Parent root = FXMLLoader.load(urlFXML);
            Scene scene = new Scene(root);

            URL urlCSS = getClass().getResource("/javafx/view/fxmltelainicial.css");
            if (urlCSS != null) {
                scene.getStylesheets().add(urlCSS.toExternalForm());
            }

            Stage stage = (Stage) buttonVoltar.getScene().getWindow();
            stage.setTitle("Sistema de Transporte Escolar");
            stage.setScene(scene);
            stage.show();

        } catch (IOException ex) {
            mostrarAlerta("Erro", "Erro ao voltar",
                    "Ocorreu um erro ao retornar à tela inicial: " + ex.getMessage());
        }
    }

    private void mostrarAlerta(String titulo, String cabecalho, String conteudo) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(titulo);
        alert.setHeaderText(cabecalho);
        alert.setContentText(conteudo);
        alert.show();
    }
}
