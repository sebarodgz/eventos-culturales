package com.municipio.eventos.controller;

import com.municipio.eventos.model.entity.Evento;
import com.municipio.eventos.model.entity.ParticipacionEvento;
import com.municipio.eventos.model.entity.Persona;
import com.municipio.eventos.model.enums.EstadoEvento;
import com.municipio.eventos.model.enums.RolPersona;
import com.municipio.eventos.service.EventoService;
import com.municipio.eventos.service.PersonaService;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.layout.FlowPane;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.SelectionMode;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.util.StringConverter;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

public class ParticipacionController {

    private static final DateTimeFormatter FORMATO_FECHA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    // Formulario de registro
    @FXML
    private ComboBox<Evento> cmbEvento;
    @FXML
    private Label lblInfoEvento;
    @FXML
    private ComboBox<Persona> cmbPersona;
    @FXML
    private ComboBox<RolPersona> cmbRol;
    @FXML
    private Label lblAyudaRol;
    @FXML
    private Label lblMensajeEstado;
    @FXML
    private Button btnRegistrar;

    // Filtros y tabla de participaciones
    @FXML
    private RadioButton rbFiltrarPorEvento;
    @FXML
    private RadioButton rbFiltrarPorPersona;
    @FXML
    private ComboBox<Evento> cmbFiltroEvento;
    @FXML
    private ComboBox<Persona> cmbFiltroPersona;
    @FXML
    private TextField txtBuscar;
    @FXML
    private FlowPane controlesPaginacion;
    @FXML
    private TableView<ParticipacionEvento> tablaParticipaciones;
    @FXML
    private TableColumn<ParticipacionEvento, String> colEvento;
    @FXML
    private TableColumn<ParticipacionEvento, String> colFechaEvento;
    @FXML
    private TableColumn<ParticipacionEvento, String> colEstadoEvento;
    @FXML
    private TableColumn<ParticipacionEvento, String> colPersona;
    @FXML
    private TableColumn<ParticipacionEvento, String> colDni;
    @FXML
    private TableColumn<ParticipacionEvento, String> colRol;
    @FXML
    private Button btnEliminarParticipacion;

    private final EventoService eventoService = new EventoService();
    private final PersonaService personaService = new PersonaService();

    private final ObservableList<ParticipacionEvento> listaParticipaciones = FXCollections.observableArrayList();
    private FilteredList<ParticipacionEvento> listaFiltrada;
    private TablaPaginada<ParticipacionEvento> paginacion;
    private List<Evento> cacheEventos = new ArrayList<>();

    @FXML
    public void initialize() {
        configurarConverters();
        configurarControlesFormulario();
        configurarFiltros();
        configurarTabla();

        cargarCombosMaestros();
    }

    private void configurarConverters() {
        StringConverter<Evento> eventoConverter = new StringConverter<>() {
            @Override
            public String toString(Evento evento) {
                if (evento == null) {
                    return "";
                }
                return "#" + evento.getId() + " · " + evento.getNombre() + " · "
                        + TextoVista.etiqueta(evento.getEstado());
            }

            @Override
            public Evento fromString(String string) {
                return null;
            }
        };

        StringConverter<Persona> personaConverter = new StringConverter<>() {
            @Override
            public String toString(Persona persona) {
                if (persona == null) {
                    return "";
                }
                return persona.getNombreCompleto() + " (DNI: " + persona.getDni() + ")";
            }

            @Override
            public Persona fromString(String string) {
                return null;
            }
        };

        cmbEvento.setConverter(eventoConverter);
        cmbFiltroEvento.setConverter(eventoConverter);
        cmbPersona.setConverter(personaConverter);
        cmbFiltroPersona.setConverter(personaConverter);
    }

    private void configurarControlesFormulario() {
        cmbRol.setItems(FXCollections.observableArrayList(RolPersona.values()));
        TextoVista.presentarOpciones(cmbRol);
        cmbRol.getSelectionModel().select(RolPersona.PARTICIPANTE);

        cmbEvento.valueProperty().addListener((obs, viejo, nuevo) -> actualizarInfoEvento(nuevo));
        cmbRol.valueProperty().addListener((obs, viejo, nuevo) -> actualizarAyudaRol(nuevo));
        actualizarAyudaRol(cmbRol.getValue());
    }

