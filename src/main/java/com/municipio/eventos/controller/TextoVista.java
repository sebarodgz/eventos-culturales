package com.municipio.eventos.controller;

import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.util.StringConverter;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;
import java.util.Locale;

final class TextoVista {
    private static final Locale ESPANOL = Locale.forLanguageTag("es-AR");
    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/uuuu", ESPANOL)
            .withResolverStyle(ResolverStyle.STRICT);

    private TextoVista() {
    }

    static String etiqueta(Object valor) {
        if (valor == null) {
            return "";
        }
        return switch (valor.toString()) {
            case "EN_PLANIFICACION" -> "En planificación";
            case "EN_EJECUCION" -> "En ejecución";
            case "FOTOGRAFIA" -> "Fotografía";
            default -> {
                String texto = valor.toString().toLowerCase(ESPANOL).replace('_', ' ');
                yield texto.isEmpty() ? "" : texto.substring(0, 1).toUpperCase(ESPANOL) + texto.substring(1);
            }
        };
    }

    static <T> void presentarOpciones(ComboBox<T> combo) {
        combo.setConverter(new StringConverter<>() {
            @Override
            public String toString(T valor) {
                return etiqueta(valor);
            }

            @Override
            public T fromString(String texto) {
                return null;
            }
        });
    }

    static void presentarFecha(DatePicker campo) {
        campo.setPromptText("dd/mm/aaaa");
        campo.setConverter(new StringConverter<>() {
            @Override
            public String toString(LocalDate fecha) {
                return fecha == null ? "" : FECHA.format(fecha);
            }

            @Override
            public LocalDate fromString(String texto) {
                return texto == null || texto.isBlank() ? null : LocalDate.parse(texto.strip(), FECHA);
            }
        });
    }
}
