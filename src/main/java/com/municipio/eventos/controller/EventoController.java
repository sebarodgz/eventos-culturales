package com.municipio.eventos.controller;
import javafx.scene.control.DateCell;
import javafx.scene.control.TextFormatter;
import com.municipio.eventos.model.entity.CicloCine;
import com.municipio.eventos.model.entity.Concierto;
import com.municipio.eventos.model.entity.Evento;
import com.municipio.eventos.model.entity.Exposicion;
import com.municipio.eventos.model.entity.Feria;
import com.municipio.eventos.model.entity.Pelicula;
import com.municipio.eventos.model.entity.ProyeccionCine;
import com.municipio.eventos.model.entity.Taller;
import com.municipio.eventos.model.enums.EstadoEvento;
import com.municipio.eventos.model.enums.Modalidad;
import com.municipio.eventos.model.enums.TipoArte;
import com.municipio.eventos.model.enums.TipoEntrada;
import com.municipio.eventos.model.enums.TipoEspacio;
import com.municipio.eventos.service.EventoService;
import javafx.beans.property.SimpleIntegerProperty;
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
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.SelectionMode;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

public class EventoController {

    private static final String TIPO_FERIA = "Feria";
    private static final String TIPO_CONCIERTO = "Concierto";
    private static final String TIPO_EXPOSICION = "Exposición";
    private static final String TIPO_TALLER = "Taller";
    private static final String TIPO_CICLO_CINE = "Ciclo de Cine";

    private static final DateTimeFormatter FORMATO_FECHA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final DateTimeFormatter FORMATO_HORA = DateTimeFormatter.ofPattern("HH:mm");

    // Formulario común
    @FXML
    private Label lblModoFormulario;
    @FXML
    private ComboBox<String> cmbTipoEvento;
    @FXML
    private TextField txtNombre;
    @FXML
    private DatePicker dpFechaInicio;
    @FXML
    private TextField txtHoraInicio;
    @FXML
    private TextField txtDuracionMinutos;
    @FXML
    private CheckBox chkRequiereInscripcion;
    @FXML
    private TextField txtCupoMaximo;
    @FXML
    private Label lblCupoMaximo;
    @FXML
    private Label lblAyudaCupo;

    // Paneles específicos por subclase
    @FXML
    private VBox panelFeria;
    @FXML
    private TextField txtCantidadStands;
    @FXML
    private ComboBox<TipoEspacio> cmbTipoEspacio;

    @FXML
    private VBox panelConcierto;
    @FXML
    private ComboBox<TipoEntrada> cmbTipoEntrada;

    @FXML
    private VBox panelExposicion;
    @FXML
    private ComboBox<TipoArte> cmbTipoArte;

    @FXML
    private VBox panelTaller;
    @FXML
    private ComboBox<Modalidad> cmbModalidad;

    @FXML
    private VBox panelCicloCine;
    @FXML
    private CheckBox chkCharlaPosterior;

    @FXML
    private Label lblMensajeEstado;
    @FXML
    private Button btnGuardar;
    @FXML
    private Button btnEliminarSeleccionados;

    // Filtros y tabla principal de eventos
    @FXML
    private TextField txtBuscar;
    @FXML
    private ComboBox<String> cmbFiltroEstado;
    @FXML
    private FlowPane controlesPaginacion;
    @FXML
    private TableView<Evento> tablaEventos;
    @FXML
    private TableColumn<Evento, Number> colId;
    @FXML
    private TableColumn<Evento, String> colNombre;
    @FXML
    private TableColumn<Evento, String> colTipo;
    @FXML
    private TableColumn<Evento, String> colFecha;
    @FXML
    private TableColumn<Evento, Number> colDuracion;
    @FXML
    private TableColumn<Evento, String> colCupo;
    @FXML
    private TableColumn<Evento, String> colEstado;
    @FXML
    private TableColumn<Evento, String> colDetalle;

    // Barra de cambio de estado
    @FXML
    private ComboBox<EstadoEvento> cmbNuevoEstado;
    @FXML
    private Button btnCambiarEstado;

