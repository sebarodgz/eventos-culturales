package com.municipio.eventos.controller;

import com.municipio.eventos.model.entity.Evento;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.StackPane;

import java.io.IOException;
import java.net.URL;
import java.util.List;

public class MainController {

    @FXML
    private StackPane contenedorCentral;
    @FXML
    private ScrollPane scrollContenido;
    @FXML
    private Label lblTituloSeccion;
    @FXML
    private Label lblSubtituloSeccion;

    @FXML
    private Button btnNavEventos;
    @FXML
    private Button btnNavPersonas;
    @FXML
    private Button btnNavParticipaciones;
    @FXML
    private Button btnNavCalendario;

    private List<Button> botonesNavegacion;

    @FXML
    public void initialize() {
        botonesNavegacion = List.of(btnNavEventos, btnNavPersonas, btnNavParticipaciones, btnNavCalendario);
        irAPersonas();
    }

    @FXML
    public void irAEventos() {
        abrirEventos(null);
    }

    private void abrirEventos(Evento evento) {
        Object controlador = cargarVista(
                "/fxml/eventos.fxml",
                "Gestión de Eventos Culturales",
                "Alta, edición, cambio de estado y cartelera por tipo de evento",
                btnNavEventos
        );
        if (evento != null && controlador instanceof EventoController eventos) {
            eventos.editarFila(evento);
        }
    }

    @FXML
    public void irAPersonas() {
        cargarVista(
                "/fxml/personas.fxml",
                "Registro de Personas",
                "Administración de organizadores, artistas, curadores, instructores y participantes",
                btnNavPersonas
        );
    }

    @FXML
    public void irAParticipaciones() {
        cargarVista(
                "/fxml/participaciones.fxml",
                "Roles e Inscripciones",
                "Asignación de responsables por rol e inscripción de asistentes con control de cupo",
                btnNavParticipaciones
        );
    }

    @FXML
    public void irACalendario() {
        Object controlador = cargarVista(
                "/fxml/calendario.fxml",
                "Calendario Cultural",
                "Visualización mensual de eventos programados",
                btnNavCalendario
        );
        if (controlador instanceof CalendarioController calendario) {
            calendario.configurarEdicion(this::abrirEventos);
        }
    }

    private Object cargarVista(String rutaFxml, String titulo, String subtitulo, Button botonActivo) {
        URL recurso = getClass().getResource(rutaFxml);
        if (recurso == null) {
            mostrarAviso("Módulo en construcción",
                    "La vista " + rutaFxml + " todavía no fue creada. La implementaremos en la siguiente etapa.");
            return null;
        }

        try {
            FXMLLoader loader = new FXMLLoader(recurso);
            Parent vista = loader.load();
            contenedorCentral.getChildren().setAll(vista);
            scrollContenido.setVvalue(scrollContenido.getVmin());
            scrollContenido.setHvalue(scrollContenido.getHmin());

            lblTituloSeccion.setText(titulo);
            lblSubtituloSeccion.setText(subtitulo);
            marcarBotonActivo(botonActivo);
            return loader.getController();
        } catch (IOException ex) {
            mostrarError("Error de carga", "No se pudo abrir la vista " + rutaFxml + ": " + ex.getMessage());
            return null;
        }
    }

    private void marcarBotonActivo(Button activo) {
        for (Button btn : botonesNavegacion) {
            btn.getStyleClass().remove("nav-button-active");
        }
        if (activo != null && !activo.getStyleClass().contains("nav-button-active")) {
            activo.getStyleClass().add("nav-button-active");
        }
    }

    private void mostrarAviso(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }

    private void mostrarError(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}
