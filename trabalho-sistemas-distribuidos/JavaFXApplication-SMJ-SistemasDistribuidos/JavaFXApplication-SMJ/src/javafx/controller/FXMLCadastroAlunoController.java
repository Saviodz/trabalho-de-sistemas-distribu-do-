package javafx.controller;

import java.io.IOException;
import java.net.URL;
import java.sql.Connection;
import java.sql.Date;
import java.time.LocalDate;
import java.time.Period;
import java.util.List;
import java.util.ResourceBundle;
import java.util.logging.Level;
import java.util.logging.Logger;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.fxml.FXMLLoader;
import javafx.model.dao.AlunoDAO;
import javafx.model.database.Database;
import javafx.model.database.DatabaseFactory;
import javafx.model.domain.Aluno;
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

public class FXMLCadastroAlunoController implements Initializable {

    @FXML
    private TableView<Aluno> tableViewAlunos;

    @FXML
    private TableColumn<Aluno, String> tableColumnAlunoNome;

    @FXML
    private TableColumn<Aluno, String> tableColumnAlunoCpf;

    @FXML
    private TableColumn<Aluno, String> tableColumnAlunoSituacaoAcesso;

    @FXML
    private TextField textFieldAlunoNome;

    @FXML
    private TextField textFieldAlunoCpf;

    @FXML
    private DatePicker datePickerAlunoDataNascimento;

    @FXML
    private TextField textFieldAlunoEndereco;

    @FXML
    private TextField textFieldAlunoTelefone;

    @FXML
    private TextField textFieldAlunoResponsavelLegal;

    @FXML
    private ComboBox<String> comboBoxAlunoSituacaoAcesso;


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

    private ObservableList<Aluno> observableListAlunos;
    private List<Aluno> listAlunos;

    private final Database database = DatabaseFactory.getDatabase("postgresql");
    private Connection connection;
    private final AlunoDAO alunoDAO = new AlunoDAO();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        tableColumnAlunoNome.setCellValueFactory(new PropertyValueFactory<>("nome"));
        tableColumnAlunoCpf.setCellValueFactory(new PropertyValueFactory<>("cpf"));
        tableColumnAlunoSituacaoAcesso.setCellValueFactory(new PropertyValueFactory<>("situacaoAcesso"));

        connection = database.conectar();

        if (connection == null) {
            Logger.getLogger(FXMLCadastroAlunoController.class.getName())
                    .log(Level.WARNING, "Não foi possível conectar ao banco PostgreSQL.");
            return;
        }

        alunoDAO.setConnection(connection);

        carregarComboBoxSituacaoAcesso();
        carregarTableViewAlunos();

