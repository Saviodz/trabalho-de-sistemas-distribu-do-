package javafx.controller;

import java.io.IOException;
import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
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
import javafx.stage.Stage;
import java.util.Set;

public class FXMLGraficoCadastrosController implements Initializable {

    @FXML
    private BarChart<String, Number> barChartCadastros;

    @FXML
    private CategoryAxis eixoX;

    @FXML
    private NumberAxis eixoY;

    @FXML
    private ComboBox<String> comboBoxFiltro;

    @FXML
    private Button buttonVoltar;

    @FXML
    private Label labelTotalAlunos;

    @FXML
    private Label labelTotalMotoristas;

    @FXML
    private Label labelAlunosAtivos;

    @FXML
    private Label labelMotoristasAtivos;

    private final Database database = DatabaseFactory.getDatabase("postgresql");
    private Connection connection;
    private boolean conectado = false;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        connection = database.conectar();

        if (connection == null) {
            Logger.getLogger(FXMLGraficoCadastrosController.class.getName())
                    .log(Level.WARNING, "Não foi possível conectar ao banco PostgreSQL.");
            conectado = false;
        } else {
            conectado = true;
        }

        ObservableList<String> filtros = FXCollections.observableArrayList(
                "Visão Geral (Todos)",
                "Alunos por Situação",
                "Motoristas por Situação"
        );
        comboBoxFiltro.setItems(filtros);
        comboBoxFiltro.setValue("Visão Geral (Todos)");

        eixoX.setLabel("Categoria");
        eixoY.setLabel("Quantidade");
        barChartCadastros.setAnimated(false);