    // Panel de cartelera (solo visible al seleccionar un CicloCine)
    @FXML
    private VBox cardCartelera;
    @FXML
    private Label lblTituloCartelera;
    @FXML
    private TextField txtPeliculaTitulo;
    @FXML
    private TextField txtPeliculaDirector;
    @FXML
    private TextField txtPeliculaDuracion;
    @FXML
    private TextField txtPeliculaOrden;
    @FXML
    private TableView<ProyeccionCine> tablaCartelera;
    @FXML
    private TableColumn<ProyeccionCine, Number> colOrdenPelicula;
    @FXML
    private TableColumn<ProyeccionCine, String> colTituloPelicula;
    @FXML
    private TableColumn<ProyeccionCine, String> colDirectorPelicula;
    @FXML
    private TableColumn<ProyeccionCine, Number> colDuracionPelicula;

    private final EventoService eventoService = new EventoService();
    private final ObservableList<Evento> listaEventos = FXCollections.observableArrayList();
    private FilteredList<Evento> listaFiltrada;
    private TablaPaginada<Evento> paginacion;
    private Evento eventoSeleccionado;

    @FXML
    public void initialize() {
        TextoVista.presentarFecha(dpFechaInicio);
        configurarCombos();
        configurarTablaEventos();
        configurarTablaCartelera();
        configurarFiltros();
        configurarFiltrosEntrada();
        actualizarPanelEspecifico();
        ocultarCartelera();
        recargarTabla();
        limpiarFormulario();
    }

    private void configurarCombos() {
        cmbTipoEvento.setItems(FXCollections.observableArrayList(
                TIPO_FERIA, TIPO_CONCIERTO, TIPO_EXPOSICION, TIPO_TALLER, TIPO_CICLO_CINE
        ));
        cmbTipoEvento.getSelectionModel().selectFirst();
        cmbTipoEvento.valueProperty().addListener((obs, viejo, nuevo) -> actualizarPanelEspecifico());
        chkRequiereInscripcion.selectedProperty().addListener((obs, viejo, nuevo) -> actualizarAyudaCupo());

        cmbTipoEspacio.setItems(FXCollections.observableArrayList(TipoEspacio.values()));
        cmbTipoEntrada.setItems(FXCollections.observableArrayList(TipoEntrada.values()));
        cmbTipoArte.setItems(FXCollections.observableArrayList(TipoArte.values()));
        cmbModalidad.setItems(FXCollections.observableArrayList(Modalidad.values()));

        cmbNuevoEstado.setItems(FXCollections.observableArrayList(EstadoEvento.values()));

        ObservableList<String> opcionesFiltroEstado = FXCollections.observableArrayList("TODOS");
        for (EstadoEvento est : EstadoEvento.values()) {
            opcionesFiltroEstado.add(est.name());
        }
        cmbFiltroEstado.setItems(opcionesFiltroEstado);
        cmbFiltroEstado.getSelectionModel().selectFirst();
        TextoVista.presentarOpciones(cmbTipoEspacio);
        TextoVista.presentarOpciones(cmbTipoEntrada);
        TextoVista.presentarOpciones(cmbTipoArte);
        TextoVista.presentarOpciones(cmbModalidad);
        TextoVista.presentarOpciones(cmbNuevoEstado);
        TextoVista.presentarOpciones(cmbFiltroEstado);
    }

    private void configurarTablaEventos() {
        tablaEventos.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);

