package javafx.controller;

import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Method;
import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;
import java.util.ResourceBundle;
import java.util.logging.Level;
import java.util.logging.Logger;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.model.database.Database;
import javafx.model.database.DatabaseFactory;
import javafx.model.domain.Aluno;
import javafx.model.domain.Motorista;
import javafx.model.domain.RegistroDeAcesso;
import javafx.model.domain.RegistroDeViagem;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;

public class FXMLRelatorioController implements Initializable {

    @FXML private Button buttonVoltar;
    @FXML private Button buttonImprimir;
    @FXML private Button buttonFiltrar;
    @FXML private Label labelTitulo;
    @FXML private Label labelDescricao;

    // Filtros
    @FXML private HBox hboxFiltroViagens;
    @FXML private ComboBox<Motorista> comboBoxMotorista;
    
    @FXML private HBox hboxFiltroAcessos;
    @FXML private ComboBox<Aluno> comboBoxFiltroAluno;
    
    @FXML private HBox hboxFiltroAlunos;
    @FXML private ComboBox<String> comboBoxFiltroSituacaoAluno;
    
    @FXML private HBox hboxFiltroMotoristas;
    @FXML private ComboBox<String> comboBoxFiltroSituacaoMotorista;

    @FXML private TabPane tabPane;
    @FXML private Tab tabViagens;
    @FXML private Tab tabAcessos;
    @FXML private Tab tabAlunos;
    @FXML private Tab tabMotoristas;

    // Tabela Viagens
    @FXML private TableView<RegistroDeViagem> tableViewViagens;
    @FXML private TableColumn<RegistroDeViagem, Integer> colCodigo;
    @FXML private TableColumn<RegistroDeViagem, String> colMotorista;
    @FXML private TableColumn<RegistroDeViagem, String> colCNH;
    @FXML private TableColumn<RegistroDeViagem, String> colRota;
    @FXML private TableColumn<RegistroDeViagem, String> colData;
    @FXML private TableColumn<RegistroDeViagem, String> colHoraSaida;
    @FXML private TableColumn<RegistroDeViagem, String> colHoraChegada;
    @FXML private TableColumn<RegistroDeViagem, Integer> colQtdAlunos;
    @FXML private TableColumn<RegistroDeViagem, String> colObservacao;

    // Tabela Acessos
    @FXML private TableView<RegistroDeAcesso> tableViewAcessos;
    @FXML private TableColumn<RegistroDeAcesso, Integer> colAcessoCodigo;
    @FXML private TableColumn<RegistroDeAcesso, String> colAcessoAluno;
    @FXML private TableColumn<RegistroDeAcesso, String> colAcessoCpf;
    @FXML private TableColumn<RegistroDeAcesso, String> colAcessoSituacao;
    @FXML private TableColumn<RegistroDeAcesso, String> colAcessoRota;
    @FXML private TableColumn<RegistroDeAcesso, String> colAcessoData;
    @FXML private TableColumn<RegistroDeAcesso, String> colAcessoEntrada;
    @FXML private TableColumn<RegistroDeAcesso, String> colAcessoSaida;
    @FXML private TableColumn<RegistroDeAcesso, String> colAcessoMotorista;

    // Tabela Alunos
    @FXML private TableView<AlunoDTO> tableViewAlunos;
    @FXML private TableColumn<AlunoDTO, Integer> colAlunoCodigo;
    @FXML private TableColumn<AlunoDTO, String> colAlunoNome;
    @FXML private TableColumn<AlunoDTO, String> colAlunoCpf;
    @FXML private TableColumn<AlunoDTO, String> colAlunoNascimento;
    @FXML private TableColumn<AlunoDTO, String> colAlunoEndereco;
    @FXML private TableColumn<AlunoDTO, String> colAlunoTelefone;
    @FXML private TableColumn<AlunoDTO, String> colAlunoResponsavel;
    @FXML private TableColumn<AlunoDTO, String> colAlunoSituacao;
    @FXML private TableColumn<AlunoDTO, Integer> colAlunoTotalAcessos;

