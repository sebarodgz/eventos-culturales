package com.municipio.eventos.controller;

import com.municipio.eventos.model.entity.CicloCine;
import com.municipio.eventos.model.entity.Concierto;
import com.municipio.eventos.model.entity.Evento;
import com.municipio.eventos.model.entity.Exposicion;
import com.municipio.eventos.model.entity.Feria;
import com.municipio.eventos.model.entity.Taller;
import com.municipio.eventos.model.enums.EstadoEvento;
import com.municipio.eventos.service.EventoService;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.layout.FlowPane;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.HBox;
import javafx.util.StringConverter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.Month;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;

public class CalendarioController {

    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter FORMATO_HORA = DateTimeFormatter.ofPattern("HH:mm");
    private static final Locale LOCALE_ES = Locale.forLanguageTag("es-AR");

    // Modos de consulta
    @FXML
    private RadioButton rbPorMes;
    @FXML
    private RadioButton rbPorRango;
    @FXML
    private HBox boxFiltroMes;
    @FXML
    private ComboBox<Month> cmbMes;
    @FXML
    private ComboBox<Integer> cmbAnio;
    @FXML
    private HBox boxFiltroRango;
    @FXML
    private DatePicker dpDesde;
    @FXML
    private DatePicker dpHasta;

    // Filtros secundarios
    @FXML
    private ComboBox<String> cmbFiltroTipo;
    @FXML
    private ComboBox<String> cmbFiltroEstado;
    @FXML
    private TextField txtBuscar;

    // Resumen y mensajes
    @FXML
    private Label lblResumenPeriodo;
    @FXML
    private Label lblMensajeEstado;

    // Tabla de agenda
    @FXML
    private FlowPane controlesPaginacion;
    @FXML
    private TableView<Evento> tablaCalendario;
    @FXML
    private TableColumn<Evento, String> colFecha;
    @FXML
    private TableColumn<Evento, String> colHorario;
    @FXML
    private TableColumn<Evento, String> colNombre;
    @FXML
    private TableColumn<Evento, String> colTipo;
    @FXML
    private TableColumn<Evento, String> colEstado;
    @FXML
    private TableColumn<Evento, Number> colInscritos;
    @FXML
    private TableColumn<Evento, String> colDetalle;

    private final EventoService eventoService = new EventoService();
    private final ObservableList<Evento> listaEventosPeriodo = FXCollections.observableArrayList();
    private FilteredList<Evento> listaFiltrada;
    private TablaPaginada<Evento> paginacion;
    private Consumer<Evento> editarEvento;

    void configurarEdicion(Consumer<Evento> editarEvento) {
        this.editarEvento = editarEvento;
    }

    @FXML
    public void initialize() {
        TextoVista.presentarFecha(dpDesde);
        TextoVista.presentarFecha(dpHasta);
        configurarControlesPeriodo();
        configurarFiltrosSecundarios();
        configurarTabla();

        consultarAgenda();
    }

    private void configurarControlesPeriodo() {
        ToggleGroup grupoModo = new ToggleGroup();
        rbPorMes.setToggleGroup(grupoModo);
        rbPorRango.setToggleGroup(grupoModo);
        rbPorMes.setSelected(true);

        grupoModo.selectedToggleProperty().addListener((obs, viejo, nuevo) -> {
            boolean porMes = rbPorMes.isSelected();
            boxFiltroMes.setVisible(porMes);
            boxFiltroMes.setManaged(porMes);
            boxFiltroRango.setVisible(!porMes);
            boxFiltroRango.setManaged(!porMes);
            consultarAgenda();
        });

        boxFiltroRango.setVisible(false);
        boxFiltroRango.setManaged(false);

        cmbMes.setItems(FXCollections.observableArrayList(Month.values()));
        cmbMes.setConverter(new StringConverter<>() {
            @Override
            public String toString(Month mes) {
                if (mes == null) {
                    return "";
                }
                String nombre = mes.getDisplayName(TextStyle.FULL, LOCALE_ES);
                return nombre.substring(0, 1).toUpperCase(LOCALE_ES) + nombre.substring(1);
            }

            @Override
            public Month fromString(String string) {
                return null;
            }
        });
        cmbMes.setValue(LocalDate.now().getMonth());

        int anioActual = LocalDate.now().getYear();
        cmbAnio.setItems(FXCollections.observableArrayList(
                anioActual - 1, anioActual, anioActual + 1, anioActual + 2
        ));
        cmbAnio.setValue(anioActual);

        dpDesde.setValue(LocalDate.now().withDayOfMonth(1));
        dpHasta.setValue(LocalDate.now().withDayOfMonth(LocalDate.now().lengthOfMonth()));

        cmbMes.valueProperty().addListener((obs, v, n) -> {
            if (rbPorMes.isSelected()) {
                consultarAgenda();
            }
        });
        cmbAnio.valueProperty().addListener((obs, v, n) -> {
            if (rbPorMes.isSelected()) {
                consultarAgenda();
            }
        });
    }

