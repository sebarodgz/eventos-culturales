package com.municipio.eventos.controller;

import com.municipio.eventos.model.entity.Persona;
import com.municipio.eventos.service.PersonaService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.layout.FlowPane;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.control.cell.PropertyValueFactory;

import java.util.NoSuchElementException;
import java.util.Optional;

public class PersonaController {

    @FXML
    private TextField txtNombre;
    @FXML
    private TextField txtDni;
    @FXML
    private TextField txtTelefono;
    @FXML
    private TextField txtEmail;
    @FXML
    private TextField txtBuscar;

    @FXML
    private Button btnGuardar;
    @FXML
    private Label lblModoFormulario;
    @FXML
    private Label lblMensajeEstado;

    @FXML
    private FlowPane controlesPaginacion;
    @FXML
    private TableView<Persona> tablaPersonas;
    @FXML
    private TableColumn<Persona, Long> colId;
    @FXML
    private TableColumn<Persona, String> colNombre;
    @FXML
    private TableColumn<Persona, String> colDni;
    @FXML
    private TableColumn<Persona, String> colTelefono;
    @FXML
    private TableColumn<Persona, String> colEmail;

    private final PersonaService personaService = new PersonaService();
    private final ObservableList<Persona> listaPersonas = FXCollections.observableArrayList();
    private FilteredList<Persona> listaFiltrada;
    private TablaPaginada<Persona> paginacion;
    private Persona personaSeleccionada;

    @FXML
    public void initialize() {
        configurarTabla();
        configurarFiltroBusqueda();
        recargarTabla();
        limpiarFormulario();
        configurarFiltrosEntrada();
    }

    private void configurarTabla() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombreCompleto"));
        colDni.setCellValueFactory(new PropertyValueFactory<>("dni"));
        colTelefono.setCellValueFactory(new PropertyValueFactory<>("telefono"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));

        listaFiltrada = new FilteredList<>(listaPersonas, p -> true);
        paginacion = new TablaPaginada<>(tablaPersonas, listaFiltrada, controlesPaginacion);
        paginacion.agregarAcciones(this::editarFila, this::eliminarPersona, null);