    // Tabela Motoristas
    @FXML private TableView<MotoristaDTO> tableViewMotoristas;
    @FXML private TableColumn<MotoristaDTO, Integer> colMotoristaCodigo;
    @FXML private TableColumn<MotoristaDTO, String> colMotoristaNome;
    @FXML private TableColumn<MotoristaDTO, String> colMotoristaCpf;
    @FXML private TableColumn<MotoristaDTO, String> colMotoristaCnh;
    @FXML private TableColumn<MotoristaDTO, String> colMotoristaValidade;
    @FXML private TableColumn<MotoristaDTO, String> colMotoristaCategoria;
    @FXML private TableColumn<MotoristaDTO, String> colMotoristaTelefone;
    @FXML private TableColumn<MotoristaDTO, String> colMotoristaSituacao;
    @FXML private TableColumn<MotoristaDTO, Integer> colMotoristaTotalViagens;
    @FXML private TableColumn<MotoristaDTO, Integer> colMotoristaTotalAlunos;

    @FXML private Label labelTotalRegistros;
    @FXML private Label labelSomaAlunos;
    @FXML private Label labelMediaAlunos;

    private final Database database = DatabaseFactory.getDatabase("postgresql");
    private Connection connection;
    private boolean conectado = false;

    private ObservableList<RegistroDeViagem> listaViagens = FXCollections.observableArrayList();
    private ObservableList<RegistroDeAcesso> listaAcessos = FXCollections.observableArrayList();
    private ObservableList<AlunoDTO> listaAlunos = FXCollections.observableArrayList();
    private ObservableList<MotoristaDTO> listaMotoristas = FXCollections.observableArrayList();

    public class AlunoDTO {
        public Aluno aluno;
        public int totalAcessos;
    }

    public class MotoristaDTO {
        public Motorista motorista;
        public int totalViagens;
        public int totalAlunos;
    }

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        connection = database.conectar();

        if (connection == null) {
            Logger.getLogger(FXMLRelatorioController.class.getName())
                    .log(Level.WARNING, "Não foi possível conectar ao banco PostgreSQL.");
            conectado = false;
        } else {
            conectado = true;
        }

        configurarColunas();
        carregarFiltros();
        
        tabPane.getSelectionModel().selectedItemProperty().addListener((obs, oldTab, newTab) -> {
            atualizarVisibilidadeFiltros(newTab);
            handleFiltrar();
        });