        tableViewAlunos.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldValue, newValue) -> selecionarItemTableViewAlunos(newValue)
        );
    }

    public void carregarComboBoxSituacaoAcesso() {
        comboBoxAlunoSituacaoAcesso.setItems(
                FXCollections.observableArrayList("Ativo", "Bloqueado", "Suspenso", "Inativo")
        );
    }

    public void carregarTableViewAlunos() {
        listAlunos = alunoDAO.listar();
        observableListAlunos = FXCollections.observableArrayList(listAlunos);
        tableViewAlunos.setItems(observableListAlunos);
    }

    public void selecionarItemTableViewAlunos(Aluno aluno) {
        if (aluno != null) {
            textFieldAlunoNome.setText(aluno.getNome());
            textFieldAlunoCpf.setText(aluno.getCpf());

            if (aluno.getDataNascimento() != null) {
                datePickerAlunoDataNascimento.setValue(aluno.getDataNascimento().toLocalDate());
            } else {
                datePickerAlunoDataNascimento.setValue(null);
            }

            textFieldAlunoEndereco.setText(aluno.getEndereco());
            textFieldAlunoTelefone.setText(aluno.getTelefone());
            textFieldAlunoResponsavelLegal.setText(aluno.getResponsavelLegal());
            comboBoxAlunoSituacaoAcesso.setValue(aluno.getSituacaoAcesso());

        } else {
            limparCampos();
        }
    }

    public void limparCampos() {
        textFieldAlunoNome.setText("");
        textFieldAlunoCpf.setText("");
        datePickerAlunoDataNascimento.setValue(null);
        textFieldAlunoEndereco.setText("");
        textFieldAlunoTelefone.setText("");
        textFieldAlunoResponsavelLegal.setText("");
        comboBoxAlunoSituacaoAcesso.setValue(null);

    }

    public boolean validouCampos() {
        String errorMessage = "";

        if (textFieldAlunoNome.getText() == null || textFieldAlunoNome.getText().trim().isEmpty()) {
            errorMessage += "Nome é obrigatório!\n";
        } else if (textFieldAlunoNome.getText().trim().length() > 100) {
            errorMessage += "Nome deve ter no máximo 100 caracteres!\n";
        }

        if (textFieldAlunoCpf.getText() == null || textFieldAlunoCpf.getText().trim().isEmpty()) {
            errorMessage += "CPF é obrigatório!\n";
        } else if (!validarFormatoCpf(textFieldAlunoCpf.getText().trim())) {
            errorMessage += "CPF deve estar no formato 000.000.000-00!\n";
        }

        if (datePickerAlunoDataNascimento.getValue() == null) {
            errorMessage += "Data de nascimento é obrigatória!\n";
        } else {
            LocalDate dataNascimento = datePickerAlunoDataNascimento.getValue();

            if (dataNascimento.isAfter(LocalDate.now())) {
                errorMessage += "Data de nascimento não pode ser futura!\n";
            }

            if (ehMenorDeIdade(dataNascimento)) {
                if (textFieldAlunoResponsavelLegal.getText() == null
                        || textFieldAlunoResponsavelLegal.getText().trim().isEmpty()) {
                    errorMessage += "Responsável legal é obrigatório para alunos menores de 18 anos!\n";
                }
            }
        }

        if (textFieldAlunoEndereco.getText() == null || textFieldAlunoEndereco.getText().trim().isEmpty()) {
            errorMessage += "Endereço é obrigatório!\n";
        } else if (textFieldAlunoEndereco.getText().trim().length() > 150) {
            errorMessage += "Endereço deve ter no máximo 150 caracteres!\n";
        }

        if (textFieldAlunoTelefone.getText() == null || textFieldAlunoTelefone.getText().trim().isEmpty()) {
            errorMessage += "Telefone é obrigatório!\n";
        } else if (textFieldAlunoTelefone.getText().trim().length() > 20) {
            errorMessage += "Telefone deve ter no máximo 20 caracteres!\n";
        }

        if (comboBoxAlunoSituacaoAcesso.getValue() == null
                || comboBoxAlunoSituacaoAcesso.getValue().trim().isEmpty()) {
            errorMessage += "Situação de acesso é obrigatória!\n";
        }



        if (errorMessage.isEmpty()) {
            return true;
        } else {
            mostrarAlertaErro("Erro no cadastro", "Campos inválidos, por favor, corrija...", errorMessage);
            return false;
        }
    }

    private boolean validarFormatoCpf(String cpf) {
        return cpf.matches("\\d{3}\\.\\d{3}\\.\\d{3}-\\d{2}");
    }

    private boolean ehMenorDeIdade(LocalDate dataNascimento) {
        return Period.between(dataNascimento, LocalDate.now()).getYears() < 18;
    }

    public boolean limpouSelecaoTableViewAlunos() {
        boolean limpou = tableViewAlunos.getSelectionModel().getSelectedItem() == null;

        if (limpou) {
            return true;
        } else {
            mostrarAlertaErro(
                    "Problemas na Inserção do Aluno",
                    "Cadastro de Aluno",
                    "Antes de inserir, você deve limpar a seleção da tabela."
            );
            return false;
        }
    }

    public boolean existeAlunoSelecionado() {
        Aluno aluno = tableViewAlunos.getSelectionModel().getSelectedItem();

        if (aluno != null) {
            return true;
        } else {
            mostrarAlertaErro(
                    "Cadastro de Aluno",
                    "Nenhum aluno selecionado",
                    "Selecione um aluno na tabela antes de alterar ou remover."
            );
            return false;
        }
    }

    public Aluno montarAlunoPelosCampos() {
        Aluno aluno = new Aluno();

        aluno.setNome(textFieldAlunoNome.getText().trim());
        aluno.setCpf(textFieldAlunoCpf.getText().trim());
        aluno.setDataNascimento(Date.valueOf(datePickerAlunoDataNascimento.getValue()));
        aluno.setEndereco(textFieldAlunoEndereco.getText().trim());
        aluno.setTelefone(textFieldAlunoTelefone.getText().trim());

        if (textFieldAlunoResponsavelLegal.getText() != null) {
            aluno.setResponsavelLegal(textFieldAlunoResponsavelLegal.getText().trim());
        }

        aluno.setSituacaoAcesso(comboBoxAlunoSituacaoAcesso.getValue());



        return aluno;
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
        tableViewAlunos.getSelectionModel().clearSelection();
        limparCampos();
    }

    @FXML
    public void handleButtonInserir() {
        if (limpouSelecaoTableViewAlunos()) {
            if (validouCampos()) {
                Aluno aluno = montarAlunoPelosCampos();

                boolean inseriu = alunoDAO.inserir(aluno);

                if (inseriu) {
                    carregarTableViewAlunos();
                    limparCampos();

                    mostrarAlertaInformacao(
                            "Cadastro de Aluno",
                            "Aluno inserido com sucesso!",
                            "O aluno foi cadastrado no sistema."
                    );
                } else {
                    mostrarAlertaErro(
                            "Erro ao inserir",
                            "Não foi possível cadastrar o aluno.",
                            "Verifique se o CPF já existe ou se os dados estão corretos."
                    );
                }
            }
        }
    }

    @FXML
    public void handleButtonAlterar() {
        if (existeAlunoSelecionado()) {
            if (validouCampos()) {
                Aluno alunoSelecionado = tableViewAlunos.getSelectionModel().getSelectedItem();

                Aluno aluno = montarAlunoPelosCampos();
                aluno.setCodigo(alunoSelecionado.getCodigo());

                boolean alterou = alunoDAO.alterar(aluno);

                if (alterou) {
                    carregarTableViewAlunos();
                    limparCampos();
                    tableViewAlunos.getSelectionModel().clearSelection();

                    mostrarAlertaInformacao(
                            "Cadastro de Aluno",
                            "Aluno alterado com sucesso!",
                            "Os dados do aluno foram atualizados."
                    );
                } else {
                    mostrarAlertaErro(
                            "Erro ao alterar",
                            "Não foi possível alterar o aluno.",
                            "Verifique se o CPF já existe para outro aluno ou se os dados estão corretos."
                    );
                }
            }
        }
    }

    @FXML
    public void handleButtonRemover() {
        if (existeAlunoSelecionado()) {
            Aluno aluno = tableViewAlunos.getSelectionModel().getSelectedItem();

            boolean removeu = alunoDAO.remover(aluno);

            if (removeu) {
                carregarTableViewAlunos();
                limparCampos();
                tableViewAlunos.getSelectionModel().clearSelection();

                mostrarAlertaInformacao(
                        "Cadastro de Aluno",
                        "Aluno removido com sucesso!",
                        "O aluno foi removido do sistema."
                );
            } else {
                mostrarAlertaErro(
                        "Erro ao remover",
                        "Não foi possível remover o aluno.",
                        "O aluno pode possuir vínculos ativos com rota ou registros operacionais."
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
