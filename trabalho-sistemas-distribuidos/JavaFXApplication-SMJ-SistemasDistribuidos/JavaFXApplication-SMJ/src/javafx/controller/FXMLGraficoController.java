package javafx.controller;

import java.io.IOException;
import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ResourceBundle;
import java.util.logging.Level;
import java.util.logging.Logger;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.model.database.Database;
import javafx.model.database.DatabaseFactory;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.application.Platform;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import java.util.Set;

public class FXMLGraficoController implements Initializable {

    @FXML
    private Button buttonVoltar;
    @FXML
    private Label labelTitulo;
    @FXML
    private ComboBox<String> comboBoxTipo;
    @FXML
    private Label labelFiltroAno;
    @FXML
    private ComboBox<Integer> comboBoxAno;
    @FXML
    private Label labelFiltroCadastro;
    @FXML
    private ComboBox<String> comboBoxFiltro;
    @FXML
    private Button buttonAtualizar;
    @FXML
    private Label labelStatus;
    @FXML
    private VBox card4;
    @FXML
    private Label labelCard1Titulo;
    @FXML
    private Label labelCard1Valor;
    @FXML
    private Label labelCard2Titulo;
    @FXML
    private Label labelCard2Valor;
    @FXML
    private Label labelCard3Titulo;
    @FXML
    private Label labelCard3Valor;
    @FXML
    private Label labelCard4Titulo;
    @FXML
    private Label labelCard4Valor;

    // grafico
    @FXML
    private BarChart<String, Number> barChart;
    @FXML
    private CategoryAxis eixoX;
    @FXML
    private NumberAxis eixoY;

    // dados
    private final Database database = DatabaseFactory.getDatabase("postgresql");
    private Connection connection;
    private boolean conectado = false;

    private static final String TIPO_ACESSOS = "Acessos e Viagens";
    private static final String TIPO_CADASTROS = "Cadastros (Alunos e Motoristas)";

    private final String[] meses = {
        "Jan", "Fev", "Mar", "Abr", "Mai", "Jun",
        "Jul", "Ago", "Set", "Out", "Nov", "Dez"
    };

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        connection = database.conectar();
        conectado = (connection != null);

        if (!conectado) {
            Logger.getLogger(FXMLGraficoController.class.getName())
                    .log(Level.WARNING, "Não foi possível conectar ao banco.");
        } else {
            migrarDataCadastro();
        }
        comboBoxTipo.setItems(FXCollections.observableArrayList(TIPO_ACESSOS, TIPO_CADASTROS));
        comboBoxTipo.setValue(TIPO_ACESSOS);
        int anoAtual = LocalDate.now().getYear();
        ObservableList<Integer> anos = FXCollections.observableArrayList();
        for (int i = anoAtual - 3; i <= anoAtual + 1; i++) {
            anos.add(i);
        }
        comboBoxAno.setItems(anos);
        comboBoxAno.setValue(anoAtual);
        comboBoxFiltro.setItems(FXCollections.observableArrayList(
                "Visão Geral (Todos)",
                "Alunos por Situação",
                "Motoristas por Situação"
        ));
        comboBoxFiltro.setValue("Visão Geral (Todos)");

