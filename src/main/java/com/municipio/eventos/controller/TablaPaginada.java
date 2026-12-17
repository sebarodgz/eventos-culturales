package com.municipio.eventos.controller;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.collections.transformation.SortedList;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;

import java.util.function.Consumer;

/** Muestra una página de los resultados ya filtrados y ordenados. */
final class TablaPaginada<T> {
    private static final double ALTO_FILA = 36;
    private static final int FILAS_VISIBLES = 10;

    private final TableView<T> tabla;
    private final SortedList<T> resultados;
    private final ComboBox<Integer> cantidad = new ComboBox<>();
    private final Button anterior = new Button("Anterior");
    private final Button siguiente = new Button("Siguiente");
    private final Label pagina = new Label();
    private final Label registros = new Label();
    private int indice;

    TablaPaginada(TableView<T> tabla, ObservableList<T> filtrados, FlowPane controles) {
        this.tabla = tabla;
        resultados = new SortedList<>(filtrados);
        tabla.setFixedCellSize(ALTO_FILA);
        tabla.setPlaceholder(new Label("No hay registros para mostrar."));
        // El orden de la tabla se aplica a todos los resultados, antes de obtener la página.
        tabla.setSortPolicy(vista -> {
            resultados.setComparator(vista.getComparator());
            return true;
        });
        resultados.addListener((ListChangeListener<T>) cambio -> actualizar());

        cantidad.getItems().setAll(25, 50, 100);
        cantidad.setValue(25);
        Label etiquetaCantidad = new Label("Registros por página");
        etiquetaCantidad.setLabelFor(cantidad);
        cantidad.valueProperty().addListener((obs, viejo, nuevo) -> {
            indice = 0;
            actualizar();
        });
        anterior.getStyleClass().add("btn-secondary");
        siguiente.getStyleClass().add("btn-secondary");
        anterior.setOnAction(evento -> mostrarPagina(indice - 1));
        siguiente.setOnAction(evento -> mostrarPagina(indice + 1));
        controles.getChildren().setAll(etiquetaCantidad, cantidad, anterior, pagina, siguiente, registros);
        actualizar();
    }

    void primeraPagina() {
        mostrarPagina(0);
    }

    void seleccionar(T elemento) {
        int posicion = resultados.indexOf(elemento);
        if (posicion >= 0) {
            mostrarPagina(posicion / cantidad.getValue());
            tabla.getSelectionModel().select(posicion % cantidad.getValue());
            tabla.scrollTo(posicion % cantidad.getValue());
        }
    }

    private void mostrarPagina(int destino) {
        if (indice != destino) {
            indice = destino;
            actualizar();
        }
    }

    private void actualizar() {
        int total = resultados.size();
        int porPagina = cantidad.getValue();
        int paginas = Math.max(1, (total + porPagina - 1) / porPagina);
        indice = Math.clamp(indice, 0, paginas - 1);
        int desde = indice * porPagina;
        int hasta = Math.min(desde + porPagina, total);

        tabla.getSelectionModel().clearSelection();
        tabla.getItems().setAll(resultados.subList(desde, hasta));
        tabla.scrollTo(0);
        double alto = 54 + ALTO_FILA * Math.clamp(hasta - desde, 1, FILAS_VISIBLES);
        tabla.setPrefHeight(alto);
        tabla.setMaxHeight(alto);
        pagina.setText("Página " + (indice + 1) + " de " + paginas);
        registros.setText(total == 0 ? "Mostrando 0 de 0 registros"
                : "Mostrando " + (desde + 1) + "-" + hasta + " de " + total + " registros");
        anterior.setDisable(indice == 0);
        siguiente.setDisable(indice == paginas - 1);
    }

    void agregarAcciones(Consumer<T> editar, Consumer<T> eliminar, String motivoSinEdicion) {
        for (TableColumn<T, ?> columna : tabla.getColumns()) {
            mostrarTextoCompleto(columna);
        }
        TableColumn<T, T> acciones = new TableColumn<>("Acciones");
        acciones.setSortable(false);
        acciones.setReorderable(false);
        acciones.setMinWidth(150);
        acciones.setMaxWidth(150);
        acciones.setCellValueFactory(fila -> new ReadOnlyObjectWrapper<>(fila.getValue()));
        acciones.setCellFactory(columna -> new TableCell<>() {
            private final Button btnEditar = new Button("Editar");
            private final Button btnEliminar = new Button("Eliminar");
            private final HBox botones = new HBox(6, btnEditar, btnEliminar);

            {
                botones.setAlignment(Pos.CENTER);
                btnEditar.getStyleClass().addAll("btn-secondary", "btn-fila");
                btnEliminar.getStyleClass().addAll("btn-danger", "btn-fila");
                btnEditar.setDisable(editar == null);
                btnEditar.setOnAction(evento -> {
                    if (editar != null && getItem() != null) {
                        editar.accept(getItem());
                    }
                });
                btnEliminar.setOnAction(evento -> {
                    if (getItem() != null) {
                        eliminar.accept(getItem());
                    }
                });
            }

            @Override
            protected void updateItem(T registro, boolean vacia) {
                super.updateItem(registro, vacia);
                setGraphic(vacia || registro == null ? null : botones);
                setTooltip(vacia || registro == null || motivoSinEdicion == null
                        ? null : new Tooltip(motivoSinEdicion));
            }
        });
        tabla.getColumns().add(acciones);
    }

    private <V> void mostrarTextoCompleto(TableColumn<T, V> columna) {
        columna.setCellFactory(ignorada -> new TableCell<>() {
            private final Tooltip textoCompleto = new Tooltip();

            @Override
            protected void updateItem(V valor, boolean vacia) {
                super.updateItem(valor, vacia);
                String texto = vacia || valor == null ? null : valor.toString();
                setText(texto);
                textoCompleto.setText(texto);
                setTooltip(texto == null ? null : textoCompleto);
            }
        });
    }

    static void enfocarFormulario(Node campo) {
        for (Node nodo = campo.getParent(); nodo != null; nodo = nodo.getParent()) {
            if (nodo instanceof ScrollPane scroll) {
                scroll.setVvalue(scroll.getVmin());
                break;
            }
        }
        campo.requestFocus();
    }
}
