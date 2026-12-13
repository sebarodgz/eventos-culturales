package com.municipio.eventos.model.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Entity
@Table(name = "ciclos_cine")
public class CicloCine extends Evento {
    @Column(name = "tiene_charla_posterior", nullable = false)
    private Boolean tieneCharlaPosterior;
    @OneToMany(mappedBy = "cicloCine", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ProyeccionCine> proyecciones = new ArrayList<>();

    protected CicloCine() {
    }

    public CicloCine(Long id, String nombre, LocalDateTime fechaInicio,
                     Integer duracionEstimadaMinutos, Boolean requiereInscripcion,
                     Integer cupoMaximo, Boolean tieneCharlaPosterior) {
        super(id, nombre, fechaInicio, duracionEstimadaMinutos, requiereInscripcion, cupoMaximo);
        this.tieneCharlaPosterior = validarTieneCharlaPosterior(tieneCharlaPosterior);
    }

    public Boolean getTieneCharlaPosterior() {
        return tieneCharlaPosterior;
    }

    public void setTieneCharlaPosterior(Boolean tieneCharlaPosterior) {
        this.tieneCharlaPosterior = validarTieneCharlaPosterior(tieneCharlaPosterior);
    }

    private static Boolean validarTieneCharlaPosterior(Boolean tieneCharlaPosterior) {
        if (tieneCharlaPosterior == null) {
            throw new IllegalArgumentException("Debe indicarse si hay una charla posterior");
        }
        return tieneCharlaPosterior;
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
        proyecciones.add(new ProyeccionCine(this, orden, pelicula));
    }

    public List<ProyeccionCine> obtenerCarteleraOrdenada() {
        return proyecciones.stream()
                .sorted(Comparator.comparing(ProyeccionCine::getOrden))
                .toList();
    }
}
