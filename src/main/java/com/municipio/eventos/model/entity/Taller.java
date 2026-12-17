package com.municipio.eventos.model.entity;

import com.municipio.eventos.model.enums.Modalidad;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "talleres")
public class Taller extends Evento {
    @Enumerated(EnumType.STRING)
    @Column(name = "modalidad", nullable = false)
    private Modalidad modalidad;

    protected Taller() {
    }

    public Taller(Long id, String nombre, LocalDateTime fechaInicio,
                  Integer duracionEstimadaMinutos, Boolean requiereInscripcion,
                  Integer cupoMaximo, Modalidad modalidad) {
        super(id, nombre, fechaInicio, duracionEstimadaMinutos, exigirInscripcion(requiereInscripcion),
                exigirCupoMaximo(cupoMaximo));
        this.modalidad = validarModalidad(modalidad);
    }

    public Modalidad getModalidad() {
        return modalidad;
    }

    public void setModalidad(Modalidad modalidad) {
        this.modalidad = validarModalidad(modalidad);
    }

    private static Modalidad validarModalidad(Modalidad modalidad) {
        if (modalidad == null) {
            throw new IllegalArgumentException("La modalidad es obligatoria");
        }
        return modalidad;
    }

    @Override
    public void setCupoMaximo(Integer cupoMaximo) {
        super.setCupoMaximo(exigirCupoMaximo(cupoMaximo));
    }

    @Override
    public void setRequiereInscripcion(Boolean requiereInscripcion) {
        super.setRequiereInscripcion(exigirInscripcion(requiereInscripcion));
    }

    private static Boolean exigirInscripcion(Boolean requiereInscripcion) {
        if (!Boolean.TRUE.equals(requiereInscripcion)) {
            throw new IllegalArgumentException("Los talleres requieren inscripción previa");
        }
        return true;
    }

    private static Integer exigirCupoMaximo(Integer cupoMaximo) {
        if (cupoMaximo == null) {
            throw new IllegalArgumentException("El cupo máximo del taller es obligatorio");
        }
        return cupoMaximo;
    }
}
