package javafx.controller;

import java.io.IOException;
import java.net.URL;
import java.sql.Connection;
import java.sql.Date;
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
import javafx.model.dao.RegistroDeViagemDAO;
import javafx.model.database.Database;
import javafx.model.database.DatabaseFactory;
import javafx.model.domain.Motorista;
import javafx.model.domain.RegistroDeViagem;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

public class FXMLRegistroDeViagemController implements Initializable {

    @FXML
    private TableView<RegistroDeViagem> tableViewRegistrosViagem;

    @FXML
    private TableColumn<RegistroDeViagem, String> tableColumnViagemMotorista;

    @FXML
    private TableColumn<RegistroDeViagem, String> tableColumnViagemRota;

    @FXML
    private TableColumn<RegistroDeViagem, Date> tableColumnViagemData;

    @FXML
    private TableColumn<RegistroDeViagem, String> tableColumnViagemHoraSaida;

    @FXML
    private TableColumn<RegistroDeViagem, String> tableColumnViagemStatus;

    @FXML
    private ComboBox<Motorista> comboBoxMotorista;

    @FXML
    private ComboBox<String> comboBoxRotaViagem;

    @FXML
    private DatePicker datePickerDataViagem;

    @FXML
    private TextField textFieldHoraSaida;

    @FXML
    private TextField textFieldHoraChegada;

    @FXML
    private TextField textFieldQuantidadeAlunos;

    @FXML
    private TextArea textAreaObservacao;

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

    @FXML
    private Button buttonIniciar;

    @FXML
    private Button buttonTerminar;

    private ObservableList<RegistroDeViagem> observableListViagens;
    private ObservableList<Motorista> observableListMotoristas;

    private List<RegistroDeViagem> listViagens;
    private List<Motorista> listMotoristas;

    private final Database database = DatabaseFactory.getDatabase("postgresql");
    private Connection connection;

    private final MotoristaDAO motoristaDAO = new MotoristaDAO();
    private final RegistroDeViagemDAO viagemDAO = new RegistroDeViagemDAO();

    private final String[] rotas = {
        "Cachoeiro de Itapemirim x Marataízes",
        "Cachoeiro de Itapemirim x Alegre",
        "Cachoeiro de Itapemirim x Castelo",
        "Cachoeiro de Itapemirim x Guaçuí",
        "Cachoeiro de Itapemirim x Iúna",
        "Marataízes x Itapemirim",
        "Alegre x Guaçuí",
        "Castelo x Cachoeiro de Itapemirim",
        "Mimoso do Sul x Cachoeiro de Itapemirim",
        "Piúma x Anchieta"
    };

    private ObservableList<String> rotasBase;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        tableColumnViagemMotorista.setCellValueFactory(new PropertyValueFactory<>("nomeMotorista"));
        tableColumnViagemRota.setCellValueFactory(new PropertyValueFactory<>("rota"));
        tableColumnViagemData.setCellValueFactory(new PropertyValueFactory<>("dataViagem"));
        tableColumnViagemHoraSaida.setCellValueFactory(new PropertyValueFactory<>("horaSaida"));
        tableColumnViagemStatus.setCellValueFactory(new PropertyValueFactory<>("status"));

        connection = database.conectar();

        if (connection == null) {
            Logger.getLogger(FXMLRegistroDeViagemController.class.getName())
                    .log(Level.WARNING, "Não foi possível conectar ao banco PostgreSQL.");
            return;
        }

        motoristaDAO.setConnection(connection);
        viagemDAO.setConnection(connection);

        carregarComboBoxMotoristas();
        carregarComboBoxRotas();
        carregarTableViewRegistrosViagem();