        tablaPersonas.getSelectionModel().selectedItemProperty().addListener((obs, anterior, actual) -> {
            if (actual != null) {
                cargarPersonaEnFormulario(actual);
            }
        });
    }
        private void configurarFiltrosEntrada() {
        // Nombre: solo letras, espacios y caracteres propios del español (sin números)
        txtNombre.setTextFormatter(new TextFormatter<>(change -> {
            String nuevoTexto = change.getControlNewText();
            if (nuevoTexto.matches("[a-zA-ZáéíóúÁÉÍÓÚñÑüÜ\\s'-]*")) {
                return change;
            }
            return null;
        }));

        // DNI: solo dígitos, 8 caracteres
        txtDni.setTextFormatter(new TextFormatter<>(change -> {
            String nuevoTexto = change.getControlNewText();
            if (nuevoTexto.matches("\\d{0,8}")) {
                return change;
            }
            return null;
        }));

        // Teléfono: solo dígitos, máximo 12 caracteres
        txtTelefono.setTextFormatter(new TextFormatter<>(change -> {
            String nuevoTexto = change.getControlNewText();
            if (nuevoTexto.matches("\\d{0,12}")) {
                return change;
            }
            return null;
        }));
    }

    private void configurarFiltroBusqueda() {
        txtBuscar.textProperty().addListener((obs, viejo, nuevo) -> {
            String filtro = nuevo == null ? "" : nuevo.trim().toLowerCase();
            listaFiltrada.setPredicate(persona -> {
                if (filtro.isEmpty()) {
                    return true;
                }
                return persona.getNombreCompleto().toLowerCase().contains(filtro)
                        || persona.getDni().contains(filtro)
                        || persona.getEmail().toLowerCase().contains(filtro);
            });
            paginacion.primeraPagina();
        });
    }

    private void editarFila(Persona persona) {
        tablaPersonas.getSelectionModel().clearSelection();
        cargarPersonaEnFormulario(persona);
        TablaPaginada.enfocarFormulario(txtNombre);
    }

    private void cargarPersonaEnFormulario(Persona persona) {
        personaSeleccionada = persona;
        txtNombre.setText(persona.getNombreCompleto());
        txtDni.setText(persona.getDni());
        txtDni.setDisable(true);
        txtTelefono.setText(persona.getTelefono());
        txtEmail.setText(persona.getEmail());

        lblModoFormulario.setText("Editando persona n.º " + persona.getId());
        btnGuardar.setText("Actualizar");
        limpiarMensajeEstado();
    }

    @FXML
    public void guardarPersona() {
        limpiarMensajeEstado();
        String nombre = txtNombre.getText() == null ? "" : txtNombre.getText().trim();
        String dni = txtDni.getText() == null ? "" : txtDni.getText().trim();
        String telefono = txtTelefono.getText() == null ? "" : txtTelefono.getText().trim();
        String email = txtEmail.getText() == null ? "" : txtEmail.getText().trim();

        if (nombre.isEmpty() || nombre.matches(".*\\d.*")) {
            mostrarErrorFormulario("El nombre es obligatorio y no puede contener números.");
            return;
        }
        if (personaSeleccionada == null && dni.length() != 8) {
            mostrarErrorFormulario("El DNI debe tener exactamente 8 dígitos.");
            return;
        }
        if (telefono.length() < 8 || telefono.length() > 12) {
            mostrarErrorFormulario("El teléfono debe tener entre 8 y 12 dígitos.");
            return;
        }


        try {
            if (personaSeleccionada == null) {
                Persona creada = personaService.crearPersona(nombre, dni, telefono, email);
                recargarTabla();
                limpiarFormulario();
                mostrarExito("Persona registrada correctamente (n.º " + creada.getId() + ").");
            } else {
                Persona actualizada = personaService.actualizarPersona(
                        personaSeleccionada.getId(), nombre, telefono, email
                );
                recargarTabla();
                limpiarFormulario();
                mostrarExito("Datos actualizados para " + actualizada.getNombreCompleto() + ".");
            }
        } catch (IllegalArgumentException | NoSuchElementException ex) {
            mostrarErrorFormulario(ex.getMessage());
        } catch (RuntimeException ex) {
            mostrarErrorFormulario("Error de base de datos: " + ex.getMessage());
        }
    }

    private void eliminarPersona(Persona persona) {
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText("¿Eliminar a " + persona.getNombreCompleto() + "?");
        confirmacion.setContentText("DNI: " + persona.getDni() + ". Esta acción no se puede deshacer.");

        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        if (respuesta.isEmpty() || respuesta.get() != ButtonType.OK) {
            return;
        }

        try {
            personaService.eliminarPersona(persona.getId());
            recargarTabla();
            if (personaSeleccionada != null && persona.getId().equals(personaSeleccionada.getId())) {
                limpiarFormulario();
            }
            mostrarExito("Persona eliminada correctamente.");
        } catch (IllegalStateException | NoSuchElementException ex) {
            mostrarErrorFormulario(ex.getMessage());
        } catch (RuntimeException ex) {
            mostrarErrorFormulario("Error al eliminar: " + ex.getMessage());
        }
    }

    @FXML
    public void limpiarFormulario() {
        personaSeleccionada = null;
        txtNombre.clear();
        txtDni.clear();
        txtDni.setDisable(false);
        txtTelefono.clear();
        txtEmail.clear();

        lblModoFormulario.setText("Nueva persona");
        btnGuardar.setText("Registrar");
        tablaPersonas.getSelectionModel().clearSelection();
    }

    @FXML
    public void recargarTabla() {
        try {
            listaPersonas.setAll(personaService.listarTodas());
        } catch (RuntimeException ex) {
            mostrarErrorFormulario("No se pudo conectar con PostgreSQL: " + ex.getMessage());
        }
    }

    private void mostrarExito(String mensaje) {
        lblMensajeEstado.getStyleClass().removeAll("msg-error");
        if (!lblMensajeEstado.getStyleClass().contains("msg-ok")) {
            lblMensajeEstado.getStyleClass().add("msg-ok");
        }
        lblMensajeEstado.setText(mensaje);
    }

    private void mostrarErrorFormulario(String mensaje) {
        lblMensajeEstado.getStyleClass().removeAll("msg-ok");
        if (!lblMensajeEstado.getStyleClass().contains("msg-error")) {
            lblMensajeEstado.getStyleClass().add("msg-error");
        }
        lblMensajeEstado.setText(mensaje);
    }

    private void limpiarMensajeEstado() {
        lblMensajeEstado.setText("");
        lblMensajeEstado.getStyleClass().removeAll("msg-ok", "msg-error");
    }
}
