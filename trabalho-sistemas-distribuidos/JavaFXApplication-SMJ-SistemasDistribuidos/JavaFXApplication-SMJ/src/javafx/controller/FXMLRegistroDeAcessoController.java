package javafx.controller;

import java.io.IOException;
import java.net.URL;
import java.sql.Connection;
import java.sql.Date;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import java.util.ResourceBundle;
import java.util.logging.Level;
import java.util.logging.Logger;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.model.dao.AlunoDAO;
import javafx.model.dao.RegistroDeAcessoDAO;
import javafx.model.database.Database;
import javafx.model.database.DatabaseFactory;
import javafx.model.domain.Aluno;
import javafx.model.domain.RegistroDeAcesso;
import javafx.model.domain.RegistroDeViagem;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

public class FXMLRegistroDeAcessoController implements Initializable {

    @FXML
    private TableView<RegistroDeAcesso> tableViewRegistrosAcesso;

    @FXML
    private TableColumn<RegistroDeAcesso, String> tableColumnRegistroAluno;

    @FXML
    private TableColumn<RegistroDeAcesso, String> tableColumnRegistroRota;

    @FXML
    private TableColumn<RegistroDeAcesso, String> tableColumnRegistroEntrada;

    @FXML
    private TableColumn<RegistroDeAcesso, String> tableColumnRegistroSaida;

    @FXML
    private ComboBox<Aluno> comboBoxAluno;

    @FXML
    private ComboBox<RegistroDeViagem> comboBoxViagem;

    @FXML
    private TextField textFieldHoraEntrada;

    @FXML
    private TextField textFieldHoraSaida;

    @FXML
    private TextArea textAreaObservacao;

    @FXML
    private Button buttonRegistrarEntrada;

    @FXML
    private Button buttonRegistrarSaida;

    @FXML
    private Button buttonAlterar;

    @FXML
    private Button buttonRemover;

    @FXML
    private Button buttonLimpar;

    @FXML
    private Button buttonVoltar;

    private ObservableList<RegistroDeAcesso> observableListRegistros;
    private ObservableList<Aluno> observableListAlunos;
    private ObservableList<RegistroDeViagem> observableListViagensIniciadas;

    private List<RegistroDeAcesso> listRegistros;
    private List<Aluno> listAlunos;
    private List<RegistroDeViagem> listViagensIniciadas;

    private final Database database = DatabaseFactory.getDatabase("postgresql");
    private Connection connection;

    private final AlunoDAO alunoDAO = new AlunoDAO();
    private final RegistroDeAcessoDAO registroAcessoDAO = new RegistroDeAcessoDAO();
    private final javafx.model.dao.RegistroDeViagemDAO viagemDAO = new javafx.model.dao.RegistroDeViagemDAO();