        tableViewRegistrosViagem.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldValue, newValue) -> selecionarItemTableView(newValue)
        );
    }

    public void carregarComboBoxMotoristas() {
        listMotoristas = motoristaDAO.listar();
        observableListMotoristas = FXCollections.observableArrayList(listMotoristas);
        comboBoxMotorista.setItems(observableListMotoristas);
    }

    public void carregarComboBoxRotas() {
        rotasBase = FXCollections.observableArrayList(rotas);
        comboBoxRotaViagem.setItems(rotasBase);
        comboBoxRotaViagem.setEditable(true);

        comboBoxRotaViagem.getEditor().textProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue == null || newValue.trim().isEmpty()) {
                comboBoxRotaViagem.setItems(rotasBase);
                return;
            }
            ObservableList<String> rotasFiltradas = FXCollections.observableArrayList();
            for (String rota : rotasBase) {
                if (rota.toLowerCase().contains(newValue.toLowerCase())) {
                    rotasFiltradas.add(rota);
                }
            }
            comboBoxRotaViagem.setItems(rotasFiltradas);
            if (!rotasFiltradas.isEmpty()) {
                comboBoxRotaViagem.show();
            }
        });
    }

    private String getRotaSelecionada() {
        if (comboBoxRotaViagem.getEditor() != null && comboBoxRotaViagem.getEditor().getText() != null) {
            return comboBoxRotaViagem.getEditor().getText().trim();
        }
        if (comboBoxRotaViagem.getValue() != null) {
            return comboBoxRotaViagem.getValue().trim();
        }
        return "";
    }

    public void carregarTableViewRegistrosViagem() {
        listViagens = viagemDAO.listar();
        observableListViagens = FXCollections.observableArrayList(listViagens);
        tableViewRegistrosViagem.setItems(observableListViagens);
    }

    public void selecionarItemTableView(RegistroDeViagem viagem) {
        if (viagem != null) {
            comboBoxMotorista.setValue(viagem.getMotorista());
            comboBoxRotaViagem.getEditor().setText(viagem.getRota());

            if (viagem.getDataViagem() != null) {
                datePickerDataViagem.setValue(viagem.getDataViagem().toLocalDate());
            } else {
                datePickerDataViagem.setValue(null);
            }

            textFieldHoraSaida.setText(viagem.getHoraSaida());
            textFieldHoraChegada.setText(viagem.getHoraChegada());
            textFieldQuantidadeAlunos.setText(String.valueOf(viagem.getQuantidadeAlunos()));
            textAreaObservacao.setText(viagem.getObservacao());
        } else {
            limparCampos();
        }
    }

    public void limparCampos() {
        comboBoxMotorista.setValue(null);
        comboBoxRotaViagem.setValue(null);
        comboBoxRotaViagem.getEditor().clear();
        comboBoxRotaViagem.setItems(rotasBase);
        datePickerDataViagem.setValue(null);
        textFieldHoraSaida.setText("");
        textFieldHoraChegada.setText("");
        textFieldQuantidadeAlunos.setText("");
        textAreaObservacao.setText("");
    }

    public boolean validouCampos() {
        String errorMessage = "";

        if (comboBoxMotorista.getValue() == null) {
            errorMessage += "Motorista é obrigatório!\n";
        }

        if (getRotaSelecionada().isEmpty()) {
            errorMessage += "Rota é obrigatória!\n";
        } else if (getRotaSelecionada().length() > 100) {
            errorMessage += "Rota deve ter no máximo 100 caracteres!\n";
        }

        if (datePickerDataViagem.getValue() == null) {
            errorMessage += "Data da viagem é obrigatória!\n";
        }

        if (textFieldHoraSaida.getText() == null || textFieldHoraSaida.getText().trim().isEmpty()) {
            errorMessage += "Hora de saída é obrigatória!\n";
        } else if (!textFieldHoraSaida.getText().trim().matches("\\d{2}:\\d{2}")) {
            errorMessage += "Hora de saída deve estar no formato HH:MM!\n";
        }

        if (textFieldHoraChegada.getText() != null && !textFieldHoraChegada.getText().trim().isEmpty()) {
            if (!textFieldHoraChegada.getText().trim().matches("\\d{2}:\\d{2}")) {
                errorMessage += "Hora de chegada deve estar no formato HH:MM!\n";
            }
        }

        if (textFieldQuantidadeAlunos.getText() == null || textFieldQuantidadeAlunos.getText().trim().isEmpty()) {
            errorMessage += "Quantidade de alunos é obrigatória!\n";
        } else {
            try {
                int qtd = Integer.parseInt(textFieldQuantidadeAlunos.getText().trim());
                if (qtd < 0) {
                    errorMessage += "Quantidade de alunos não pode ser negativa!\n";
                }
            } catch (NumberFormatException e) {
                errorMessage += "Quantidade de alunos deve ser um número inteiro!\n";
            }
        }

        if (textAreaObservacao.getText() != null && textAreaObservacao.getText().trim().length() > 255) {
            errorMessage += "Observação deve ter no máximo 255 caracteres!\n";
        }

        if (errorMessage.isEmpty()) {
            return true;
        } else {
            mostrarAlertaErro("Erro no registro", "Campos inválidos, por favor, corrija...", errorMessage);
            return false;
        }
    }

    public RegistroDeViagem montarViagemPelosCampos() {
        RegistroDeViagem viagem = new RegistroDeViagem();

        viagem.setMotorista(comboBoxMotorista.getValue());
        viagem.setRota(getRotaSelecionada());
        viagem.setDataViagem(Date.valueOf(datePickerDataViagem.getValue()));
        viagem.setHoraSaida(textFieldHoraSaida.getText().trim());

        if (textFieldHoraChegada.getText() != null && !textFieldHoraChegada.getText().trim().isEmpty()) {
            viagem.setHoraChegada(textFieldHoraChegada.getText().trim());
        }

        viagem.setQuantidadeAlunos(Integer.parseInt(textFieldQuantidadeAlunos.getText().trim()));

        if (textAreaObservacao.getText() != null) {
            viagem.setObservacao(textAreaObservacao.getText().trim());
        }

        return viagem;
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
        tableViewRegistrosViagem.getSelectionModel().clearSelection();
        limparCampos();
    }

    @FXML
    public void handleButtonInserir() {
        if (tableViewRegistrosViagem.getSelectionModel().getSelectedItem() != null) {
            mostrarAlertaErro("Registro de Viagem", "Limpe a seleção", "Antes de inserir, limpe a seleção da tabela.");
            return;
        }
        if (validouCampos()) {
            RegistroDeViagem viagem = montarViagemPelosCampos();
            boolean inseriu = viagemDAO.inserir(viagem);

            if (inseriu) {
                carregarTableViewRegistrosViagem();
                limparCampos();
                mostrarAlertaInformacao("Registro de Viagem", "Viagem registrada com sucesso!", "A viagem foi inserida no sistema.");
            } else {
                mostrarAlertaErro("Erro ao inserir", "Não foi possível registrar a viagem.", viagemDAO.getMensagemErro());
            }
        }
    }

    @FXML
    public void handleButtonAlterar() {
        if (tableViewRegistrosViagem.getSelectionModel().getSelectedItem() == null) {
            mostrarAlertaErro("Registro de Viagem", "Nenhum registro selecionado", "Selecione um registro na tabela.");
            return;
        }
        if (validouCampos()) {
            RegistroDeViagem viagemSelecionada = tableViewRegistrosViagem.getSelectionModel().getSelectedItem();
            RegistroDeViagem viagem = montarViagemPelosCampos();
            viagem.setCodigo(viagemSelecionada.getCodigo());

            boolean alterou = viagemDAO.alterar(viagem);

            if (alterou) {
                carregarTableViewRegistrosViagem();
                limparCampos();
                tableViewRegistrosViagem.getSelectionModel().clearSelection();
                mostrarAlertaInformacao("Registro de Viagem", "Viagem alterada com sucesso!", "Os dados foram atualizados.");
            } else {
                mostrarAlertaErro("Erro ao alterar", "Não foi possível alterar a viagem.", viagemDAO.getMensagemErro());
            }
        }
    }

    @FXML
    public void handleButtonRemover() {
        if (tableViewRegistrosViagem.getSelectionModel().getSelectedItem() == null) {
            mostrarAlertaErro("Registro de Viagem", "Nenhum registro selecionado", "Selecione um registro na tabela.");
            return;
        }
        RegistroDeViagem viagem = tableViewRegistrosViagem.getSelectionModel().getSelectedItem();
        boolean removeu = viagemDAO.remover(viagem);

        if (removeu) {
            carregarTableViewRegistrosViagem();
            limparCampos();
            tableViewRegistrosViagem.getSelectionModel().clearSelection();
            mostrarAlertaInformacao("Registro de Viagem", "Viagem removida com sucesso!", "O registro foi removido.");
        } else {
            mostrarAlertaErro("Erro ao remover", "Não foi possível remover a viagem.", viagemDAO.getMensagemErro());
        }
    }

    @FXML
    public void handleButtonIniciar() {
        if (tableViewRegistrosViagem.getSelectionModel().getSelectedItem() == null) {
            mostrarAlertaErro("Registro de Viagem", "Nenhum registro selecionado", "Selecione uma viagem na tabela para iniciar.");
            return;
        }
        RegistroDeViagem viagem = tableViewRegistrosViagem.getSelectionModel().getSelectedItem();
        
        if ("Iniciada".equals(viagem.getStatus())) {
            mostrarAlertaErro("Registro de Viagem", "Viagem já iniciada", "Esta viagem já está em andamento.");
            return;
        }

        if ("Terminada".equals(viagem.getStatus())) {
            mostrarAlertaErro("Registro de Viagem", "Viagem já terminada", "Esta viagem já foi concluída e não pode ser reiniciada.");
            return;
        }
  
        // REGRA DE NEGÓCIO - RN03: Um motorista só pode iniciar uma nova viagem 

        for (RegistroDeViagem v : listViagens) {
            if (v.getCodigo() != viagem.getCodigo()
                    && "Iniciada".equals(v.getStatus())
                    && v.getMotorista() != null
                    && viagem.getMotorista() != null
                    && v.getMotorista().getCodigo() == viagem.getMotorista().getCodigo()) {
                mostrarAlertaErro(
                        "Regra de Negócio - RN03",
                        "Motorista já possui viagem em andamento",
                        "O motorista " + viagem.getNomeMotorista() + " já possui outra viagem em andamento (Cód. " + v.getCodigo() + "). "
                        + "Finalize a viagem atual antes de iniciar uma nova."
                );
                return;
            }
        }
        
        viagem.setStatus("Iniciada");
        boolean alterou = viagemDAO.alterarStatus(viagem);

        if (alterou) {
            carregarTableViewRegistrosViagem();
            tableViewRegistrosViagem.getSelectionModel().clearSelection();
            limparCampos();
            mostrarAlertaInformacao("Registro de Viagem", "Viagem iniciada!", "A viagem agora está em andamento.");
        } else {
            mostrarAlertaErro("Erro", "Não foi possível iniciar a viagem.", viagemDAO.getMensagemErro());
        }
    }

    @FXML
    public void handleButtonTerminar() {
        if (tableViewRegistrosViagem.getSelectionModel().getSelectedItem() == null) {
            mostrarAlertaErro("Registro de Viagem", "Nenhum registro selecionado", "Selecione uma viagem na tabela para terminar.");
            return;
        }
        RegistroDeViagem viagem = tableViewRegistrosViagem.getSelectionModel().getSelectedItem();
        
        if (!"Iniciada".equals(viagem.getStatus())) {
            mostrarAlertaErro("Registro de Viagem", "Viagem não está em andamento", "Somente viagens com status 'Iniciada' podem ser encerradas.");
            return;
        }

        // REGRA DE NEGÓCIO - RN04: O encerramento da viagem só pode ser realizado 
        Motorista motoristaSelecionado = comboBoxMotorista.getValue();
        if (motoristaSelecionado == null) {
            mostrarAlertaErro(
                    "Regra de Negócio - RN04",
                    "Motorista não selecionado",
                    "Selecione o motorista no formulário para confirmar o encerramento da viagem. "
                    + "Somente o motorista que iniciou a viagem pode encerrá-la."
            );
            return;
        }

        if (viagem.getMotorista() != null && motoristaSelecionado.getCodigo() != viagem.getMotorista().getCodigo()) {
            mostrarAlertaErro(
                    "Regra de Negócio - RN04",
                    "Motorista diferente",
                    "O encerramento da viagem só pode ser realizado pelo motorista que a iniciou ("
                    + viagem.getNomeMotorista() + "). O motorista selecionado é " + motoristaSelecionado.getNome() + "."
            );
            return;
        }
        
        viagem.setStatus("Terminada");
        boolean alterou = viagemDAO.alterarStatus(viagem);

        if (alterou) {
            carregarTableViewRegistrosViagem();
            tableViewRegistrosViagem.getSelectionModel().clearSelection();
            limparCampos();
            mostrarAlertaInformacao("Registro de Viagem", "Viagem terminada!", "A viagem foi concluída com sucesso.");
        } else {
            mostrarAlertaErro("Erro", "Não foi possível terminar a viagem.", viagemDAO.getMensagemErro());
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