        colId.setCellValueFactory(cell -> new SimpleIntegerProperty(cell.getValue().getId().intValue()));
        colNombre.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getNombre()));
        colTipo.setCellValueFactory(cell -> new SimpleStringProperty(obtenerNombreTipo(cell.getValue())));
        colFecha.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getFechaInicio().format(FORMATO_FECHA_HORA)));
        colDuracion.setCellValueFactory(cell ->
                new SimpleIntegerProperty(cell.getValue().getDuracionEstimadaMinutos()));
        colCupo.setCellValueFactory(cell -> new SimpleStringProperty(formatearCupo(cell.getValue())));
        colEstado.setCellValueFactory(cell -> new SimpleStringProperty(TextoVista.etiqueta(cell.getValue().getEstado())));
        colFecha.setComparator(java.util.Comparator.comparing(fecha -> LocalDateTime.parse(fecha, FORMATO_FECHA_HORA)));
        colDetalle.setCellValueFactory(cell -> new SimpleStringProperty(obtenerResumenEspecifico(cell.getValue())));

        listaFiltrada = new FilteredList<>(listaEventos, e -> true);
        paginacion = new TablaPaginada<>(tablaEventos, listaFiltrada, controlesPaginacion);
        paginacion.agregarAcciones(this::editarFila, e -> eliminarEventos(List.of(e)), null);

        tablaEventos.getSelectionModel().getSelectedItems().addListener((ListChangeListener<Evento>) cambio -> {
            List<Evento> seleccionados = new ArrayList<>(tablaEventos.getSelectionModel().getSelectedItems());
            boolean seleccionMultiple = seleccionados.size() > 1;
            btnEliminarSeleccionados.setVisible(seleccionMultiple);
            btnEliminarSeleccionados.setManaged(seleccionMultiple);
            if (seleccionados.isEmpty()) {
                btnCambiarEstado.setDisable(eventoSeleccionado == null);
                if (eventoSeleccionado == null) {
                    lblModoFormulario.setText("Nuevo evento");
                } else {
                    lblModoFormulario.setText("Editando evento n.º " + eventoSeleccionado.getId());
                    if (eventoSeleccionado instanceof CicloCine ciclo && !cardCartelera.isVisible()) {
                        mostrarCartelera(ciclo);
                    }
                }
                btnGuardar.setDisable(false);
                return;
            }
            if (seleccionados.size() == 1) {
                btnGuardar.setDisable(false);
                cargarEventoEnFormulario(seleccionados.get(0));
            } else {
                ocultarCartelera();
                lblModoFormulario.setText(seleccionados.size() + " eventos seleccionados");
                btnGuardar.setDisable(true);
                btnEliminarSeleccionados.setText("Eliminar seleccionados (" + seleccionados.size() + ")");
                btnCambiarEstado.setDisable(false);
            }
        });
    }

    private void configurarTablaCartelera() {
        tablaCartelera.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);

        colOrdenPelicula.setCellValueFactory(cell -> new SimpleIntegerProperty(cell.getValue().getOrden()));
        colTituloPelicula.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getPelicula().getTitulo()));
        colDirectorPelicula.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getPelicula().getDirector()));
        colDuracionPelicula.setCellValueFactory(cell ->
                new SimpleIntegerProperty(cell.getValue().getPelicula().getDuracionMinutos()));
    }

    private void configurarFiltros() {
        txtBuscar.textProperty().addListener((obs, viejo, nuevo) -> aplicarFiltros());
        cmbFiltroEstado.valueProperty().addListener((obs, viejo, nuevo) -> aplicarFiltros());
    }

    private void aplicarFiltros() {
        String texto = txtBuscar.getText() == null ? "" : txtBuscar.getText().trim().toLowerCase();
        String estadoFiltro = cmbFiltroEstado.getValue();

        listaFiltrada.setPredicate(evento -> {
            boolean coincideTexto = texto.isEmpty()
                    || evento.getNombre().toLowerCase().contains(texto)
                    || obtenerNombreTipo(evento).toLowerCase().contains(texto);

            boolean coincideEstado = estadoFiltro == null
                    || "TODOS".equals(estadoFiltro)
                    || evento.getEstado().name().equals(estadoFiltro);

            return coincideTexto && coincideEstado;
        });
        paginacion.primeraPagina();
    }

    private void actualizarPanelEspecifico() {
        String tipo = cmbTipoEvento.getValue();
        mostrarBloque(panelFeria, TIPO_FERIA.equals(tipo));
        mostrarBloque(panelConcierto, TIPO_CONCIERTO.equals(tipo));
        mostrarBloque(panelExposicion, TIPO_EXPOSICION.equals(tipo));
        mostrarBloque(panelTaller, TIPO_TALLER.equals(tipo));
        mostrarBloque(panelCicloCine, TIPO_CICLO_CINE.equals(tipo));

        boolean taller = TIPO_TALLER.equals(tipo);
        chkRequiereInscripcion.setDisable(taller);
        if (taller) {
            chkRequiereInscripcion.setSelected(true);
        }
        actualizarAyudaCupo();
    }

    private void actualizarAyudaCupo() {
        boolean taller = TIPO_TALLER.equals(cmbTipoEvento.getValue());
        lblCupoMaximo.setText(taller ? "Cupo máximo *" : "Cupo máximo");
        lblAyudaCupo.setText(taller
                ? "Los talleres requieren inscripción previa y un cupo máximo mayor que cero."
                : chkRequiereInscripcion.isSelected()
                        ? "Opcional. Dejalo vacío para admitir inscripciones sin límite de cupo."
                        : "Opcional. El cupo se aplica si activás la inscripción previa.");
    }

    void editarFila(Evento evento) {
        tablaEventos.getSelectionModel().clearSelection();
        cargarEventoEnFormulario(evento);
        TablaPaginada.enfocarFormulario(txtNombre);
    }

    private void mostrarBloque(VBox panel, boolean visible) {
        panel.setVisible(visible);
        panel.setManaged(visible);
    }

    private void cargarEventoEnFormulario(Evento evento) {
        eventoSeleccionado = evento;
        cmbTipoEvento.setValue(obtenerNombreTipo(evento));
        cmbTipoEvento.setDisable(true);

        txtNombre.setText(evento.getNombre());
        dpFechaInicio.setValue(evento.getFechaInicio().toLocalDate());
        txtHoraInicio.setText(evento.getFechaInicio().toLocalTime().format(FORMATO_HORA));
        txtDuracionMinutos.setText(String.valueOf(evento.getDuracionEstimadaMinutos()));
        chkRequiereInscripcion.setSelected(evento instanceof Taller
                || Boolean.TRUE.equals(evento.getRequiereInscripcion()));
        txtCupoMaximo.setText(evento.getCupoMaximo() == null ? "" : String.valueOf(evento.getCupoMaximo()));

        switch (evento) {
            case Feria feria -> {
                txtCantidadStands.setText(String.valueOf(feria.getCantidadStands()));
                cmbTipoEspacio.setValue(feria.getTipoEspacio());
            }
            case Concierto concierto -> cmbTipoEntrada.setValue(concierto.getTipoEntrada());
            case Exposicion exposicion -> cmbTipoArte.setValue(exposicion.getTipoArte());
            case Taller taller -> cmbModalidad.setValue(taller.getModalidad());
            case CicloCine ciclo -> chkCharlaPosterior.setSelected(Boolean.TRUE.equals(ciclo.getTieneCharlaPosterior()));
            default -> {
            }
        }

        cmbNuevoEstado.setValue(evento.getEstado());
        btnCambiarEstado.setDisable(false);

        if (evento instanceof CicloCine ciclo) {
            mostrarCartelera(ciclo);
        } else {
            ocultarCartelera();
        }

        lblModoFormulario.setText("Editando evento n.º " + evento.getId());
        btnGuardar.setText("Actualizar");
        btnGuardar.setDisable(false);
        limpiarMensajeEstado();
    }

    @FXML
    public void guardarEvento() {
        limpiarMensajeEstado();
        try {
            Long idActual = eventoSeleccionado == null ? null : eventoSeleccionado.getId();
            Evento entidad = construirEventoDesdeFormulario(idActual);

            if (eventoSeleccionado == null) {
                Evento creado = eventoService.crearEvento(entidad);
                recargarTabla();
                limpiarFormulario();
                mostrarExito("Evento creado correctamente (n.º " + creado.getId() + ").");
            } else {
                Evento actualizado = eventoService.actualizarEvento(eventoSeleccionado.getId(), entidad);
                recargarTabla();
                limpiarFormulario();
                mostrarExito("Evento actualizado: " + actualizado.getNombre() + ".");
            }
        } catch (IllegalArgumentException | NoSuchElementException ex) {
            mostrarErrorFormulario(ex.getMessage());
        } catch (RuntimeException ex) {
            mostrarErrorFormulario("Error al guardar el evento: " + ex.getMessage());
        }
    }

    private Evento construirEventoDesdeFormulario(Long id) {
        String tipo = cmbTipoEvento.getValue();
        if (tipo == null) {
            throw new IllegalArgumentException("Debe seleccionar un tipo de evento");
        }

        String nombre = txtNombre.getText() == null ? "" : txtNombre.getText().trim();
        LocalDate fecha = dpFechaInicio.getValue();

        if (fecha == null) {
            throw new IllegalArgumentException("Debe seleccionar una fecha de inicio");
        }

        if (fecha.isBefore(LocalDate.now())
                && (eventoSeleccionado == null
                    || !fecha.equals(eventoSeleccionado.getFechaInicio().toLocalDate()))) {
            throw new IllegalArgumentException("La fecha de inicio no puede ser anterior a hoy.");
        }


        LocalTime hora = parsearHora(txtHoraInicio.getText());
        LocalDateTime fechaInicio = LocalDateTime.of(fecha, hora);

        Integer duracion = parsearEnteroPositivo(txtDuracionMinutos.getText(), "La duración estimada (minutos)");
        boolean requiereInscripcion = chkRequiereInscripcion.isSelected();
        Integer cupoMaximo = TIPO_TALLER.equals(tipo)
                ? parsearEnteroPositivo(txtCupoMaximo.getText(), "El cupo máximo del taller")
                : parsearEnteroOpcional(txtCupoMaximo.getText(), "El cupo máximo");

        return switch (tipo) {
            case TIPO_FERIA -> {
                Integer stands = parsearEnteroPositivo(txtCantidadStands.getText(), "La cantidad de stands");
                TipoEspacio espacio = cmbTipoEspacio.getValue();
                yield new Feria(id, nombre, fechaInicio, duracion, requiereInscripcion, cupoMaximo, stands, espacio);
            }
            case TIPO_CONCIERTO -> {
                TipoEntrada entrada = cmbTipoEntrada.getValue();
                yield new Concierto(id, nombre, fechaInicio, duracion, requiereInscripcion, cupoMaximo, entrada);
            }
            case TIPO_EXPOSICION -> {
                TipoArte arte = cmbTipoArte.getValue();
                yield new Exposicion(id, nombre, fechaInicio, duracion, requiereInscripcion, cupoMaximo, arte);
            }
            case TIPO_TALLER -> {
                Modalidad modalidad = cmbModalidad.getValue();
                yield new Taller(id, nombre, fechaInicio, duracion, requiereInscripcion, cupoMaximo, modalidad);
            }
            case TIPO_CICLO_CINE -> {
                boolean charla = chkCharlaPosterior.isSelected();
                yield new CicloCine(id, nombre, fechaInicio, duracion, requiereInscripcion, cupoMaximo, charla);
            }
            default -> throw new IllegalArgumentException("Tipo de evento no soportado");
        };
    }

    @FXML
    public void cambiarEstadoEvento() {
        List<Evento> seleccionados = new ArrayList<>(tablaEventos.getSelectionModel().getSelectedItems());
        if (seleccionados.isEmpty() && eventoSeleccionado != null) {
            seleccionados.add(eventoSeleccionado);
        }
        if (seleccionados.isEmpty()) {
            return;
        }
        EstadoEvento nuevoEstado = cmbNuevoEstado.getValue();
        if (nuevoEstado == null) {
            mostrarErrorFormulario("Seleccione un estado válido.");
            return;
        }

        try {
            List<Long> ids = seleccionados.stream().map(Evento::getId).toList();
            for (Long id : ids) {
                eventoService.cambiarEstado(id, nuevoEstado);
            }
            recargarTabla();
            if (ids.size() == 1) {
                seleccionarEventoPorId(ids.get(0));
                mostrarExito("Estado actualizado a «" + TextoVista.etiqueta(nuevoEstado) + "».");
            } else {
                limpiarFormulario();
                mostrarExito("Estado actualizado a «" + TextoVista.etiqueta(nuevoEstado) + "» en "
                        + ids.size() + " eventos.");
            }
        } catch (RuntimeException ex) {
            mostrarErrorFormulario(ex.getMessage());
        }
    }

    @FXML
    public void eliminarSeleccionados() {
        eliminarEventos(List.copyOf(tablaEventos.getSelectionModel().getSelectedItems()));
    }

    private void eliminarEventos(List<Evento> eventos) {
        try {
            if (confirmarYEliminar(eventoService, eventos)) {
                recargarTabla();
                if (eventoSeleccionado != null && eventos.stream()
                        .anyMatch(evento -> evento.getId().equals(eventoSeleccionado.getId()))) {
                    limpiarFormulario();
                }
                mostrarExito(eventos.size() == 1 ? "Evento eliminado correctamente."
                        : eventos.size() + " eventos eliminados correctamente.");
            }
        } catch (RuntimeException ex) {
            mostrarErrorFormulario("No se pudo eliminar: " + ex.getMessage());
        }
    }

    static boolean confirmarYEliminar(EventoService servicio, List<Evento> eventos) {
        if (eventos.isEmpty()) {
            return false;
        }
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación");
        Evento primero = eventos.getFirst();
        confirmacion.setHeaderText(eventos.size() == 1
                ? "¿Eliminar «" + primero.getNombre() + "» (evento " + primero.getId() + ")?"
                : "¿Eliminar los " + eventos.size() + " eventos seleccionados?");
        confirmacion.setContentText("También se eliminarán las participaciones y proyecciones asociadas.");
        if (confirmacion.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
            return false;
        }
        for (Evento evento : eventos) {
            servicio.eliminarEvento(evento.getId());
        }
        return true;
    }

    @FXML
    public void agregarPeliculaACartelera() {
        if (!(eventoSeleccionado instanceof CicloCine ciclo)) {
            return;
        }

        try {
            String titulo = txtPeliculaTitulo.getText() == null ? "" : txtPeliculaTitulo.getText().trim();
            String director = txtPeliculaDirector.getText() == null ? "" : txtPeliculaDirector.getText().trim();
            Integer duracion = parsearEnteroPositivo(txtPeliculaDuracion.getText(), "La duración de la película");
            Integer orden = parsearEnteroPositivo(txtPeliculaOrden.getText(), "El orden de proyección");

            Pelicula pelicula = new Pelicula(titulo, director, duracion);
            eventoService.agregarPelicula(ciclo.getId(), pelicula, orden);

            txtPeliculaTitulo.clear();
            txtPeliculaDirector.clear();
            txtPeliculaDuracion.clear();
            txtPeliculaOrden.clear();

            cargarCarteleraDesdeServicio(ciclo.getId());
            mostrarExito("Película agregada a la cartelera en orden #" + orden + ".");
        } catch (IllegalArgumentException | NoSuchElementException ex) {
            mostrarErrorFormulario(ex.getMessage());
        } catch (RuntimeException ex) {
            mostrarErrorFormulario("Error al agregar película: " + ex.getMessage());
        }
    }

    private void mostrarCartelera(CicloCine ciclo) {
        cardCartelera.setVisible(true);
        cardCartelera.setManaged(true);
        lblTituloCartelera.setText("Cartelera: " + ciclo.getNombre());
        cargarCarteleraDesdeServicio(ciclo.getId());
    }

    private void cargarCarteleraDesdeServicio(Long cicloId) {
        try {
            tablaCartelera.setItems(FXCollections.observableArrayList(
                    eventoService.obtenerCarteleraOrdenada(cicloId)
            ));
        } catch (RuntimeException ex) {
            mostrarErrorFormulario("No se pudo cargar la cartelera: " + ex.getMessage());
        }
    }

    private void ocultarCartelera() {
        cardCartelera.setVisible(false);
        cardCartelera.setManaged(false);
        tablaCartelera.getItems().clear();
    }

    @FXML
    public void limpiarFormulario() {
        eventoSeleccionado = null;
        cmbTipoEvento.setDisable(false);
        if (cmbTipoEvento.getValue() == null) {
            cmbTipoEvento.getSelectionModel().selectFirst();
        }

        txtNombre.clear();
        dpFechaInicio.setValue(LocalDate.now().plusDays(1));
        txtHoraInicio.setText("18:00");
        txtDuracionMinutos.clear();
        chkRequiereInscripcion.setSelected(false);
        txtCupoMaximo.clear();

        txtCantidadStands.clear();
        cmbTipoEspacio.getSelectionModel().selectFirst();
        cmbTipoEntrada.getSelectionModel().selectFirst();
        cmbTipoArte.getSelectionModel().selectFirst();
        cmbModalidad.getSelectionModel().selectFirst();
        chkCharlaPosterior.setSelected(false);

        actualizarPanelEspecifico();
        ocultarCartelera();

        lblModoFormulario.setText("Nuevo evento");
        btnGuardar.setText("Crear evento");
        btnGuardar.setDisable(false);
        btnCambiarEstado.setDisable(true);
        tablaEventos.getSelectionModel().clearSelection();
    }

    @FXML
    public void recargarTabla() {
        try {
            listaEventos.setAll(eventoService.listarTodos());
        } catch (RuntimeException ex) {
            mostrarErrorFormulario("Error al consultar eventos: " + ex.getMessage());
        }
    }

    private void seleccionarEventoPorId(Long id) {
        tablaEventos.getSelectionModel().clearSelection();
        for (Evento ev : listaEventos) {
            if (ev.getId().equals(id)) {
                paginacion.seleccionar(ev);
                break;
            }
        }
    }

    private LocalTime parsearHora(String textoHora) {
        if (textoHora == null || textoHora.isBlank()) {
            throw new IllegalArgumentException("La hora de inicio es obligatoria (formato HH:mm)");
        }
        try {
            return LocalTime.parse(textoHora.trim(), FORMATO_HORA);
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException("Formato de hora inválido. Use HH:mm (ejemplo: 19:30)");
        }
    }

    private Integer parsearEnteroPositivo(String texto, String nombreCampo) {
        if (texto == null || texto.isBlank()) {
            throw new IllegalArgumentException(nombreCampo + " es obligatorio");
        }
        try {
            int valor = Integer.parseInt(texto.trim());
            if (valor <= 0) {
                throw new IllegalArgumentException(nombreCampo + " debe ser mayor que cero");
            }
            return valor;
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(nombreCampo + " debe ser un número entero válido");
        }
    }

    private Integer parsearEnteroOpcional(String texto, String nombreCampo) {
        if (texto == null || texto.isBlank()) {
            return null;
        }
        return parsearEnteroPositivo(texto, nombreCampo);
    }

    private String obtenerNombreTipo(Evento evento) {
        return switch (evento) {
            case Feria ignored -> TIPO_FERIA;
            case Concierto ignored -> TIPO_CONCIERTO;
            case Exposicion ignored -> TIPO_EXPOSICION;
            case Taller ignored -> TIPO_TALLER;
            case CicloCine ignored -> TIPO_CICLO_CINE;
            default -> evento.getClass().getSimpleName();
        };
    }

    private String formatearCupo(Evento evento) {
        if (Boolean.FALSE.equals(evento.getRequiereInscripcion())) {
            return "Abierto";
        }
        int inscritos = evento.obtenerParticipantes().size();
        if (evento.getCupoMaximo() == null) {
            return inscritos + " / Sin límite";
        }
        return inscritos + " / " + evento.getCupoMaximo();
    }

    private String obtenerResumenEspecifico(Evento evento) {
        return switch (evento) {
            case Feria f -> f.getCantidadStands() + " stands · " + TextoVista.etiqueta(f.getTipoEspacio());
            case Concierto c -> "Entrada " + TextoVista.etiqueta(c.getTipoEntrada()).toLowerCase();
            case Exposicion e -> "Arte: " + TextoVista.etiqueta(e.getTipoArte());
            case Taller t -> TextoVista.etiqueta(t.getModalidad());
            case CicloCine cc -> Boolean.TRUE.equals(cc.getTieneCharlaPosterior())
                    ? "Con charla posterior" : "Sin charla posterior";
            default -> "";
        };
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
        private void configurarFiltrosEntrada() {
        // 1. DatePicker: bloquear días anteriores a hoy en el calendario
        dpFechaInicio.setDayCellFactory(picker -> new DateCell() {
            @Override
            public void updateItem(LocalDate date, boolean empty) {
                super.updateItem(date, empty);
                if (date != null && date.isBefore(LocalDate.now())) {
                    setDisable(true);
                    setStyle("-fx-background-color: #f1f5f9; -fx-text-fill: #94a3b8;");
                }
            }
        });

        // 2. DatePicker editor: no permitir letras (solo dígitos y '/')
        dpFechaInicio.getEditor().setTextFormatter(new TextFormatter<>(change -> {
            String nuevoTexto = change.getControlNewText();
            if (nuevoTexto.matches("[0-9/]{0,10}")) {
                return change;
            }
            return null;
        }));

        // 3. Hora: solo dígitos y ':', máximo 5 caracteres (HH:mm)
        txtHoraInicio.setTextFormatter(new TextFormatter<>(change -> {
            String nuevoTexto = change.getControlNewText();
            if (nuevoTexto.matches("[0-9:]{0,5}")) {
                return change;
            }
            return null;
        }));

        // 4. Campos numéricos: solo dígitos
        aplicarFiltroSoloEnteros(txtDuracionMinutos);
        aplicarFiltroSoloEnteros(txtCupoMaximo);
        aplicarFiltroSoloEnteros(txtCantidadStands);
        aplicarFiltroSoloEnteros(txtPeliculaDuracion);
        aplicarFiltroSoloEnteros(txtPeliculaOrden);
    }

    private void aplicarFiltroSoloEnteros(TextField campo) {
        if (campo == null) {
            return;
        }
        campo.setTextFormatter(new TextFormatter<>(change -> {
            String nuevoTexto = change.getControlNewText();
            if (nuevoTexto.matches("\\d*")) {
                return change;
            }
            return null;
        }));
    }

}
