package com.municipio.eventos;

import com.municipio.eventos.util.JPAUtil;
import javafx.application.Application;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void init() {
        JPAUtil.getEntityManager().close();
    }

    @Override
    public void start(Stage stage) {
        stage.setTitle("Eventos Culturales");
        stage.setWidth(800);
        stage.setHeight(600);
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