    @Override
    public void initialize(URL url, ResourceBundle rb) {
        tableColumnRegistroAluno.setCellValueFactory(new PropertyValueFactory<>("nomeAluno"));
        tableColumnRegistroRota.setCellValueFactory(new PropertyValueFactory<>("rotaViagem"));
        tableColumnRegistroEntrada.setCellValueFactory(new PropertyValueFactory<>("horaEntrada"));
        tableColumnRegistroSaida.setCellValueFactory(new PropertyValueFactory<>("horaSaida"));

        connection = database.conectar();

        if (connection == null) {
            Logger.getLogger(FXMLRegistroDeAcessoController.class.getName())
                    .log(Level.WARNING, "Não foi possível conectar ao banco PostgreSQL.");
            return;
        }

        alunoDAO.setConnection(connection);
        registroAcessoDAO.setConnection(connection);
        viagemDAO.setConnection(connection);

        carregarComboBoxAlunos();
        carregarComboBoxViagens();
        carregarTableViewRegistrosAcesso();

        tableViewRegistrosAcesso.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldValue, newValue) -> selecionarItemTableViewRegistrosAcesso(newValue)
        );
    }

    public void carregarComboBoxAlunos() {
        listAlunos = alunoDAO.listar();
        observableListAlunos = FXCollections.observableArrayList(listAlunos);
        comboBoxAluno.setItems(observableListAlunos);
    }

    public void carregarComboBoxViagens() {
        listViagensIniciadas = viagemDAO.listarIniciadas();
        observableListViagensIniciadas = FXCollections.observableArrayList(listViagensIniciadas);
        comboBoxViagem.setItems(observableListViagensIniciadas);
    }

    public void carregarTableViewRegistrosAcesso() {
        listRegistros = registroAcessoDAO.listar();
        observableListRegistros = FXCollections.observableArrayList(listRegistros);
        tableViewRegistrosAcesso.setItems(observableListRegistros);
    }

    public void selecionarItemTableViewRegistrosAcesso(RegistroDeAcesso registro) {
        if (registro != null) {
            comboBoxAluno.setValue(registro.getAluno());
            
            // para mostrar a viagem selecionada no combobox
            for (RegistroDeViagem v : comboBoxViagem.getItems()) {
                if (v.getCodigo() == registro.getViagem().getCodigo()) {
                    comboBoxViagem.setValue(v);
                    break;
                }
            }

            textFieldHoraEntrada.setText(registro.getHoraEntrada());
            textFieldHoraSaida.setText(registro.getHoraSaida() != null ? registro.getHoraSaida() : "");
            textAreaObservacao.setText(registro.getObservacao());
        } else {
            limparCampos();
        }
    }

    public void limparCampos() {
        comboBoxAluno.setValue(null);
        comboBoxViagem.setValue(null);

        textFieldHoraEntrada.setText("");
        textFieldHoraSaida.setText("");
        textAreaObservacao.setText("");
    }

    public boolean validouCampos() {
        String errorMessage = "";

        if (comboBoxAluno.getValue() == null) {
            errorMessage += "Aluno é obrigatório!\n";
        }

        if (comboBoxViagem.getValue() == null) {
            errorMessage += "Viagem é obrigatória!\n";
        }

        if (textFieldHoraEntrada.getText() == null || textFieldHoraEntrada.getText().trim().isEmpty()) {
            errorMessage += "Hora de entrada é obrigatória!\n";
        } else if (!textFieldHoraEntrada.getText().trim().matches("\\d{2}:\\d{2}")) {
            errorMessage += "Hora de entrada deve estar no formato HH:MM!\n";
        }

        if (textFieldHoraSaida.getText() != null && !textFieldHoraSaida.getText().trim().isEmpty()) {
            if (!textFieldHoraSaida.getText().trim().matches("\\d{2}:\\d{2}")) {
                errorMessage += "Hora de saída deve estar no formato HH:MM!\n";
            }
        }

        if (textAreaObservacao.getText() != null && textAreaObservacao.getText().trim().length() > 255) {
            errorMessage += "Observação deve ter no máximo 255 caracteres!\n";
        }

        if (errorMessage.isEmpty()) {
            return true;
        } else {
            mostrarAlertaErro(
                    "Erro no registro de acesso",
                    "Campos inválidos, por favor, corrija...",
                    errorMessage
            );
            return false;
        }
    }

    public boolean validouCamposEntrada() {
        String errorMessage = "";

        if (comboBoxAluno.getValue() == null) {
            errorMessage += "Aluno é obrigatório!\n";
        }

        if (comboBoxViagem.getValue() == null) {
            errorMessage += "Viagem é obrigatória!\n";
        }

        if (textFieldHoraEntrada.getText() == null || textFieldHoraEntrada.getText().trim().isEmpty()) {
            errorMessage += "Hora de entrada é obrigatória!\n";
        } else if (!textFieldHoraEntrada.getText().trim().matches("\\d{2}:\\d{2}")) {
            errorMessage += "Hora de entrada deve estar no formato HH:MM!\n";
        }

        if (textAreaObservacao.getText() != null && textAreaObservacao.getText().trim().length() > 255) {
            errorMessage += "Observação deve ter no máximo 255 caracteres!\n";
        }

        if (errorMessage.isEmpty()) {
            return true;
        } else {
            mostrarAlertaErro(
                    "Erro no registro de acesso",
                    "Campos inválidos para registrar a entrada...",
                    errorMessage
            );
            return false;
        }
    }

    public boolean validouCamposSaida() {
        String errorMessage = "";

        if (comboBoxAluno.getValue() == null) {
            errorMessage += "Aluno é obrigatório!\n";
        }

        if (comboBoxViagem.getValue() == null) {
            errorMessage += "Viagem é obrigatória!\n";
        }

        if (textFieldHoraSaida.getText() == null || textFieldHoraSaida.getText().trim().isEmpty()) {
            errorMessage += "Hora de saída é obrigatória!\n";
        } else if (!textFieldHoraSaida.getText().trim().matches("\\d{2}:\\d{2}")) {
            errorMessage += "Hora de saída deve estar no formato HH:MM!\n";
        }

        if (textAreaObservacao.getText() != null && textAreaObservacao.getText().trim().length() > 255) {
            errorMessage += "Observação deve ter no máximo 255 caracteres!\n";
        }

        if (errorMessage.isEmpty()) {
            return true;
        } else {
            mostrarAlertaErro(
                    "Erro no registro de acesso",
                    "Campos inválidos para registrar a saída...",
                    errorMessage
            );
            return false;
        }
    }

    public boolean limpouSelecaoTableViewRegistrosAcesso() {
        boolean limpou = tableViewRegistrosAcesso.getSelectionModel().getSelectedItem() == null;

        if (limpou) {
            return true;
        } else {
            mostrarAlertaErro(
                    "Problemas na inserção",
                    "Registro de Acesso",
                    "Antes de inserir, você deve limpar a seleção da tabela."
            );
            return false;
        }
    }

    public boolean existeRegistroSelecionado() {
        RegistroDeAcesso registro = tableViewRegistrosAcesso.getSelectionModel().getSelectedItem();

        if (registro != null) {
            return true;
        } else {
            mostrarAlertaErro(
                    "Registro de Acesso",
                    "Nenhum registro selecionado",
                    "Selecione um registro na tabela antes de alterar ou remover."
            );
            return false;
        }
    }

    public RegistroDeAcesso montarRegistroPelosCampos() {
        RegistroDeAcesso registro = new RegistroDeAcesso();

        registro.setAluno(comboBoxAluno.getValue());
        registro.setViagem(comboBoxViagem.getValue());
        registro.setHoraEntrada(textFieldHoraEntrada.getText().trim());
        if (textFieldHoraSaida.getText() != null && !textFieldHoraSaida.getText().trim().isEmpty()) {
            registro.setHoraSaida(textFieldHoraSaida.getText().trim());
        }
        registro.setHorarioRegistro(Timestamp.valueOf(LocalDateTime.now()));

        if (textAreaObservacao.getText() != null) {
            registro.setObservacao(textAreaObservacao.getText().trim());
        }

        return registro;
    }

    @FXML
    public void handleButtonVoltar() {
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
            mostrarAlertaErro("Erro", "Não foi possível voltar.", ex.getMessage());
        }
    }

    @FXML
    public void handleButtonLimpar() {
        tableViewRegistrosAcesso.getSelectionModel().clearSelection();
        limparCampos();
    }

    @FXML
    public void handleButtonRegistrarEntrada() {
        if (limpouSelecaoTableViewRegistrosAcesso()) {
            if (validouCamposEntrada()) {
                RegistroDeAcesso registro = montarRegistroPelosCampos();
                registro.setHoraSaida(null);

                // REGRA DE NEGÓCIO - RN01: O aluno não pode registrar mais de 2 embarques no mesmo dia
                
                boolean inseriu = registroAcessoDAO.inserir(registro);

                if (inseriu) {
                    carregarTableViewRegistrosAcesso();
                    limparCampos();

                    mostrarAlertaInformacao(
                            "Registro de Acesso",
                            "Entrada registrada com sucesso!",
                            "O acesso do aluno foi registrado."
                    );
                } else {
                    mostrarAlertaErro(
                            "Erro ao inserir",
                            "Não foi possível registrar o acesso.",
                            registroAcessoDAO.getMensagemErro()
                    );
                }
            }
        }
    }

    @FXML
    public void handleButtonRegistrarSaida() {
        if (existeRegistroSelecionado()) {
            if (validouCamposSaida()) {
                RegistroDeAcesso registroSelecionado = tableViewRegistrosAcesso.getSelectionModel().getSelectedItem();

                // =========================================================================
                // REGRA DE NEGÓCIO - RN02: O aluno só pode registrar um desembarque se tiver 
                // mais embarques do que desembarques no dia.
                // =========================================================================
                try {
                    if (!registroAcessoDAO.alunoPodeDesembarcar(
                            registroSelecionado.getAluno().getCodigo(),
                            registroSelecionado.getViagem().getCodigo())) {
                        mostrarAlertaErro(
                                "Regra de Negócio - RN02",
                                "Desembarque não permitido",
                                "O aluno só pode registrar um desembarque se tiver mais embarques do que desembarques no dia."
                        );
                        return;
                    }
                } catch (Exception ex) {
                    mostrarAlertaErro("Erro", "Erro ao validar regra de negócio.", ex.getMessage());
                    return;
                }

                RegistroDeAcesso registro = montarRegistroPelosCampos();
                registro.setCodigo(registroSelecionado.getCodigo());
                registro.setHoraEntrada(registroSelecionado.getHoraEntrada()); // Preserva a entrada original

                boolean alterou = registroAcessoDAO.alterar(registro);

                if (alterou) {
                    carregarTableViewRegistrosAcesso();
                    limparCampos();
                    tableViewRegistrosAcesso.getSelectionModel().clearSelection();

                    mostrarAlertaInformacao(
                            "Registro de Acesso",
                            "Saída registrada com sucesso!",
                            "Os dados da saída do aluno foram atualizados."
                    );
                } else {
                    mostrarAlertaErro(
                            "Erro ao alterar",
                            "Não foi possível registrar a saída.",
                            registroAcessoDAO.getMensagemErro()
                    );
                }
            }
        } else {
            mostrarAlertaErro(
                    "Registro de Acesso",
                    "Selecione um registro de entrada",
                    "Para registrar a saída, selecione o registro de entrada na tabela."
            );
        }
    }

    @FXML
    public void handleButtonAlterar() {
        if (existeRegistroSelecionado()) {
            if (validouCampos()) {
                RegistroDeAcesso registroSelecionado = tableViewRegistrosAcesso.getSelectionModel().getSelectedItem();

                RegistroDeAcesso registro = montarRegistroPelosCampos();
                registro.setCodigo(registroSelecionado.getCodigo());

                boolean alterou = registroAcessoDAO.alterar(registro);

                if (alterou) {
                    carregarTableViewRegistrosAcesso();
                    limparCampos();
                    tableViewRegistrosAcesso.getSelectionModel().clearSelection();

                    mostrarAlertaInformacao(
                            "Registro de Acesso",
                            "Registro alterado com sucesso!",
                            "Os dados do registro foram atualizados."
                    );
                } else {
                    mostrarAlertaErro(
                            "Erro ao alterar",
                            "Não foi possível alterar o registro.",
                            registroAcessoDAO.getMensagemErro()
                    );
                }
            }
        }
    }

    @FXML
    public void handleButtonRemover() {
        if (existeRegistroSelecionado()) {
            RegistroDeAcesso registro = tableViewRegistrosAcesso.getSelectionModel().getSelectedItem();

            boolean removeu = registroAcessoDAO.remover(registro);

            if (removeu) {
                carregarTableViewRegistrosAcesso();
                limparCampos();
                tableViewRegistrosAcesso.getSelectionModel().clearSelection();

                mostrarAlertaInformacao(
                        "Registro de Acesso",
                        "Registro removido com sucesso!",
                        "O registro de acesso foi removido do sistema."
                );
            } else {
                mostrarAlertaErro(
                        "Erro ao remover",
                        "Não foi possível remover o registro.",
                        registroAcessoDAO.getMensagemErro()
                );
            }
        }
    }

    private void mostrarAlertaErro(String titulo, String cabecalho, String conteudo) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(titulo);
        alert.setHeaderText(cabecalho);
        alert.setContentText(conteudo);
        alert.show();
    }

    private void mostrarAlertaInformacao(String titulo, String cabecalho, String conteudo) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titulo);
        alert.setHeaderText(cabecalho);
        alert.setContentText(conteudo);
        alert.show();
    }
}