    private void configurarFiltros() {
        ToggleGroup grupoFiltro = new ToggleGroup();
        rbFiltrarPorEvento.setToggleGroup(grupoFiltro);
        rbFiltrarPorPersona.setToggleGroup(grupoFiltro);
        rbFiltrarPorEvento.setSelected(true);

        grupoFiltro.selectedToggleProperty().addListener((obs, viejo, nuevo) -> {
            boolean porEvento = rbFiltrarPorEvento.isSelected();
            cmbFiltroEvento.setVisible(porEvento);
            cmbFiltroEvento.setManaged(porEvento);
            cmbFiltroPersona.setVisible(!porEvento);
            cmbFiltroPersona.setManaged(!porEvento);
            recargarTabla();
        });

        cmbFiltroPersona.setVisible(false);
        cmbFiltroPersona.setManaged(false);

        cmbFiltroEvento.valueProperty().addListener((obs, viejo, nuevo) -> {
            if (rbFiltrarPorEvento.isSelected()) {
                recargarTabla();
            }
        });

        cmbFiltroPersona.valueProperty().addListener((obs, viejo, nuevo) -> {
            if (rbFiltrarPorPersona.isSelected()) {
                recargarTabla();
            }
        });

        txtBuscar.textProperty().addListener((obs, viejo, nuevo) -> {
            aplicarFiltroTexto();
            paginacion.primeraPagina();
        });
    }

    private void configurarTabla() {
        tablaParticipaciones.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);

        // Pinta en gris las participaciones cuyos eventos ya finalizaron
        tablaParticipaciones.setRowFactory(tv -> new TableRow<>() {
            @Override
            protected void updateItem(ParticipacionEvento item, boolean empty) {
                super.updateItem(item, empty);
                getStyleClass().remove("fila-terminada");
                if (!empty && item != null && item.getEvento() != null
                        && item.getEvento().getEstado() == EstadoEvento.FINALIZADO) {
                    getStyleClass().add("fila-terminada");
                }
            }
        });

