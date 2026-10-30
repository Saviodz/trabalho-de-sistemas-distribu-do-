package javafx.controller;

import java.io.IOException;
import java.net.URL;
import java.sql.Connection;
import java.sql.Date;
import java.time.LocalDate;
import java.util.List;
import java.util.ResourceBundle;
import java.util.logging.Level;
import java.util.logging.Logger;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.model.dao.MotoristaDAO;
import javafx.model.database.Database;
import javafx.model.database.DatabaseFactory;
import javafx.model.domain.Motorista;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

public class FXMLCadastroMotoristaController implements Initializable {

    @FXML
    private TableView<Motorista> tableViewMotoristas;

    @FXML
    private TableColumn<Motorista, String> tableColumnMotoristaNome;

    @FXML
    private TableColumn<Motorista, String> tableColumnMotoristaCpf;

    @FXML
    private TableColumn<Motorista, String> tableColumnMotoristaSituacao;

    @FXML
    private TextField textFieldMotoristaNome;

    @FXML
    private TextField textFieldMotoristaCpf;

    @FXML
    private TextField textFieldMotoristaCnh;

    @FXML
    private DatePicker datePickerMotoristaValidadeCnh;

    @FXML
    private ComboBox<String> comboBoxMotoristaCategoriaCnh;

    @FXML
    private TextField textFieldMotoristaTelefone;

    @FXML
    private ComboBox<String> comboBoxMotoristaSituacao;

    @FXML
    private Button buttonInserir;

    @FXML
    private Button buttonAlterar;

    @FXML
    private Button buttonRemover;

    @FXML
    private Button buttonLimpar;

    @FXML
    private Button buttonVoltar;

    private ObservableList<Motorista> observableListMotoristas;
    private List<Motorista> listMotoristas;

    private final Database database = DatabaseFactory.getDatabase("postgresql");
    private Connection connection;
    private final MotoristaDAO motoristaDAO = new MotoristaDAO();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        tableColumnMotoristaNome.setCellValueFactory(new PropertyValueFactory<>("nome"));
        tableColumnMotoristaCpf.setCellValueFactory(new PropertyValueFactory<>("cpf"));
        tableColumnMotoristaSituacao.setCellValueFactory(new PropertyValueFactory<>("situacao"));

        connection = database.conectar();

        if (connection == null) {
            Logger.getLogger(FXMLCadastroMotoristaController.class.getName())
                    .log(Level.WARNING, "Não foi possível conectar ao banco PostgreSQL.");
            return;
        }

        motoristaDAO.setConnection(connection);

        carregarTableViewMotoristas();