        atualizarVisibilidadeFiltros(tabPane.getSelectionModel().getSelectedItem());
        handleFiltrar();
    }

    private void configurarColunas() {
        // Colunas Viagens
        colCodigo.setCellValueFactory(cellData -> new SimpleIntegerProperty(cellData.getValue().getCodigo()).asObject());
        colMotorista.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getNomeMotorista()));
        colCNH.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getMotorista() != null ? cellData.getValue().getMotorista().getCnh() : ""));
        colRota.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getRota()));
        colData.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getDataViagem() != null ? cellData.getValue().getDataViagem().toString() : ""));
        colHoraSaida.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getHoraSaida()));
        colHoraChegada.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getHoraChegada()));
        colQtdAlunos.setCellValueFactory(cellData -> new SimpleIntegerProperty(cellData.getValue().getQuantidadeAlunos()).asObject());
        colObservacao.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getObservacao()));

        // Colunas Acessos
        colAcessoCodigo.setCellValueFactory(cellData -> new SimpleIntegerProperty(cellData.getValue().getCodigo()).asObject());
        colAcessoAluno.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getNomeAluno()));
        colAcessoCpf.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getCpfAluno()));
        colAcessoSituacao.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getSituacaoAluno()));
        colAcessoRota.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getRotaViagem()));
        colAcessoData.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getViagem() != null && cellData.getValue().getViagem().getDataViagem() != null ? cellData.getValue().getViagem().getDataViagem().toString() : ""));
        colAcessoEntrada.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getHoraEntrada()));
        colAcessoSaida.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getHoraSaida()));
        colAcessoMotorista.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getViagem() != null ? cellData.getValue().getViagem().getNomeMotorista() : ""));

        // Colunas Alunos
        colAlunoCodigo.setCellValueFactory(cellData -> new SimpleIntegerProperty(cellData.getValue().aluno.getCodigo()).asObject());
        colAlunoNome.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().aluno.getNome()));
        colAlunoCpf.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().aluno.getCpf()));
        colAlunoNascimento.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().aluno.getDataNascimento() != null ? cellData.getValue().aluno.getDataNascimento().toString() : ""));
        colAlunoEndereco.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().aluno.getEndereco()));
        colAlunoTelefone.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().aluno.getTelefone()));
        colAlunoResponsavel.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().aluno.getResponsavelLegal()));
        colAlunoSituacao.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().aluno.getSituacaoAcesso()));
        colAlunoTotalAcessos.setCellValueFactory(cellData -> new SimpleIntegerProperty(cellData.getValue().totalAcessos).asObject());

        // Colunas Motoristas
        colMotoristaCodigo.setCellValueFactory(cellData -> new SimpleIntegerProperty(cellData.getValue().motorista.getCodigo()).asObject());
        colMotoristaNome.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().motorista.getNome()));
        colMotoristaCpf.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().motorista.getCpf()));
        colMotoristaCnh.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().motorista.getCnh()));
        colMotoristaValidade.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().motorista.getValidadeCnh() != null ? cellData.getValue().motorista.getValidadeCnh().toString() : ""));
        colMotoristaCategoria.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().motorista.getCategoriaCnh()));
        colMotoristaTelefone.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().motorista.getTelefone()));
        colMotoristaSituacao.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().motorista.getSituacao()));
        colMotoristaTotalViagens.setCellValueFactory(cellData -> new SimpleIntegerProperty(cellData.getValue().totalViagens).asObject());
        colMotoristaTotalAlunos.setCellValueFactory(cellData -> new SimpleIntegerProperty(cellData.getValue().totalAlunos).asObject());
    }

    private void atualizarVisibilidadeFiltros(Tab activeTab) {
        hboxFiltroViagens.setVisible(false); hboxFiltroViagens.setManaged(false);
        hboxFiltroAcessos.setVisible(false); hboxFiltroAcessos.setManaged(false);
        hboxFiltroAlunos.setVisible(false); hboxFiltroAlunos.setManaged(false);
        hboxFiltroMotoristas.setVisible(false); hboxFiltroMotoristas.setManaged(false);
        
        labelSomaAlunos.setVisible(false);
        labelMediaAlunos.setVisible(false);

        if (activeTab == tabViagens) {
            hboxFiltroViagens.setVisible(true); hboxFiltroViagens.setManaged(true);
            labelTitulo.setText("Relatório de Viagens por Motorista");
            labelDescricao.setText("Listagem de viagens com informações do motorista e totais de alunos transportados.");
            labelSomaAlunos.setVisible(true);
            labelMediaAlunos.setVisible(true);
        } else if (activeTab == tabAcessos) {
            hboxFiltroAcessos.setVisible(true); hboxFiltroAcessos.setManaged(true);
            labelTitulo.setText("Relatório de Acessos por Aluno");
            labelDescricao.setText("Listagem de embarques e desembarques de alunos.");
        } else if (activeTab == tabAlunos) {
            hboxFiltroAlunos.setVisible(true); hboxFiltroAlunos.setManaged(true);
            labelTitulo.setText("Relatório de Alunos");
            labelDescricao.setText("Listagem de alunos cadastrados e total de acessos.");
        } else if (activeTab == tabMotoristas) {
            hboxFiltroMotoristas.setVisible(true); hboxFiltroMotoristas.setManaged(true);
            labelTitulo.setText("Relatório de Motoristas");
            labelDescricao.setText("Listagem de motoristas cadastrados e total de viagens realizadas.");
        }
    }

    private void carregarFiltros() {
        if (!conectado) return;

        try {
            // Filtro Motoristas
            String sqlMot = "SELECT codigo, nome FROM motoristas ORDER BY nome";
            PreparedStatement stmtMot = connection.prepareStatement(sqlMot);
            ResultSet rsMot = stmtMot.executeQuery();
            ObservableList<Motorista> motoristas = FXCollections.observableArrayList();
            Motorista todosMot = new Motorista(); todosMot.setCodigo(0); todosMot.setNome("Todos os motoristas");
            motoristas.add(todosMot);
            while (rsMot.next()) {
                Motorista m = new Motorista(); m.setCodigo(rsMot.getInt("codigo")); m.setNome(rsMot.getString("nome"));
                motoristas.add(m);
            }
            comboBoxMotorista.setItems(motoristas);
            comboBoxMotorista.setValue(todosMot);

            // Filtro Alunos
            String sqlAlu = "SELECT codigo, nome FROM alunos ORDER BY nome";
            PreparedStatement stmtAlu = connection.prepareStatement(sqlAlu);
            ResultSet rsAlu = stmtAlu.executeQuery();
            ObservableList<Aluno> alunos = FXCollections.observableArrayList();
            Aluno todosAlu = new Aluno(); todosAlu.setCodigo(0); todosAlu.setNome("Todos os alunos");
            alunos.add(todosAlu);
            while (rsAlu.next()) {
                Aluno a = new Aluno(); a.setCodigo(rsAlu.getInt("codigo")); a.setNome(rsAlu.getString("nome"));
                alunos.add(a);
            }
            comboBoxFiltroAluno.setItems(alunos);
            comboBoxFiltroAluno.setValue(todosAlu);

            // Filtro Situacoes
            ObservableList<String> sitAluno = FXCollections.observableArrayList("Todas as situações", "Ativo", "Bloqueado");
            comboBoxFiltroSituacaoAluno.setItems(sitAluno);
            comboBoxFiltroSituacaoAluno.setValue("Todas as situações");

            ObservableList<String> sitMot = FXCollections.observableArrayList("Todas as situações", "Ativo", "Inativo");
            comboBoxFiltroSituacaoMotorista.setItems(sitMot);
            comboBoxFiltroSituacaoMotorista.setValue("Todas as situações");

        } catch (SQLException ex) {
            Logger.getLogger(FXMLRelatorioController.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    @FXML
    private void handleFiltrar() {
        Tab activeTab = tabPane.getSelectionModel().getSelectedItem();
        if (activeTab == tabViagens) carregarDadosViagens();
        else if (activeTab == tabAcessos) carregarDadosAcessos();
        else if (activeTab == tabAlunos) carregarDadosAlunos();
        else if (activeTab == tabMotoristas) carregarDadosMotoristas();
    }

    private void carregarDadosViagens() {
        listaViagens.clear();
        if (!conectado) return;
        try {
            String sql = "SELECT rv.*, m.codigo AS m_cod, m.nome AS m_nome, m.cpf AS m_cpf, m.cnh AS m_cnh "
                       + "FROM registros_viagem rv INNER JOIN motoristas m ON m.codigo = rv.motorista_codigo ";
            Motorista m = comboBoxMotorista.getValue();
            if (m != null && m.getCodigo() > 0) sql += "WHERE rv.motorista_codigo = ? ";
            sql += "ORDER BY rv.data_viagem DESC, rv.hora_saida DESC";

            PreparedStatement stmt = connection.prepareStatement(sql);
            if (m != null && m.getCodigo() > 0) stmt.setInt(1, m.getCodigo());

            ResultSet rs = stmt.executeQuery();
            int somaAlunos = 0;
            while (rs.next()) {
                Motorista mot = new Motorista(); mot.setCodigo(rs.getInt("m_cod")); mot.setNome(rs.getString("m_nome")); mot.setCnh(rs.getString("m_cnh"));
                RegistroDeViagem v = new RegistroDeViagem(); v.setCodigo(rs.getInt("codigo")); v.setMotorista(mot);
                v.setRota(rs.getString("rota")); v.setDataViagem(rs.getDate("data_viagem"));
                v.setHoraSaida(rs.getString("hora_saida")); v.setHoraChegada(rs.getString("hora_chegada"));
                v.setQuantidadeAlunos(rs.getInt("quantidade_alunos")); v.setObservacao(rs.getString("observacao"));
                listaViagens.add(v);
                somaAlunos += v.getQuantidadeAlunos();
            }
            tableViewViagens.setItems(listaViagens);
            labelTotalRegistros.setText("Total de registros: " + listaViagens.size());
            labelSomaAlunos.setText("Total de alunos transportados: " + somaAlunos);
            labelMediaAlunos.setText(String.format("Média de alunos por viagem: %.1f", listaViagens.size() > 0 ? (double)somaAlunos / listaViagens.size() : 0));
        } catch (SQLException ex) {
            Logger.getLogger(FXMLRelatorioController.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    private void carregarDadosAcessos() {
        listaAcessos.clear();
        if (!conectado) return;
        try {
            String sql = "SELECT ra.*, a.nome AS a_nome, a.cpf AS a_cpf, a.situacao_acesso AS a_sit, "
                       + "rv.rota AS v_rota, rv.data_viagem AS v_data, m.nome AS m_nome "
                       + "FROM registros_acesso ra "
                       + "INNER JOIN alunos a ON a.codigo = ra.aluno_codigo "
                       + "INNER JOIN registros_viagem rv ON rv.codigo = ra.viagem_codigo "
                       + "INNER JOIN motoristas m ON m.codigo = rv.motorista_codigo ";
            Aluno alu = comboBoxFiltroAluno.getValue();
            if (alu != null && alu.getCodigo() > 0) sql += "WHERE ra.aluno_codigo = ? ";
            sql += "ORDER BY rv.data_viagem DESC, ra.horario_registro DESC";

            PreparedStatement stmt = connection.prepareStatement(sql);
            if (alu != null && alu.getCodigo() > 0) stmt.setInt(1, alu.getCodigo());

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Aluno a = new Aluno(); a.setNome(rs.getString("a_nome")); a.setCpf(rs.getString("a_cpf")); a.setSituacaoAcesso(rs.getString("a_sit"));
                Motorista m = new Motorista(); m.setNome(rs.getString("m_nome"));
                RegistroDeViagem v = new RegistroDeViagem(); v.setRota(rs.getString("v_rota")); v.setDataViagem(rs.getDate("v_data")); v.setMotorista(m);
                RegistroDeAcesso ra = new RegistroDeAcesso(); ra.setCodigo(rs.getInt("codigo"));
                ra.setAluno(a); ra.setViagem(v); ra.setHoraEntrada(rs.getString("hora_entrada")); ra.setHoraSaida(rs.getString("hora_saida"));
                listaAcessos.add(ra);
            }
            tableViewAcessos.setItems(listaAcessos);
            labelTotalRegistros.setText("Total de registros: " + listaAcessos.size());
        } catch (SQLException ex) {
            Logger.getLogger(FXMLRelatorioController.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    private void carregarDadosAlunos() {
        listaAlunos.clear();
        if (!conectado) return;
        try {
            String sql = "SELECT a.*, (SELECT COUNT(*) FROM registros_acesso ra WHERE ra.aluno_codigo = a.codigo) AS total_acessos "
                       + "FROM alunos a ";
            String sit = comboBoxFiltroSituacaoAluno.getValue();
            if (sit != null && !sit.equals("Todas as situações")) sql += "WHERE a.situacao_acesso = ? ";
            sql += "ORDER BY a.nome ASC";

            PreparedStatement stmt = connection.prepareStatement(sql);
            if (sit != null && !sit.equals("Todas as situações")) stmt.setString(1, sit);

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Aluno a = new Aluno(); a.setCodigo(rs.getInt("codigo")); a.setNome(rs.getString("nome"));
                a.setCpf(rs.getString("cpf")); a.setDataNascimento(rs.getDate("data_nascimento"));
                a.setEndereco(rs.getString("endereco")); a.setTelefone(rs.getString("telefone"));
                a.setResponsavelLegal(rs.getString("responsavel_legal")); a.setSituacaoAcesso(rs.getString("situacao_acesso"));
                AlunoDTO dto = new AlunoDTO(); dto.aluno = a; dto.totalAcessos = rs.getInt("total_acessos");
                listaAlunos.add(dto);
            }
            tableViewAlunos.setItems(listaAlunos);
            labelTotalRegistros.setText("Total de alunos: " + listaAlunos.size());
        } catch (SQLException ex) {
            Logger.getLogger(FXMLRelatorioController.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    private void carregarDadosMotoristas() {
        listaMotoristas.clear();
        if (!conectado) return;
        try {
            String sql = "SELECT m.*, "
                       + "(SELECT COUNT(*) FROM registros_viagem rv WHERE rv.motorista_codigo = m.codigo) AS total_viagens, "
                       + "(SELECT COALESCE(SUM(rv2.quantidade_alunos), 0) FROM registros_viagem rv2 WHERE rv2.motorista_codigo = m.codigo) AS total_alunos "
                       + "FROM motoristas m ";
            String sit = comboBoxFiltroSituacaoMotorista.getValue();
            if (sit != null && !sit.equals("Todas as situações")) sql += "WHERE m.situacao = ? ";
            sql += "ORDER BY m.nome ASC";

            PreparedStatement stmt = connection.prepareStatement(sql);
            if (sit != null && !sit.equals("Todas as situações")) stmt.setString(1, sit);

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Motorista m = new Motorista(); m.setCodigo(rs.getInt("codigo")); m.setNome(rs.getString("nome"));
                m.setCpf(rs.getString("cpf")); m.setCnh(rs.getString("cnh")); m.setValidadeCnh(rs.getDate("validade_cnh"));
                m.setCategoriaCnh(rs.getString("categoria_cnh")); m.setTelefone(rs.getString("telefone")); m.setSituacao(rs.getString("situacao"));
                MotoristaDTO dto = new MotoristaDTO(); dto.motorista = m; dto.totalViagens = rs.getInt("total_viagens"); dto.totalAlunos = rs.getInt("total_alunos");
                listaMotoristas.add(dto);
            }
            tableViewMotoristas.setItems(listaMotoristas);
            labelTotalRegistros.setText("Total de motoristas: " + listaMotoristas.size());
        } catch (SQLException ex) {
            Logger.getLogger(FXMLRelatorioController.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    @FXML
    private void handleImprimir() {
        if (!conectado) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Aviso"); alert.setHeaderText("Sem conexão com o banco de dados.");
            alert.show(); return;
        }

        try {
            Class.forName("net.sf.jasperreports.engine.JasperFillManager");
        } catch (ClassNotFoundException ex) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("JasperReports não encontrado"); alert.setContentText("Adicione os JARs do JasperReports ao projeto");
            alert.show(); return;
        }

        String nomeArquivo = "";
        String tituloRelatorio = "";
        Map<String, Object> parametros = new HashMap<>();
        Tab activeTab = tabPane.getSelectionModel().getSelectedItem();

        if (activeTab == tabViagens) {
            nomeArquivo = "viagens";
            Motorista m = comboBoxMotorista.getValue();
            int motId = (m != null && m.getCodigo() > 0) ? m.getCodigo() : 0;
            tituloRelatorio = (motId > 0) ? "Relatório de Viagens - " + m.getNome() : "Relatório de Viagens";
            parametros.put("MOTORISTA_ID", motId);

        } else if (activeTab == tabAcessos) {
            nomeArquivo = "acessos";
            Aluno a = comboBoxFiltroAluno.getValue();
            int aluId = (a != null && a.getCodigo() > 0) ? a.getCodigo() : 0;
            tituloRelatorio = (aluId > 0) ? "Relatório de Acessos - " + a.getNome() : "Relatório de Acessos";
            parametros.put("ALUNO_ID", aluId);

        } else if (activeTab == tabAlunos) {
            nomeArquivo = "alunos";
            String sit = comboBoxFiltroSituacaoAluno.getValue();
            String sitVal = (sit != null && !sit.equals("Todas as situações")) ? sit : "";
            tituloRelatorio = sitVal.isEmpty() ? "Relatório de Alunos" : "Relatório de Alunos - " + sitVal;
            parametros.put("SITUACAO", sitVal);

        } else if (activeTab == tabMotoristas) {
            nomeArquivo = "motoristas";
            String sit = comboBoxFiltroSituacaoMotorista.getValue();
            String sitVal = (sit != null && !sit.equals("Todas as situações")) ? sit : "";
            tituloRelatorio = sitVal.isEmpty() ? "Relatório de Motoristas" : "Relatório de Motoristas - " + sitVal;
            parametros.put("SITUACAO", sitVal);
        }

        imprimirRelatorio(nomeArquivo, tituloRelatorio, parametros);
    }

    private void imprimirRelatorio(String nomeArquivo, String tituloRelatorio, Map<String, Object> parametros) {
        try {
            // carrega o .jrxml do classpath
            InputStream jrxmlStream = getClass().getResourceAsStream("/relatorios/" + nomeArquivo + ".jrxml");
            if (jrxmlStream == null) {
                // tenta carregar o .jasper pre-compilado como alternativa
                jrxmlStream = getClass().getResourceAsStream("/relatorios/" + nomeArquivo + ".jasper");
            }
            if (jrxmlStream == null) {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Erro");
                alert.setContentText("Arquivo de relatório '" + nomeArquivo + "' não encontrado.");
                alert.show();
                return;
            }

            // configura contexto do jasper
            Class<?> defaultContextClass = Class.forName("net.sf.jasperreports.engine.DefaultJasperReportsContext");
            Method getInstanceMethod = defaultContextClass.getMethod("getInstance");
            Object context = getInstanceMethod.invoke(null);
            Method setPropertyMethod = defaultContextClass.getMethod("setProperty", String.class, String.class);
            setPropertyMethod.invoke(context, "net.sf.jasperreports.compiler.class", "net.sf.jasperreports.engine.design.JRJdtCompiler");
            setPropertyMethod.invoke(context, "net.sf.jasperreports.compiler.java.source", "1.8");
            setPropertyMethod.invoke(context, "net.sf.jasperreports.compiler.java.target", "1.8");

            // compila o jrxml
            Class<?> compileManagerClass = Class.forName("net.sf.jasperreports.engine.JasperCompileManager");
            Method compileReport = compileManagerClass.getMethod("compileReport", InputStream.class);
            Object jasperReport = compileReport.invoke(null, jrxmlStream);

            // preenche o relatorio com os dados do banco
            Class<?> fillManagerClass = Class.forName("net.sf.jasperreports.engine.JasperFillManager");
            Class<?> jasperReportClass = Class.forName("net.sf.jasperreports.engine.JasperReport");
            Method fillReport = fillManagerClass.getMethod("fillReport", jasperReportClass, Map.class, Connection.class);
            Object jasperPrint = fillReport.invoke(null, jasperReport, parametros, connection);

            // abre o JasperViewer para o usuario escolher o formato de exportacao
            abrirViewer(jasperPrint, tituloRelatorio);

        } catch (Exception ex) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Erro ao gerar relatório");
            alert.setContentText(ex.getMessage() != null ? ex.getMessage() : ex.toString());
            alert.show();
        }
    }

    /**
     * Abre o JasperViewer do JasperReports via reflexao.
     * O viewer possui botoes nativos para imprimir e exportar
     * nos formatos PDF, Excel, ODT, HTML, CSV, entre outros.
     */
    private void abrirViewer(Object jasperPrint, String tituloRelatorio) throws Exception {
        // JasperViewer.viewReport(jasperPrint, false)
        // o segundo parametro isExitOnClose=false evita fechar toda a app ao fechar o viewer
        Class<?> jasperPrintClass = Class.forName("net.sf.jasperreports.engine.JasperPrint");
        Class<?> viewerClass = Class.forName("net.sf.jasperreports.view.JasperViewer");
        Method viewReport = viewerClass.getMethod("viewReport", jasperPrintClass, boolean.class);
        viewReport.invoke(null, jasperPrint, false);
    }

    @FXML
    private void handleButtonVoltar() {
        try {
            URL fxml = getClass().getResource("/javafx/view/FXMLTelaInicial.fxml");
            Parent root = FXMLLoader.load(fxml);
            Scene scene = new Scene(root);
            URL css = getClass().getResource("/javafx/view/fxmltelainicial.css");
            if (css != null) scene.getStylesheets().add(css.toExternalForm());
            Stage stage = (Stage) buttonVoltar.getScene().getWindow();
            stage.setTitle("Sistema de Transporte Escolar");
            stage.setScene(scene);
            stage.show();
        } catch (IOException ex) {
            Logger.getLogger(FXMLRelatorioController.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
}