        carregarGrafico();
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
            Logger.getLogger(FXMLGraficoCadastrosController.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    @FXML
    private void handleFiltroAlterado() {
        carregarGrafico();
    }

    @FXML
    private void handleAtualizar() {
        carregarGrafico();
    }

    private void carregarGrafico() {
        barChartCadastros.getData().clear();
        String filtro = comboBoxFiltro.getValue();

        if (filtro == null) {
            return;
        }

        barChartCadastros.setTitle("Gráfico: " + filtro);

        int totalAlunos = 0;
        int alunosAtivos = 0;
        int alunosInativos = 0;

        int totalMotoristas = 0;
        int motoristasAtivos = 0;
        int motoristasInativos = 0;

        if (conectado) {
            try {
                String sqlAlunos = "SELECT situacao_acesso, COUNT(*) AS total FROM alunos GROUP BY situacao_acesso";
                PreparedStatement stmtAlunos = connection.prepareStatement(sqlAlunos);
                ResultSet rsAlunos = stmtAlunos.executeQuery();
                while (rsAlunos.next()) {
                    String situacao = rsAlunos.getString("situacao_acesso");
                    int total = rsAlunos.getInt("total");
                    totalAlunos += total;
                    if ("Ativo".equalsIgnoreCase(situacao)) {
                        alunosAtivos += total;
                    } else {
                        alunosInativos += total;
                    }
                }
            } catch (SQLException ex) {
                Logger.getLogger(FXMLGraficoCadastrosController.class.getName()).log(Level.SEVERE, null, ex);
            }

            // busca motoristas
            try {
                String sqlMotoristas = "SELECT situacao, COUNT(*) AS total FROM motoristas GROUP BY situacao";
                PreparedStatement stmtMotoristas = connection.prepareStatement(sqlMotoristas);
                ResultSet rsMotoristas = stmtMotoristas.executeQuery();
                while (rsMotoristas.next()) {
                    String situacao = rsMotoristas.getString("situacao");
                    int total = rsMotoristas.getInt("total");
                    totalMotoristas += total;
                    if ("Ativo".equalsIgnoreCase(situacao)) {
                        motoristasAtivos += total;
                    } else {
                        motoristasInativos += total;
                    }
                }
            } catch (SQLException ex) {
                Logger.getLogger(FXMLGraficoCadastrosController.class.getName()).log(Level.SEVERE, null, ex);
            }
        }

        // atualiza labels
        labelTotalAlunos.setText(String.valueOf(totalAlunos));
        labelTotalMotoristas.setText(String.valueOf(totalMotoristas));
        labelAlunosAtivos.setText(String.valueOf(alunosAtivos));
        labelMotoristasAtivos.setText(String.valueOf(motoristasAtivos));

        // constroi serie baseada no filtro
        if ("Visão Geral (Todos)".equals(filtro)) {
            XYChart.Series<String, Number> serieTotal = new XYChart.Series<>();
            serieTotal.setName("Total de Cadastros");
            serieTotal.getData().add(criarDadoComTooltip("Alunos", totalAlunos, "Total de Alunos: " + totalAlunos, "#1A4D8F"));
            serieTotal.getData().add(criarDadoComTooltip("Motoristas", totalMotoristas, "Total de Motoristas: " + totalMotoristas, "#1A4D8F"));
            barChartCadastros.getData().add(serieTotal);

            XYChart.Series<String, Number> serieAtivos = new XYChart.Series<>();
            serieAtivos.setName("Ativos");
            serieAtivos.getData().add(criarDadoComTooltip("Alunos", alunosAtivos, "Alunos Ativos: " + alunosAtivos, "#27AE60"));
            serieAtivos.getData().add(criarDadoComTooltip("Motoristas", motoristasAtivos, "Motoristas Ativos: " + motoristasAtivos, "#27AE60"));
            barChartCadastros.getData().add(serieAtivos);
            atualizarCoresLegenda(new String[]{"#1A4D8F", "#27AE60"});

        } else if ("Alunos por Situação".equals(filtro)) {
            XYChart.Series<String, Number> serieAtivos = new XYChart.Series<>();
            XYChart.Series<String, Number> serieInativos = new XYChart.Series<>();
            serieAtivos.setName("Ativos");
            serieInativos.setName("Inativos/Bloqueados");
            serieAtivos.getData().add(criarDadoComTooltip("Alunos", alunosAtivos, "Alunos Ativos: " + alunosAtivos, "#27AE60"));
            serieInativos.getData().add(criarDadoComTooltip("Alunos", alunosInativos, "Alunos Inativos: " + alunosInativos, "#E74C3C"));
            barChartCadastros.getData().addAll(serieAtivos, serieInativos);
            atualizarCoresLegenda(new String[]{"#27AE60", "#E74C3C"});

        } else if ("Motoristas por Situação".equals(filtro)) {
            XYChart.Series<String, Number> serieAtivos = new XYChart.Series<>();
            XYChart.Series<String, Number> serieInativos = new XYChart.Series<>();
            serieAtivos.setName("Ativos");
            serieInativos.setName("Inativos");
            serieAtivos.getData().add(criarDadoComTooltip("Motoristas", motoristasAtivos, "Motoristas Ativos: " + motoristasAtivos, "#27AE60"));
            serieInativos.getData().add(criarDadoComTooltip("Motoristas", motoristasInativos, "Motoristas Inativos: " + motoristasInativos, "#E74C3C"));
            barChartCadastros.getData().addAll(serieAtivos, serieInativos);
            atualizarCoresLegenda(new String[]{"#27AE60", "#E74C3C"});
        }
    }

    private XYChart.Data<String, Number> criarDadoComTooltip(String nomeX, Number valorY, String textoTooltip, String cor) {
        XYChart.Data<String, Number> data = new XYChart.Data<>(nomeX, valorY);
        data.nodeProperty().addListener((obs, oldNode, newNode) -> {
            if (newNode != null) {
                newNode.setStyle("-fx-bar-fill: " + cor + ";");
                Tooltip.install(newNode, new Tooltip(textoTooltip));
            }
        });
        return data;
    }

    private void atualizarCoresLegenda(String[] cores) {
        Platform.runLater(() -> Platform.runLater(() -> {
            Set<Node> legendItems = barChartCadastros.lookupAll(".chart-legend-item-symbol");
            int i = 0;
            for (Node item : legendItems) {
                if (i < cores.length) {
                    item.setStyle("-fx-background-color: " + cores[i] + ";");
                }
                i++;
            }
        }));
    }
}
