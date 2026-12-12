package com.municipio.eventos.model.entity;

import com.municipio.eventos.model.enums.Modalidad;

import java.time.LocalDateTime;
import java.util.Objects;

public class Taller extends Evento {
    private Modalidad modalidad;

    public Taller(Long id, String nombre, LocalDateTime fechaInicio,
                  Integer duracionEstimadaMinutos, Boolean requiereInscripcion,
                  Integer cupoMaximo, Modalidad modalidad) {
        super(id, nombre, fechaInicio, duracionEstimadaMinutos, requiereInscripcion,
                exigirCupoMaximo(cupoMaximo));
        setModalidad(modalidad);
    }

    public Modalidad getModalidad() {
        return modalidad;
    }

    public final void setModalidad(Modalidad modalidad) {
        this.modalidad = Objects.requireNonNull(modalidad, "La modalidad es obligatoria");
    }

    @Override
    public final void setCupoMaximo(Integer cupoMaximo) {
        super.setCupoMaximo(exigirCupoMaximo(cupoMaximo));
    }

    private static Integer exigirCupoMaximo(Integer cupoMaximo) {
        return Objects.requireNonNull(cupoMaximo, "El cupo máximo del taller es obligatorio");
    }
}
