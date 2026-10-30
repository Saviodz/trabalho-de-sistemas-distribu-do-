package javafx;

import java.net.URL;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage stage) throws Exception {

        URL fxml = getClass().getResource("/javafx/view/FXMLLogin.fxml");
        

        if (fxml == null) {
            throw new RuntimeException("FXMLLogin.fxml não encontrado em /javafx/view/FXMLLogin.fxml");
        }

        Parent root = FXMLLoader.load(fxml);

        Scene scene = new Scene(root, 1000, 600);

       URL css = getClass().getResource("/javafx/view/fxmlogin.css");

        if (css != null) {
            scene.getStylesheets().add(css.toExternalForm());
        }

        stage.setScene(scene);
        stage.setTitle("Login - Sistema de Transporte Escolar");
        stage.setResizable(false);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}