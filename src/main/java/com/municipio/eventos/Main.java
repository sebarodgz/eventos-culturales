package com.municipio.eventos;

import com.municipio.eventos.util.JPAUtil;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Objects;

public class Main extends Application {

    @Override
    public void init() {
        JPAUtil.getEntityManager().close();
    }

    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader loader = new FXMLLoader(
                Objects.requireNonNull(getClass().getResource("/fxml/Main.fxml"), "No se encontró /fxml/Main.fxml")
        );
        Parent root = loader.load();

        Scene scene = new Scene(root, 1180, 720);
        scene.getStylesheets().add(
                Objects.requireNonNull(getClass().getResource("/css/estilos.css"), "No se encontró /css/estilos.css")
                        .toExternalForm()
        );

        stage.setTitle("Municipio - Gestión de Eventos Culturales");
        stage.setMinWidth(980);
        stage.setMinHeight(640);
        stage.setScene(scene);
        stage.show();
    }

    @Override
    public void stop() {
        JPAUtil.cerrar();
    }

    public static void main(String[] args) {
        launch();
    }
}