        barChart.setAnimated(false);
        aplicarModoAcessos();
    }

    @FXML
    private void handleButtonVoltar() {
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
            Logger.getLogger(FXMLGraficoController.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    @FXML
    private void handleTipoAlterado() {
        String tipo = comboBoxTipo.getValue();
        if (TIPO_ACESSOS.equals(tipo)) {
            aplicarModoAcessos();
        } else {
            aplicarModoCadastros();
        }
    }

    @FXML
    private void handleAnoAlterado() {
        if (comboBoxAno.getValue() == null) {
            return;
        }
        String tipo = comboBoxTipo.getValue();
        if (TIPO_ACESSOS.equals(tipo)) {
            carregarGraficoAcessos(comboBoxAno.getValue());
        } else {
            carregarGraficoCadastros();
        }
    }

    @FXML
    private void handleFiltroAlterado() {
        if (TIPO_CADASTROS.equals(comboBoxTipo.getValue())) {
            carregarGraficoCadastros();
        }
    }

    @FXML
    private void handleAtualizar() {
        String tipo = comboBoxTipo.getValue();
        if (TIPO_ACESSOS.equals(tipo)) {
            if (comboBoxAno.getValue() != null) {
                carregarGraficoAcessos(comboBoxAno.getValue());
            }
        } else {
            carregarGraficoCadastros();
        }
    }

    private void aplicarModoAcessos() {
        setVisivel(labelFiltroAno, true);
        setVisivel(comboBoxAno, true);
        setVisivel(labelFiltroCadastro, false);
        setVisivel(comboBoxFiltro, false);
        setVisivel(card4, false);

        labelTitulo.setText("Gráficos — Acessos e Viagens");
        eixoX.setLabel("Mês");
        eixoY.setLabel("Quantidade");

        if (comboBoxAno.getValue() != null) {
            carregarGraficoAcessos(comboBoxAno.getValue());
        }
    }

    private void carregarGraficoAcessos(int ano) {
        barChart.getData().clear();
        barChart.setTitle("Registros por Mês — " + ano);

        int totalAcessos = 0, totalViagens = 0, totalAlunosTransp = 0;
        int[] totaisAcessos = new int[12];
        int[] totaisViagens = new int[12];

        if (conectado) {
            try {
                String sql = "SELECT EXTRACT(MONTH FROM rv.data_viagem) AS mes, COUNT(*) AS total "
                        + "FROM registros_acesso ra "
                        + "INNER JOIN registros_viagem rv ON rv.codigo = ra.viagem_codigo "
                        + "WHERE EXTRACT(YEAR FROM rv.data_viagem) = ? "
                        + "GROUP BY EXTRACT(MONTH FROM rv.data_viagem) ORDER BY mes";
                PreparedStatement stmt = connection.prepareStatement(sql);
                stmt.setInt(1, ano);
                ResultSet rs = stmt.executeQuery();
                while (rs.next()) {
                    int mes = rs.getInt("mes");
                    int total = rs.getInt("total");
                    totaisAcessos[mes - 1] = total;
                    totalAcessos += total;
                }
            } catch (SQLException ex) {
                Logger.getLogger(FXMLGraficoController.class.getName()).log(Level.SEVERE, null, ex);
            }

            // viagens
            try {
                String sql = "SELECT EXTRACT(MONTH FROM data_viagem) AS mes, COUNT(*) AS total "
                        + "FROM registros_viagem "
                        + "WHERE EXTRACT(YEAR FROM data_viagem) = ? "
                        + "GROUP BY EXTRACT(MONTH FROM data_viagem) ORDER BY mes";
                PreparedStatement stmt = connection.prepareStatement(sql);
                stmt.setInt(1, ano);
                ResultSet rs = stmt.executeQuery();
                while (rs.next()) {
                    int mes = rs.getInt("mes");
                    int total = rs.getInt("total");
                    totaisViagens[mes - 1] = total;
                    totalViagens += total;
                }
            } catch (SQLException ex) {
                Logger.getLogger(FXMLGraficoController.class.getName()).log(Level.SEVERE, null, ex);
            }

            // total de alunos transportados
            try {
                String sql = "SELECT COALESCE(SUM(quantidade_alunos), 0) AS total "
                        + "FROM registros_viagem WHERE EXTRACT(YEAR FROM data_viagem) = ?";
                PreparedStatement stmt = connection.prepareStatement(sql);
                stmt.setInt(1, ano);
                ResultSet rs = stmt.executeQuery();
                if (rs.next()) {
                    totalAlunosTransp = rs.getInt("total");
                }
            } catch (SQLException ex) {
                Logger.getLogger(FXMLGraficoController.class.getName()).log(Level.SEVERE, null, ex);
            }
        }

        XYChart.Series<String, Number> serieAcessos = new XYChart.Series<>();
        XYChart.Series<String, Number> serieViagens = new XYChart.Series<>();
        serieAcessos.setName("Acessos " + ano);
        serieViagens.setName("Viagens " + ano);

        for (int i = 0; i < 12; i++) {
            final String mes = meses[i];
            final int va = totaisAcessos[i], vv = totaisViagens[i];

            XYChart.Data<String, Number> da = new XYChart.Data<>(mes, va);
            XYChart.Data<String, Number> dv = new XYChart.Data<>(mes, vv);

            da.nodeProperty().addListener((o, old, n) -> {
                if (n != null) {
                    n.setStyle("-fx-bar-fill: #3498DB;");
                    Tooltip.install(n, new Tooltip("Acessos em " + mes + "/" + ano + ": " + va));
                }
            });
            dv.nodeProperty().addListener((o, old, n) -> {
                if (n != null) {
                    n.setStyle("-fx-bar-fill: #E67E22;");
                    Tooltip.install(n, new Tooltip("Viagens em " + mes + "/" + ano + ": " + vv));
                }
            });

            serieAcessos.getData().add(da);
            serieViagens.getData().add(dv);
        }

        barChart.getData().addAll(serieAcessos, serieViagens);
        atualizarCoresLegenda(new String[]{"#3498DB", "#E67E22"});

        atualizarCard(labelCard1Titulo, labelCard1Valor, "Total de Acessos", String.valueOf(totalAcessos));
        atualizarCard(labelCard2Titulo, labelCard2Valor, "Total de Viagens", String.valueOf(totalViagens));
        atualizarCard(labelCard3Titulo, labelCard3Valor, "Alunos Transportados", String.valueOf(totalAlunosTransp));
    }

    // modo cadastros
    private void aplicarModoCadastros() {
        setVisivel(labelFiltroAno, true);
        setVisivel(comboBoxAno, true);
        setVisivel(labelFiltroCadastro, true);
        setVisivel(comboBoxFiltro, true);
        setVisivel(card4, true);

        labelTitulo.setText("Gráficos — Cadastros");
        eixoX.setLabel("Categoria");
        eixoY.setLabel("Quantidade");

        carregarGraficoCadastros();
    }

    private void carregarGraficoCadastros() {
        barChart.getData().clear();
        String filtro = comboBoxFiltro.getValue();
        if (filtro == null) {
            return;
        }

        int ano = comboBoxAno.getValue() != null ? comboBoxAno.getValue() : LocalDate.now().getYear();
        barChart.setTitle("Cadastros: " + filtro + " — " + ano);

        int totalAlunos = 0, alunosAtivos = 0, alunosInativos = 0;
        int totalMotoristas = 0, motoristasAtivos = 0, motoristasInativos = 0;
        if (conectado) {
            try {
                PreparedStatement stmt = connection.prepareStatement(
                        "SELECT situacao_acesso, COUNT(*) AS total FROM alunos "
                        + "WHERE EXTRACT(YEAR FROM data_cadastro) = ? "
                        + "GROUP BY situacao_acesso");
                stmt.setInt(1, ano);
                ResultSet rs = stmt.executeQuery();
                while (rs.next()) {
                    String sit = rs.getString("situacao_acesso");
                    int total = rs.getInt("total");
                    totalAlunos += total;
                    if ("Ativo".equalsIgnoreCase(sit)) {
                        alunosAtivos += total;
                    } else {
                        alunosInativos += total;
                    }
                }
            } catch (SQLException ex) {
                Logger.getLogger(FXMLGraficoController.class.getName()).log(Level.SEVERE, null, ex);
            }

            // busca motoristas por ano
            try {
                PreparedStatement stmt = connection.prepareStatement(
                        "SELECT situacao, COUNT(*) AS total FROM motoristas "
                        + "WHERE EXTRACT(YEAR FROM data_cadastro) = ? "
                        + "GROUP BY situacao");
                stmt.setInt(1, ano);
                ResultSet rs = stmt.executeQuery();
                while (rs.next()) {
                    String sit = rs.getString("situacao");
                    int total = rs.getInt("total");
                    totalMotoristas += total;
                    if ("Ativo".equalsIgnoreCase(sit)) {
                        motoristasAtivos += total;
                    } else {
                        motoristasInativos += total;
                    }
                }
            } catch (SQLException ex) {
                Logger.getLogger(FXMLGraficoController.class.getName()).log(Level.SEVERE, null, ex);
            }
        }
        atualizarCard(labelCard1Titulo, labelCard1Valor, "Total de Alunos (" + ano + ")", String.valueOf(totalAlunos));
        atualizarCard(labelCard2Titulo, labelCard2Valor, "Total de Motoristas (" + ano + ")", String.valueOf(totalMotoristas));
        atualizarCard(labelCard3Titulo, labelCard3Valor, "Alunos Ativos (" + ano + ")", String.valueOf(alunosAtivos));
        atualizarCard(labelCard4Titulo, labelCard4Valor, "Motoristas Ativos (" + ano + ")", String.valueOf(motoristasAtivos));

        if ("Visão Geral (Todos)".equals(filtro)) {
            XYChart.Series<String, Number> serieTotal = new XYChart.Series<>();
            XYChart.Series<String, Number> serieAtivos = new XYChart.Series<>();
            serieTotal.setName("Total " + ano);
            serieAtivos.setName("Ativos " + ano);

            final int tA = totalAlunos, tM = totalMotoristas, aA = alunosAtivos, aM = motoristasAtivos;
            serieTotal.getData().add(criarDado("Alunos", tA, "Total de Alunos em " + ano + ": " + tA, "#1A4D8F"));
            serieTotal.getData().add(criarDado("Motoristas", tM, "Total de Motoristas em " + ano + ": " + tM, "#1A4D8F"));
            serieAtivos.getData().add(criarDado("Alunos", aA, "Alunos Ativos em " + ano + ": " + aA, "#27AE60"));
            serieAtivos.getData().add(criarDado("Motoristas", aM, "Motoristas Ativos em " + ano + ": " + aM, "#27AE60"));
            barChart.getData().addAll(serieTotal, serieAtivos);
            atualizarCoresLegenda(new String[]{"#1A4D8F", "#27AE60"});

        } else if ("Alunos por Situação".equals(filtro)) {
            XYChart.Series<String, Number> serieAtivos = new XYChart.Series<>();
            XYChart.Series<String, Number> serieInativos = new XYChart.Series<>();
            serieAtivos.setName("Ativos " + ano);
            serieInativos.setName("Inativos/Bloqueados " + ano);
            final int at = alunosAtivos, ai = alunosInativos;
            serieAtivos.getData().add(criarDado("Alunos", at, "Alunos Ativos em " + ano + ": " + at, "#27AE60"));
            serieInativos.getData().add(criarDado("Alunos", ai, "Alunos Inativos em " + ano + ": " + ai, "#E74C3C"));
            barChart.getData().addAll(serieAtivos, serieInativos);
            atualizarCoresLegenda(new String[]{"#27AE60", "#E74C3C"});

        } else if ("Motoristas por Situação".equals(filtro)) {
            XYChart.Series<String, Number> serieAtivos = new XYChart.Series<>();
            XYChart.Series<String, Number> serieInativos = new XYChart.Series<>();
            serieAtivos.setName("Ativos " + ano);
            serieInativos.setName("Inativos " + ano);
            final int ma = motoristasAtivos, mi = motoristasInativos;
            serieAtivos.getData().add(criarDado("Motoristas", ma, "Motoristas Ativos em " + ano + ": " + ma, "#27AE60"));
            serieInativos.getData().add(criarDado("Motoristas", mi, "Motoristas Inativos em " + ano + ": " + mi, "#E74C3C"));
            barChart.getData().addAll(serieAtivos, serieInativos);
            atualizarCoresLegenda(new String[]{"#27AE60", "#E74C3C"});
        }
    }

    private XYChart.Data<String, Number> criarDado(String x, Number y, String tooltip, String cor) {
        XYChart.Data<String, Number> d = new XYChart.Data<>(x, y);
        d.nodeProperty().addListener((obs, old, node) -> {
            if (node != null) {
                node.setStyle("-fx-bar-fill: " + cor + ";");
                Tooltip.install(node, new Tooltip(tooltip));
            }
        });
        return d;
    }

    private void atualizarCoresLegenda(String[] cores) {
        Platform.runLater(() -> Platform.runLater(() -> {
            Set<Node> legendItems = barChart.lookupAll(".chart-legend-item-symbol");
            int i = 0;
            for (Node item : legendItems) {
                if (i < cores.length) {
                    item.setStyle("-fx-background-color: " + cores[i] + ";");
                }
                i++;
            }
        }));
    }

    private void atualizarCard(Label titulo, Label valor, String t, String v) {
        if (titulo != null) {
            titulo.setText(t);
        }
        if (valor != null) {
            valor.setText(v);
        }
    }

    private void setVisivel(javafx.scene.Node node, boolean visivel) {
        node.setVisible(visivel);
        node.setManaged(visivel);
    }

    private void migrarDataCadastro() {
        try {
            connection.createStatement().execute(
                    "ALTER TABLE alunos ADD COLUMN IF NOT EXISTS data_cadastro DATE NOT NULL DEFAULT CURRENT_DATE");
        } catch (SQLException ex) {
            Logger.getLogger(FXMLGraficoController.class.getName())
                    .log(Level.WARNING, "Migração data_cadastro (alunos): " + ex.getMessage());
        }
        try {
            connection.createStatement().execute(
                    "ALTER TABLE motoristas ADD COLUMN IF NOT EXISTS data_cadastro DATE NOT NULL DEFAULT CURRENT_DATE");
        } catch (SQLException ex) {
            Logger.getLogger(FXMLGraficoController.class.getName())
                    .log(Level.WARNING, "Migração data_cadastro (motoristas): " + ex.getMessage());
        }
    }
}
