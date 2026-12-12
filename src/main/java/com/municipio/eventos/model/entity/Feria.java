package com.municipio.eventos.model.entity;

import com.municipio.eventos.model.enums.TipoEspacio;

import java.time.LocalDateTime;

public class Feria extends Evento {
    private Integer cantidadStands;
    private TipoEspacio tipoEspacio;

    public Feria(Long id, String nombre, LocalDateTime fechaInicio,
                 Integer duracionEstimadaMinutos, Boolean requiereInscripcion,
                 Integer cupoMaximo, Integer cantidadStands, TipoEspacio tipoEspacio) {
        super(id, nombre, fechaInicio, duracionEstimadaMinutos, requiereInscripcion, cupoMaximo);
        setCantidadStands(cantidadStands);
        setTipoEspacio(tipoEspacio);
    }

    public Integer getCantidadStands() {
        return cantidadStands;
    }

    public final void setCantidadStands(Integer cantidadStands) {
        if (cantidadStands == null || cantidadStands <= 0) {
            throw new IllegalArgumentException("La cantidad de stands debe ser mayor que cero");
        }
        this.cantidadStands = cantidadStands;
    }

    public TipoEspacio getTipoEspacio() {
        return tipoEspacio;
    }

    public final void setTipoEspacio(TipoEspacio tipoEspacio) {
        if (tipoEspacio == null) {
            throw new IllegalArgumentException("El tipo de espacio es obligatorio");
        }
        this.tipoEspacio = tipoEspacio;
    }
}