        tableViewMotoristas.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldValue, newValue) -> selecionarItemTableViewMotoristas(newValue)
        );
    }

    public void carregarTableViewMotoristas() {
        listMotoristas = motoristaDAO.listar();
        observableListMotoristas = FXCollections.observableArrayList(listMotoristas);
        tableViewMotoristas.setItems(observableListMotoristas);
    }

    public void selecionarItemTableViewMotoristas(Motorista motorista) {
        if (motorista != null) {
            textFieldMotoristaNome.setText(motorista.getNome());
            textFieldMotoristaCpf.setText(motorista.getCpf());
            textFieldMotoristaCnh.setText(motorista.getCnh());

            if (motorista.getValidadeCnh() != null) {
                datePickerMotoristaValidadeCnh.setValue(motorista.getValidadeCnh().toLocalDate());
            } else {
                datePickerMotoristaValidadeCnh.setValue(null);
            }

            comboBoxMotoristaCategoriaCnh.setValue(motorista.getCategoriaCnh());
            textFieldMotoristaTelefone.setText(motorista.getTelefone());
            comboBoxMotoristaSituacao.setValue(motorista.getSituacao());
        } else {
            limparCampos();
        }
    }

    public void limparCampos() {
        textFieldMotoristaNome.setText("");
        textFieldMotoristaCpf.setText("");
        textFieldMotoristaCnh.setText("");
        datePickerMotoristaValidadeCnh.setValue(null);
        comboBoxMotoristaCategoriaCnh.setValue(null);
        textFieldMotoristaTelefone.setText("");
        comboBoxMotoristaSituacao.setValue(null);
    }

    public boolean validouCampos() {
        String errorMessage = "";

        if (textFieldMotoristaNome.getText() == null || textFieldMotoristaNome.getText().trim().isEmpty()) {
            errorMessage += "Nome é obrigatório!\n";
        } else if (textFieldMotoristaNome.getText().trim().length() > 100) {
            errorMessage += "Nome deve ter no máximo 100 caracteres!\n";
        }

        if (textFieldMotoristaCpf.getText() == null || textFieldMotoristaCpf.getText().trim().isEmpty()) {
            errorMessage += "CPF é obrigatório!\n";
        } else if (!textFieldMotoristaCpf.getText().trim().matches("\\d{3}\\.\\d{3}\\.\\d{3}-\\d{2}")) {
            errorMessage += "CPF deve estar no formato 000.000.000-00!\n";
        }

        if (textFieldMotoristaCnh.getText() == null || textFieldMotoristaCnh.getText().trim().isEmpty()) {
            errorMessage += "CNH é obrigatória!\n";
        } else if (textFieldMotoristaCnh.getText().trim().length() > 20) {
            errorMessage += "CNH deve ter no máximo 20 caracteres!\n";
        }

        if (datePickerMotoristaValidadeCnh.getValue() == null) {
            errorMessage += "Validade da CNH é obrigatória!\n";
        } else if (datePickerMotoristaValidadeCnh.getValue().isBefore(LocalDate.now())) {
            errorMessage += "A CNH está vencida! Validade anterior à data atual.\n";
        }

        if (comboBoxMotoristaCategoriaCnh.getValue() == null || comboBoxMotoristaCategoriaCnh.getValue().trim().isEmpty()) {
            errorMessage += "Categoria da CNH é obrigatória!\n";
        }

        if (textFieldMotoristaTelefone.getText() == null || textFieldMotoristaTelefone.getText().trim().isEmpty()) {
            errorMessage += "Telefone é obrigatório!\n";
        } else if (textFieldMotoristaTelefone.getText().trim().length() > 20) {
            errorMessage += "Telefone deve ter no máximo 20 caracteres!\n";
        }

        if (comboBoxMotoristaSituacao.getValue() == null || comboBoxMotoristaSituacao.getValue().trim().isEmpty()) {
            errorMessage += "Situação é obrigatória!\n";
        }

        if (errorMessage.isEmpty()) {
            return true;
        } else {
            mostrarAlertaErro("Erro no cadastro", "Campos inválidos, por favor, corrija...", errorMessage);
            return false;
        }
    }

    public boolean limpouSelecaoTableViewMotoristas() {
        boolean limpou = tableViewMotoristas.getSelectionModel().getSelectedItem() == null;

        if (limpou) {
            return true;
        } else {
            mostrarAlertaErro(
                    "Problemas na Inserção do Motorista",
                    "Cadastro de Motorista",
                    "Antes de inserir, você deve limpar a seleção da tabela."
            );
            return false;
        }
    }

    public boolean existeMotoristaSelecionado() {
        Motorista motorista = tableViewMotoristas.getSelectionModel().getSelectedItem();

        if (motorista != null) {
            return true;
        } else {
            mostrarAlertaErro(
                    "Cadastro de Motorista",
                    "Nenhum motorista selecionado",
                    "Selecione um motorista na tabela antes de alterar ou remover."
            );
            return false;
        }
    }

    public Motorista montarMotoristaPelosCampos() {
        Motorista motorista = new Motorista();

        motorista.setNome(textFieldMotoristaNome.getText().trim());
        motorista.setCpf(textFieldMotoristaCpf.getText().trim());
        motorista.setCnh(textFieldMotoristaCnh.getText().trim());
        motorista.setValidadeCnh(Date.valueOf(datePickerMotoristaValidadeCnh.getValue()));
        motorista.setCategoriaCnh(comboBoxMotoristaCategoriaCnh.getValue());
        motorista.setTelefone(textFieldMotoristaTelefone.getText().trim());
        motorista.setSituacao(comboBoxMotoristaSituacao.getValue());

        return motorista;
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
        tableViewMotoristas.getSelectionModel().clearSelection();
        limparCampos();
    }

    @FXML
    public void handleButtonInserir() {
        if (limpouSelecaoTableViewMotoristas()) {
            if (validouCampos()) {
                Motorista motorista = montarMotoristaPelosCampos();

                boolean inseriu = motoristaDAO.inserir(motorista);

                if (inseriu) {
                    carregarTableViewMotoristas();
                    limparCampos();

                    mostrarAlertaInformacao(
                            "Cadastro de Motorista",
                            "Motorista inserido com sucesso!",
                            "O motorista foi cadastrado no sistema."
                    );
                } else {
                    mostrarAlertaErro(
                            "Erro ao inserir",
                            "Não foi possível cadastrar o motorista.",
                            "Verifique se o CPF ou CNH já existem ou se os dados estão corretos."
                    );
                }
            }
        }
    }

    @FXML
    public void handleButtonAlterar() {
        if (existeMotoristaSelecionado()) {
            if (validouCampos()) {
                Motorista motoristaSelecionado = tableViewMotoristas.getSelectionModel().getSelectedItem();

                Motorista motorista = montarMotoristaPelosCampos();
                motorista.setCodigo(motoristaSelecionado.getCodigo());

                boolean alterou = motoristaDAO.alterar(motorista);

                if (alterou) {
                    carregarTableViewMotoristas();
                    limparCampos();
                    tableViewMotoristas.getSelectionModel().clearSelection();

                    mostrarAlertaInformacao(
                            "Cadastro de Motorista",
                            "Motorista alterado com sucesso!",
                            "Os dados do motorista foram atualizados."
                    );
                } else {
                    mostrarAlertaErro(
                            "Erro ao alterar",
                            "Não foi possível alterar o motorista.",
                            "Verifique se o CPF ou CNH já existem para outro motorista."
                    );
                }
            }
        }
    }

    @FXML
    public void handleButtonRemover() {
        if (existeMotoristaSelecionado()) {
            Motorista motorista = tableViewMotoristas.getSelectionModel().getSelectedItem();

            boolean removeu = motoristaDAO.remover(motorista);

            if (removeu) {
                carregarTableViewMotoristas();
                limparCampos();
                tableViewMotoristas.getSelectionModel().clearSelection();

                mostrarAlertaInformacao(
                        "Cadastro de Motorista",
                        "Motorista removido com sucesso!",
                        "O motorista foi removido do sistema."
                );
            } else {
                mostrarAlertaErro(
                        "Erro ao remover",
                        "Não foi possível remover o motorista.",
                        "O motorista pode possuir vínculos ativos com viagens."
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
