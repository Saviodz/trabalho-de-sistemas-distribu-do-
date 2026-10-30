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
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import io.grpc.StatusRuntimeException;
import smj.grpc.ViagemServiceGrpc;
import smj.grpc.ViagemRequest;
import smj.grpc.ViagemDetalhadaResponse;
import smj.grpc.AcessoAluno;
import smj.grpc.AlunoRequest;
import smj.grpc.AlunoResponse;
import smj.grpc.MotoristaRequest;
import smj.grpc.MotoristaResponse;
import smj.grpc.ViagemResumo;

public class FXMLConsultaGrpcController implements Initializable {

    private static final String GRPC_HOST = "localhost";
    private static final int GRPC_PORT = 50051;

    @FXML private TextField textFieldCodigo;
    @FXML private Button buttonConsultarViagem;
    @FXML private Button buttonConsultarAluno;
    @FXML private Button buttonConsultarMotorista;
    @FXML private Button buttonVoltar;
    @FXML private Button buttonLimpar;
    @FXML private TextArea textAreaResultado;
    @FXML private Label labelStatus;
    @FXML private Label labelTipoConsulta;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        textAreaResultado.setEditable(false);
        textAreaResultado.setWrapText(true);
        labelStatus.setText("Pronto. Informe um código e selecione o tipo de consulta.");
        labelTipoConsulta.setText("");
    }

    @FXML
    private void handleConsultarViagem() {
        int codigo = obterCodigo();
        if (codigo < 0) return;

        labelTipoConsulta.setText("Consulta: Viagem Detalhada");
        desabilitarBotoes(true);
        labelStatus.setText("Consultando viagem " + codigo + " via gRPC...");

        new Thread(() -> {
            ManagedChannel channel = null;
            try {
                channel = ManagedChannelBuilder.forAddress(GRPC_HOST, GRPC_PORT)
                        .usePlaintext().build();

                ViagemServiceGrpc.ViagemServiceBlockingStub stub =
                        ViagemServiceGrpc.newBlockingStub(channel);

                ViagemRequest request = ViagemRequest.newBuilder()
                        .setCodigo(codigo).build();

                ViagemDetalhadaResponse response = stub.getViagemDetalhada(request);

                StringBuilder sb = new StringBuilder();
                sb.append("══════════════════════════════════════\n");
                sb.append("       DETALHES DA VIAGEM #").append(response.getCodigo()).append("\n");
                sb.append("══════════════════════════════════════\n\n");

                sb.append("▸ Rota:            ").append(response.getRota()).append("\n");
                sb.append("▸ Data:            ").append(response.getDataViagem()).append("\n");
                sb.append("▸ Hora Saída:      ").append(response.getHoraSaida()).append("\n");
                sb.append("▸ Hora Chegada:    ").append(
                        response.getHoraChegada().isEmpty() ? "(em andamento)" : response.getHoraChegada()).append("\n");
                sb.append("▸ Qtd. Alunos:     ").append(response.getQuantidadeAlunos()).append("\n");
                sb.append("▸ Status:          ").append(response.getStatus()).append("\n");
                sb.append("▸ Observação:      ").append(
                        response.getObservacao().isEmpty() ? "(nenhuma)" : response.getObservacao()).append("\n");

                sb.append("\n── MOTORISTA ──────────────────────────\n");
                sb.append("▸ Código:          ").append(response.getMotorista().getCodigo()).append("\n");
                sb.append("▸ Nome:            ").append(response.getMotorista().getNome()).append("\n");
                sb.append("▸ CPF:             ").append(response.getMotorista().getCpf()).append("\n");
                sb.append("▸ CNH:             ").append(response.getMotorista().getCnh()).append("\n");
                sb.append("▸ Validade CNH:    ").append(response.getMotorista().getValidadeCnh()).append("\n");
                sb.append("▸ Categoria:       ").append(response.getMotorista().getCategoriaCnh()).append("\n");
                sb.append("▸ Telefone:        ").append(response.getMotorista().getTelefone()).append("\n");
                sb.append("▸ Situação:        ").append(response.getMotorista().getSituacao()).append("\n");

                sb.append("\n── ALUNOS EMBARCADOS (").append(response.getAlunosEmbarcadosCount()).append(") ────────\n");
                if (response.getAlunosEmbarcadosCount() == 0) {
                    sb.append("  (nenhum aluno registrado nesta viagem)\n");
                } else {
                    for (int i = 0; i < response.getAlunosEmbarcadosCount(); i++) {
                        AcessoAluno aluno = response.getAlunosEmbarcados(i);
                        sb.append("\n  ").append(i + 1).append(". ").append(aluno.getNomeAluno()).append("\n");
                        sb.append("     CPF:          ").append(aluno.getCpfAluno()).append("\n");
                        sb.append("     Entrada:      ").append(aluno.getHoraEntrada()).append("\n");
                        sb.append("     Saída:        ").append(
                                aluno.getHoraSaida().isEmpty() ? "(não registrada)" : aluno.getHoraSaida()).append("\n");
                        sb.append("     Registro:     ").append(aluno.getHorarioRegistro()).append("\n");
                        if (!aluno.getObservacao().isEmpty()) {
                            sb.append("     Obs:          ").append(aluno.getObservacao()).append("\n");
                        }
                    }
                }

                final String resultado = sb.toString();
                Platform.runLater(() -> {
                    textAreaResultado.setText(resultado);
                    labelStatus.setText("Viagem " + codigo + " carregada com sucesso (via gRPC).");
                    desabilitarBotoes(false);
                });

            } catch (StatusRuntimeException ex) {
                Platform.runLater(() -> {
                    textAreaResultado.setText("ERRO: " + ex.getStatus().getCode()
                            + "\n" + ex.getStatus().getDescription());
                    labelStatus.setText("Erro na consulta.");
                    desabilitarBotoes(false);
                });
            } catch (Exception ex) {
                Platform.runLater(() -> {
                    textAreaResultado.setText("ERRO: " + ex.getMessage());
                    labelStatus.setText("Erro na conexão com o servidor gRPC.");
                    desabilitarBotoes(false);
                });
            } finally {
                if (channel != null) channel.shutdownNow();
            }
        }).start();
    }

    @FXML
    private void handleConsultarAluno() {
        int codigo = obterCodigo();
        if (codigo < 0) return;

        labelTipoConsulta.setText("Consulta: Aluno");
        desabilitarBotoes(true);
        labelStatus.setText("Consultando aluno " + codigo + " via gRPC...");

        new Thread(() -> {
            ManagedChannel channel = null;
            try {
                channel = ManagedChannelBuilder.forAddress(GRPC_HOST, GRPC_PORT)
                        .usePlaintext().build();

                ViagemServiceGrpc.ViagemServiceBlockingStub stub =
                        ViagemServiceGrpc.newBlockingStub(channel);

                AlunoRequest request = AlunoRequest.newBuilder()
                        .setCodigo(codigo).build();

                AlunoResponse response = stub.getAluno(request);

                StringBuilder sb = new StringBuilder();
                sb.append("══════════════════════════════════════\n");
                sb.append("       DADOS DO ALUNO #").append(response.getCodigo()).append("\n");
                sb.append("══════════════════════════════════════\n\n");

                sb.append("▸ Nome:            ").append(response.getNome()).append("\n");
                sb.append("▸ CPF:             ").append(response.getCpf()).append("\n");
                sb.append("▸ Data Nasc.:      ").append(response.getDataNascimento()).append("\n");
                sb.append("▸ Endereço:        ").append(response.getEndereco()).append("\n");
                sb.append("▸ Telefone:        ").append(response.getTelefone()).append("\n");
                sb.append("▸ Responsável:     ").append(response.getResponsavelLegal()).append("\n");
                sb.append("▸ Situação:        ").append(response.getSituacaoAcesso()).append("\n");
                sb.append("▸ Foto:            ").append(
                        response.getFoto().isEmpty() ? "(sem foto)" : response.getFoto()).append("\n");

                final String resultado = sb.toString();
                Platform.runLater(() -> {
                    textAreaResultado.setText(resultado);
                    labelStatus.setText("Aluno " + codigo + " carregado com sucesso (via gRPC).");
                    desabilitarBotoes(false);
                });

            } catch (StatusRuntimeException ex) {
                Platform.runLater(() -> {
                    textAreaResultado.setText("ERRO: " + ex.getStatus().getCode()
                            + "\n" + ex.getStatus().getDescription());
                    labelStatus.setText("Erro na consulta.");
                    desabilitarBotoes(false);
                });
            } catch (Exception ex) {
                Platform.runLater(() -> {
                    textAreaResultado.setText("ERRO: " + ex.getMessage());
                    labelStatus.setText("Erro na conexão com o servidor gRPC.");
                    desabilitarBotoes(false);
                });
            } finally {
                if (channel != null) channel.shutdownNow();
            }
        }).start();
    }

    @FXML
    private void handleConsultarMotorista() {
        int codigo = obterCodigo();
        if (codigo < 0) return;

        labelTipoConsulta.setText("Consulta: Motorista");
        desabilitarBotoes(true);
        labelStatus.setText("Consultando motorista " + codigo + " via gRPC...");

        new Thread(() -> {
            ManagedChannel channel = null;
            try {
                channel = ManagedChannelBuilder.forAddress(GRPC_HOST, GRPC_PORT)
                        .usePlaintext().build();

                ViagemServiceGrpc.ViagemServiceBlockingStub stub =
                        ViagemServiceGrpc.newBlockingStub(channel);

                MotoristaRequest request = MotoristaRequest.newBuilder()
                        .setCodigo(codigo).build();

                MotoristaResponse response = stub.getMotorista(request);

                StringBuilder sb = new StringBuilder();
                sb.append("══════════════════════════════════════\n");
                sb.append("     DADOS DO MOTORISTA #").append(response.getCodigo()).append("\n");
                sb.append("══════════════════════════════════════\n\n");

                sb.append("▸ Nome:            ").append(response.getNome()).append("\n");
                sb.append("▸ CPF:             ").append(response.getCpf()).append("\n");
                sb.append("▸ CNH:             ").append(response.getCnh()).append("\n");
                sb.append("▸ Validade CNH:    ").append(response.getValidadeCnh()).append("\n");
                sb.append("▸ Categoria:       ").append(response.getCategoriaCnh()).append("\n");
                sb.append("▸ Telefone:        ").append(response.getTelefone()).append("\n");
                sb.append("▸ Situação:        ").append(response.getSituacao()).append("\n");

                sb.append("\n── VIAGENS ASSOCIADAS (").append(response.getViagensCount()).append(") ────────\n");
                if (response.getViagensCount() == 0) {
                    sb.append("  (nenhuma viagem registrada)\n");
                } else {
                    for (int i = 0; i < response.getViagensCount(); i++) {
                        ViagemResumo v = response.getViagens(i);
                        sb.append("\n  ").append(i + 1).append(". Viagem #").append(v.getCodigo()).append("\n");
                        sb.append("     Rota:         ").append(v.getRota()).append("\n");
                        sb.append("     Data:         ").append(v.getDataViagem()).append("\n");
                        sb.append("     Saída:        ").append(v.getHoraSaida()).append("\n");
                        sb.append("     Chegada:      ").append(
                                v.getHoraChegada().isEmpty() ? "(em andamento)" : v.getHoraChegada()).append("\n");
                        sb.append("     Alunos:       ").append(v.getQuantidadeAlunos()).append("\n");
                        sb.append("     Status:       ").append(v.getStatus()).append("\n");
                    }
                }

                final String resultado = sb.toString();
                Platform.runLater(() -> {
                    textAreaResultado.setText(resultado);
                    labelStatus.setText("Motorista " + codigo + " carregado com sucesso (via gRPC).");
                    desabilitarBotoes(false);
                });

            } catch (StatusRuntimeException ex) {
                Platform.runLater(() -> {
                    textAreaResultado.setText("ERRO: " + ex.getStatus().getCode()
                            + "\n" + ex.getStatus().getDescription());
                    labelStatus.setText("Erro na consulta.");
                    desabilitarBotoes(false);
                });
            } catch (Exception ex) {
                Platform.runLater(() -> {
                    textAreaResultado.setText("ERRO: " + ex.getMessage());
                    labelStatus.setText("Erro na conexão com o servidor gRPC.");
                    desabilitarBotoes(false);
                });
            } finally {
                if (channel != null) channel.shutdownNow();
            }
        }).start();
    }

    @FXML
    private void handleLimpar() {
        textFieldCodigo.clear();
        textAreaResultado.clear();
        labelStatus.setText("Pronto. Informe um código e selecione o tipo de consulta.");
        labelTipoConsulta.setText("");
    }

    @FXML
    private void handleVoltar() {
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

    private int obterCodigo() {
        String texto = textFieldCodigo.getText();
        if (texto == null || texto.trim().isEmpty()) {
            mostrarAlerta("Atenção", "Campo obrigatório",
                    "Informe o código para consulta.");
            return -1;
        }
        try {
            int codigo = Integer.parseInt(texto.trim());
            if (codigo <= 0) {
                mostrarAlerta("Atenção", "Código inválido",
                        "O código deve ser um número inteiro positivo.");
                return -1;
            }
            return codigo;
        } catch (NumberFormatException ex) {
            mostrarAlerta("Atenção", "Código inválido",
                    "Informe apenas números inteiros no campo de código.");
            return -1;
        }
    }

    private void desabilitarBotoes(boolean desabilitar) {
        buttonConsultarViagem.setDisable(desabilitar);
        buttonConsultarAluno.setDisable(desabilitar);
        buttonConsultarMotorista.setDisable(desabilitar);
    }

    private void mostrarAlerta(String titulo, String cabecalho, String conteudo) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(titulo);
        alert.setHeaderText(cabecalho);
        alert.setContentText(conteudo);
        alert.show();
    }
}
