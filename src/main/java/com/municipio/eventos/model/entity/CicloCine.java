package com.municipio.eventos.model.entity;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class CicloCine extends Evento {
    private Boolean tieneCharlaPosterior;
    private final List<ProyeccionCine> proyecciones = new ArrayList<>();

    public CicloCine(Long id, String nombre, LocalDateTime fechaInicio,
                     Integer duracionEstimadaMinutos, Boolean requiereInscripcion,
                     Integer cupoMaximo, Boolean tieneCharlaPosterior) {
        super(id, nombre, fechaInicio, duracionEstimadaMinutos, requiereInscripcion, cupoMaximo);
        setTieneCharlaPosterior(tieneCharlaPosterior);
    }

    public Boolean getTieneCharlaPosterior() {
        return tieneCharlaPosterior;
    }

    public final void setTieneCharlaPosterior(Boolean tieneCharlaPosterior) {
        if (tieneCharlaPosterior == null) {
            throw new IllegalArgumentException("Debe indicarse si hay una charla posterior");
        }
        this.tieneCharlaPosterior = tieneCharlaPosterior;
    }

    public List<ProyeccionCine> getProyecciones() {
        return List.copyOf(proyecciones);
    }

    public void agregarPelicula(Pelicula pelicula, Integer orden) {
        for (ProyeccionCine proyeccion : proyecciones) {
            if (proyeccion.getOrden().equals(orden)) {
                throw new IllegalArgumentException("El orden de proyección ya existe en el ciclo");
            }
        }
        proyecciones.add(new ProyeccionCine(orden, pelicula));
    }

    public List<ProyeccionCine> obtenerCarteleraOrdenada() {
        return proyecciones.stream()
                .sorted(Comparator.comparing(ProyeccionCine::getOrden))
                .toList();
    }
}