    private void configurarFiltrosSecundarios() {
        cmbFiltroTipo.setItems(FXCollections.observableArrayList(
                "TODOS", "Feria", "Concierto", "Exposición", "Taller", "Ciclo de Cine"
        ));
        cmbFiltroTipo.getSelectionModel().selectFirst();

        ObservableList<String> estados = FXCollections.observableArrayList("TODOS");
        for (EstadoEvento estado : EstadoEvento.values()) {
            estados.add(estado.name());
        }
        cmbFiltroEstado.setItems(estados);
        cmbFiltroEstado.getSelectionModel().selectFirst();
        TextoVista.presentarOpciones(cmbFiltroEstado);

        cmbFiltroTipo.valueProperty().addListener((obs, v, n) -> filtrarDesdePrimeraPagina());
        cmbFiltroEstado.valueProperty().addListener((obs, v, n) -> filtrarDesdePrimeraPagina());
        txtBuscar.textProperty().addListener((obs, v, n) -> filtrarDesdePrimeraPagina());
    }

    private void configurarTabla() {
        tablaCalendario.setRowFactory(tv -> new TableRow<>() {
            @Override
            protected void updateItem(Evento item, boolean empty) {
                super.updateItem(item, empty);
                getStyleClass().remove("fila-terminada");
                if (!empty && item != null && item.getEstado() == EstadoEvento.FINALIZADO) {
                    getStyleClass().add("fila-terminada");
                }
            }
        });

        colFecha.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getFechaInicio().format(FORMATO_FECHA)));
        colHorario.setCellValueFactory(cell -> {
            LocalDateTime inicio = cell.getValue().getFechaInicio();
            LocalDateTime fin = inicio.plusMinutes(cell.getValue().getDuracionEstimadaMinutos());
            return new SimpleStringProperty(inicio.format(FORMATO_HORA) + " - " + fin.format(FORMATO_HORA));
        });
        colNombre.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getNombre()));
        colTipo.setCellValueFactory(cell -> new SimpleStringProperty(obtenerNombreTipo(cell.getValue())));
        colEstado.setCellValueFactory(cell -> new SimpleStringProperty(TextoVista.etiqueta(cell.getValue().getEstado())));
        colFecha.setComparator(Comparator.comparing(fecha -> LocalDate.parse(fecha, FORMATO_FECHA)));
        colInscritos.setCellValueFactory(cell ->
                new SimpleIntegerProperty(cell.getValue().obtenerParticipantes().size()));
        colDetalle.setCellValueFactory(cell -> new SimpleStringProperty(obtenerResumenEspecifico(cell.getValue())));

        listaFiltrada = new FilteredList<>(listaEventosPeriodo, e -> true);
        paginacion = new TablaPaginada<>(tablaCalendario, listaFiltrada, controlesPaginacion);
        paginacion.agregarAcciones(evento -> {
            if (editarEvento != null) {
                editarEvento.accept(evento);
            }
        }, this::eliminarEvento, null);
    }

    @FXML
    public void consultarAgenda() {
        limpiarMensaje();
        try {
            List<Evento> resultados;
            if (rbPorMes.isSelected()) {
                Month mes = cmbMes.getValue();
                Integer anio = cmbAnio.getValue();
                if (mes == null || anio == null) {
                    return;
                }
                resultados = eventoService.obtenerEventosPorMes(anio, mes.getValue());
            } else {
                LocalDate desde = dpDesde.getValue();
                LocalDate hasta = dpHasta.getValue();
                if (desde == null || hasta == null) {
                    mostrarError("Debe seleccionar ambas fechas (Desde y Hasta).");
                    return;
                }
                if (hasta.isBefore(desde)) {
                    mostrarError("La fecha 'Hasta' no puede ser anterior a la fecha 'Desde'.");
                    return;
                }
                LocalDateTime inicio = desde.atStartOfDay();
                LocalDateTime fin = hasta.atTime(LocalTime.MAX);
                resultados = eventoService.listarEntreFechas(inicio, fin);
            }

            listaEventosPeriodo.setAll(resultados.stream()
                    .sorted(Comparator.comparing(Evento::getFechaInicio)).toList());
            aplicarFiltrosSecundarios();
        } catch (IllegalArgumentException ex) {
            mostrarError(ex.getMessage());
        } catch (RuntimeException ex) {
            mostrarError("Error al consultar el calendario: " + ex.getMessage());
        }
    }

    @FXML
    public void irAHoy() {
        LocalDate hoy = LocalDate.now();
        rbPorMes.setSelected(true);
        cmbAnio.setValue(hoy.getYear());
        cmbMes.setValue(hoy.getMonth());
        dpDesde.setValue(hoy.withDayOfMonth(1));
        dpHasta.setValue(hoy.withDayOfMonth(hoy.lengthOfMonth()));
        consultarAgenda();
    }

    private void eliminarEvento(Evento evento) {
        try {
            if (EventoController.confirmarYEliminar(eventoService, List.of(evento))) {
                consultarAgenda();
                if (lblMensajeEstado.getText().isEmpty()) {
                    lblMensajeEstado.getStyleClass().add("msg-ok");
                    lblMensajeEstado.setText("Evento eliminado correctamente.");
                }
            }
        } catch (RuntimeException ex) {
            mostrarError("No se pudo eliminar el evento: " + ex.getMessage());
        }
    }

    private void filtrarDesdePrimeraPagina() {
        aplicarFiltrosSecundarios();
        paginacion.primeraPagina();
    }

    private void aplicarFiltrosSecundarios() {
        String tipoFiltro = cmbFiltroTipo.getValue();
        String estadoFiltro = cmbFiltroEstado.getValue();
        String texto = txtBuscar.getText() == null ? "" : txtBuscar.getText().trim().toLowerCase();

        listaFiltrada.setPredicate(ev -> {
            boolean coincideTipo = tipoFiltro == null
                    || "TODOS".equals(tipoFiltro)
                    || obtenerNombreTipo(ev).equals(tipoFiltro);

            boolean coincideEstado = estadoFiltro == null
                    || "TODOS".equals(estadoFiltro)
                    || ev.getEstado().name().equals(estadoFiltro);

            boolean coincideTexto = texto.isEmpty()
                    || ev.getNombre().toLowerCase().contains(texto)
                    || obtenerNombreTipo(ev).toLowerCase().contains(texto);

            return coincideTipo && coincideEstado && coincideTexto;
        });

        actualizarResumen();
    }

    private void actualizarResumen() {
        long total = listaFiltrada.size();
        long confirmados = listaFiltrada.stream()
                .filter(e -> e.getEstado() == EstadoEvento.CONFIRMADO)
                .count();
        long finalizados = listaFiltrada.stream()
                .filter(e -> e.getEstado() == EstadoEvento.FINALIZADO)
                .count();

        lblResumenPeriodo.setText(String.format(
                "Eventos en vista: %d   |   Confirmados: %d   |   Finalizados: %d",
                total, confirmados, finalizados
        ));
    }

    private String obtenerNombreTipo(Evento evento) {
        return switch (evento) {
            case Feria ignored -> "Feria";
            case Concierto ignored -> "Concierto";
            case Exposicion ignored -> "Exposición";
            case Taller ignored -> "Taller";
            case CicloCine ignored -> "Ciclo de Cine";
            default -> evento.getClass().getSimpleName();
        };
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

    private void mostrarError(String mensaje) {
        lblMensajeEstado.getStyleClass().removeAll("msg-ok");
        if (!lblMensajeEstado.getStyleClass().contains("msg-error")) {
            lblMensajeEstado.getStyleClass().add("msg-error");
        }
        lblMensajeEstado.setText(mensaje);
    }

    private void limpiarMensaje() {
        lblMensajeEstado.setText("");
        lblMensajeEstado.getStyleClass().removeAll("msg-ok", "msg-error");
    }
}
