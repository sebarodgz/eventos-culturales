package com.municipio.eventos.model.entity;

import com.municipio.eventos.model.enums.TipoEspacio;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "ferias")
public class Feria extends Evento {
    @Column(name = "cantidad_stands", nullable = false)
    private Integer cantidadStands;
    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_espacio", nullable = false)
    private TipoEspacio tipoEspacio;

    protected Feria() {
    }

    public Feria(Long id, String nombre, LocalDateTime fechaInicio,
                 Integer duracionEstimadaMinutos, Boolean requiereInscripcion,
                 Integer cupoMaximo, Integer cantidadStands, TipoEspacio tipoEspacio) {
        super(id, nombre, fechaInicio, duracionEstimadaMinutos, requiereInscripcion, cupoMaximo);
        this.cantidadStands = validarCantidadStands(cantidadStands);
        this.tipoEspacio = validarTipoEspacio(tipoEspacio);
    }

    public Integer getCantidadStands() {
        return cantidadStands;
    }

    public void setCantidadStands(Integer cantidadStands) {
        this.cantidadStands = validarCantidadStands(cantidadStands);
    }

    private static Integer validarCantidadStands(Integer cantidadStands) {
        if (cantidadStands == null || cantidadStands <= 0) {
            throw new IllegalArgumentException("La cantidad de stands debe ser mayor que cero");
        }
        return cantidadStands;
    }

    public TipoEspacio getTipoEspacio() {
        return tipoEspacio;
    }

    public void setTipoEspacio(TipoEspacio tipoEspacio) {
        this.tipoEspacio = validarTipoEspacio(tipoEspacio);
    }

    private static TipoEspacio validarTipoEspacio(TipoEspacio tipoEspacio) {
        if (tipoEspacio == null) {
            throw new IllegalArgumentException("El tipo de espacio es obligatorio");
        }
        return tipoEspacio;
    }
}
