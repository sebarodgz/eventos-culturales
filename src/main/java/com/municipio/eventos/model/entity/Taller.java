package com.municipio.eventos.model.entity;

import com.municipio.eventos.model.enums.Modalidad;

import java.time.LocalDateTime;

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
        if (modalidad == null) {
            throw new IllegalArgumentException("La modalidad es obligatoria");
        }
        this.modalidad = modalidad;
    }

    @Override
    public final void setCupoMaximo(Integer cupoMaximo) {
        super.setCupoMaximo(exigirCupoMaximo(cupoMaximo));
    }

    private static Integer exigirCupoMaximo(Integer cupoMaximo) {
        if (cupoMaximo == null) {
            throw new IllegalArgumentException("El cupo máximo del taller es obligatorio");
        }
        return cupoMaximo;
    }
}