        colEvento.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getEvento().getNombre()));
        colFechaEvento.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getEvento().getFechaInicio().format(FORMATO_FECHA_HORA)));
        colEstadoEvento.setCellValueFactory(cell ->
                new SimpleStringProperty(TextoVista.etiqueta(cell.getValue().getEvento().getEstado())));
        colPersona.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getPersona().getNombreCompleto()));
        colDni.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getPersona().getDni()));
        colRol.setCellValueFactory(cell -> new SimpleStringProperty(TextoVista.etiqueta(cell.getValue().getRol())));
        colFechaEvento.setComparator(java.util.Comparator.comparing(
                fecha -> java.time.LocalDateTime.parse(fecha, FORMATO_FECHA_HORA)));

        listaFiltrada = new FilteredList<>(listaParticipaciones, p -> true);
        paginacion = new TablaPaginada<>(tablaParticipaciones, listaFiltrada, controlesPaginacion);
        paginacion.agregarAcciones(null, p -> eliminarParticipaciones(List.of(p)), "El evento, la persona y el rol de un registro existente son fijos.");

        tablaParticipaciones.getSelectionModel().getSelectedItems().addListener(
                (ListChangeListener<ParticipacionEvento>) cambio -> {
                    int cantidad = tablaParticipaciones.getSelectionModel().getSelectedItems().size();
                    btnEliminarParticipacion.setVisible(cantidad > 1);
                    btnEliminarParticipacion.setManaged(cantidad > 1);
                    btnEliminarParticipacion.setText("Eliminar seleccionadas (" + cantidad + ")");
                });
    }

    @FXML
    public void cargarCombosMaestros() {
        limpiarMensajeEstado();
        try {
            Evento eventoPrevioForm = cmbEvento.getValue();
            Evento eventoPrevioFiltro = cmbFiltroEvento.getValue();
            Persona personaPreviaForm = cmbPersona.getValue();
            Persona personaPreviaFiltro = cmbFiltroPersona.getValue();

            cacheEventos = eventoService.listarTodos();
            List<Persona> personas = personaService.listarTodas();

            cmbEvento.setItems(FXCollections.observableArrayList(cacheEventos));
            cmbFiltroEvento.setItems(FXCollections.observableArrayList(cacheEventos));
            cmbPersona.setItems(FXCollections.observableArrayList(personas));
            cmbFiltroPersona.setItems(FXCollections.observableArrayList(personas));

            restaurarSeleccionEvento(cmbEvento, eventoPrevioForm);
            restaurarSeleccionEvento(cmbFiltroEvento, eventoPrevioFiltro);
            restaurarSeleccionPersona(cmbPersona, personaPreviaForm);
            restaurarSeleccionPersona(cmbFiltroPersona, personaPreviaFiltro);

            if (cmbFiltroEvento.getValue() == null && !cacheEventos.isEmpty()) {
                cmbFiltroEvento.getSelectionModel().selectFirst();
            }
            if (cmbFiltroPersona.getValue() == null && !personas.isEmpty()) {
                cmbFiltroPersona.getSelectionModel().selectFirst();
            }

            actualizarInfoEvento(cmbEvento.getValue());
            recargarTabla();
        } catch (RuntimeException ex) {
            mostrarError("Error al cargar eventos y personas: " + ex.getMessage());
        }
    }

    private void restaurarSeleccionEvento(ComboBox<Evento> combo, Evento previo) {
        if (previo == null) {
            return;
        }
        for (Evento e : combo.getItems()) {
            if (e.getId().equals(previo.getId())) {
                combo.setValue(e);
                return;
            }
        }
    }

    private void restaurarSeleccionPersona(ComboBox<Persona> combo, Persona previo) {
        if (previo == null) {
            return;
        }
        for (Persona p : combo.getItems()) {
            if (p.getId().equals(previo.getId())) {
                combo.setValue(p);
                return;
            }
        }
    }

    private void actualizarInfoEvento(Evento evento) {
        if (evento == null) {
            lblInfoEvento.setText("Seleccione un evento para ver su estado y disponibilidad.");
            return;
        }

        String estado = TextoVista.etiqueta(evento.getEstado());
        String inscripcion = Boolean.TRUE.equals(evento.getRequiereInscripcion())
                ? "Requiere inscripción" : "Evento abierto (sin inscripción)";
        int inscritos = evento.obtenerParticipantes().size();
        String cupo = evento.getCupoMaximo() == null
                ? inscritos + " inscritos / Sin límite"
                : inscritos + " / " + evento.getCupoMaximo() + " lugares";

        String aviso = (evento.getEstado() != EstadoEvento.CONFIRMADO)
                ? " · El evento debe estar confirmado para inscribir participantes."
                : "";

        lblInfoEvento.setText("Estado: " + estado + " · " + inscripcion + " · Cupo: " + cupo + aviso);
    }

    private void actualizarAyudaRol(RolPersona rol) {
        if (rol == null) {
            lblAyudaRol.setText("");
            return;
        }
        if (rol == RolPersona.PARTICIPANTE) {
            lblAyudaRol.setText("La inscripción requiere un evento confirmado, con inscripción habilitada y cupo disponible.");
        } else {
            lblAyudaRol.setText("La persona queda vinculada al evento con el rol elegido.");
        }
    }

    @FXML
    public void registrarParticipacion() {
        limpiarMensajeEstado();
        Evento evento = cmbEvento.getValue();
        Persona persona = cmbPersona.getValue();
        RolPersona rol = cmbRol.getValue();

        if (evento == null) {
            mostrarError("Debe seleccionar un evento.");
            return;
        }
        if (persona == null) {
            mostrarError("Debe seleccionar una persona.");
            return;
        }
        if (rol == null) {
            mostrarError("Debe seleccionar un rol.");
            return;
        }

        try {
            boolean registrado;
            if (rol == RolPersona.PARTICIPANTE) {
                registrado = eventoService.inscribirParticipante(evento.getId(), persona.getId());
            } else {
                registrado = eventoService.asociarPersona(evento.getId(), persona.getId(), rol);
            }

            rbFiltrarPorEvento.setSelected(true);
            cargarCombosMaestros();
            restaurarSeleccionEvento(cmbFiltroEvento, evento);
            recargarTabla();
            if (!registrado) {
                mostrarError("La persona ya estaba registrada con ese rol en el evento.");
            } else if (lblMensajeEstado.getText().isEmpty()) {
                mostrarExito("Registro guardado para " + persona.getNombreCompleto() + " con el rol «"
                        + TextoVista.etiqueta(rol) + "».");
            }
        } catch (IllegalArgumentException | IllegalStateException | NoSuchElementException ex) {
            mostrarError(ex.getMessage());
        } catch (RuntimeException ex) {
            mostrarError("No se pudo registrar la participación: " + ex.getMessage());
        }
    }

    @FXML
    public void eliminarSeleccionadas() {
        eliminarParticipaciones(List.copyOf(tablaParticipaciones.getSelectionModel().getSelectedItems()));
    }

    private void eliminarParticipaciones(List<ParticipacionEvento> seleccionadas) {
        if (seleccionadas.isEmpty()) {
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación");
        if (seleccionadas.size() == 1) {
            ParticipacionEvento p = seleccionadas.get(0);
            confirmacion.setHeaderText("¿Eliminar la participación de "
                    + p.getPersona().getNombreCompleto() + " (" + TextoVista.etiqueta(p.getRol()) + ") en «"
                    + p.getEvento().getNombre() + "»?");
        } else {
            confirmacion.setHeaderText("¿Eliminar las " + seleccionadas.size() + " participaciones seleccionadas?");
        }
        confirmacion.setContentText("Si se trata de una inscripción, se liberará un lugar en el evento.");

        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        if (respuesta.isEmpty() || respuesta.get() != ButtonType.OK) {
            return;
        }

        try {
            int eliminadas = 0;
            for (ParticipacionEvento p : seleccionadas) {
                if (eventoService.eliminarParticipacion(
                        p.getEvento().getId(),
                        p.getPersona().getId(),
                        p.getRol())) {
                    eliminadas++;
                }
            }
            cargarCombosMaestros();
            recargarTabla();
            mostrarExito(eliminadas == 1
                    ? "Participación eliminada correctamente."
                    : eliminadas + " participaciones eliminadas correctamente.");
        } catch (RuntimeException ex) {
            mostrarError("Error al eliminar participación: " + ex.getMessage());
        }
    }

    @FXML
    public void recargarTabla() {
        try {
            if (rbFiltrarPorEvento.isSelected()) {
                Evento ev = cmbFiltroEvento.getValue();
                if (ev == null) {
                    listaParticipaciones.clear();
                } else {
                    Evento actualizado = eventoService.buscarPorId(ev.getId()).orElse(ev);
                    listaParticipaciones.setAll(actualizado.getParticipaciones());
                }
            } else {
                Persona per = cmbFiltroPersona.getValue();
                if (per == null) {
                    listaParticipaciones.clear();
                } else {
                    cacheEventos = eventoService.listarTodos();
                    List<ParticipacionEvento> delUsuario = new ArrayList<>();
                    for (Evento ev : cacheEventos) {
                        for (ParticipacionEvento part : ev.getParticipaciones()) {
                            if (part.getPersona().getId().equals(per.getId())) {
                                delUsuario.add(part);
                            }
                        }
                    }
                    listaParticipaciones.setAll(delUsuario);
                }
            }
            aplicarFiltroTexto();
        } catch (RuntimeException ex) {
            mostrarError("Error al consultar participaciones: " + ex.getMessage());
        }
    }

    private void aplicarFiltroTexto() {
        String texto = txtBuscar.getText() == null ? "" : txtBuscar.getText().trim().toLowerCase();
        listaFiltrada.setPredicate(p -> {
            if (texto.isEmpty()) {
                return true;
            }
            String nombrePersona = p.getPersona().getNombreCompleto().toLowerCase();
            String dni = p.getPersona().getDni().toLowerCase();
            String evento = p.getEvento().getNombre().toLowerCase();
            String rol = p.getRol().name().toLowerCase();
            String estado = p.getEvento().getEstado().name().toLowerCase();
            return nombrePersona.contains(texto)
                    || dni.contains(texto)
                    || evento.contains(texto)
                    || rol.contains(texto)
                    || estado.contains(texto)
                    || TextoVista.etiqueta(p.getEvento().getEstado()).toLowerCase().contains(texto);
        });
    }

    private void mostrarExito(String mensaje) {
        lblMensajeEstado.getStyleClass().removeAll("msg-error");
        if (!lblMensajeEstado.getStyleClass().contains("msg-ok")) {
            lblMensajeEstado.getStyleClass().add("msg-ok");
        }
        lblMensajeEstado.setText(mensaje);
    }

    private void mostrarError(String mensaje) {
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
