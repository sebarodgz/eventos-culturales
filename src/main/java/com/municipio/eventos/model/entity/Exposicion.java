package com.municipio.eventos.model.entity;

import com.municipio.eventos.model.enums.TipoArte;

import java.time.LocalDateTime;

public class Exposicion extends Evento {
    private TipoArte tipoArte;

    public Exposicion(Long id, String nombre, LocalDateTime fechaInicio,
                      Integer duracionEstimadaMinutos, Boolean requiereInscripcion,
                      Integer cupoMaximo, TipoArte tipoArte) {
        super(id, nombre, fechaInicio, duracionEstimadaMinutos, requiereInscripcion, cupoMaximo);
        setTipoArte(tipoArte);
    }

    public TipoArte getTipoArte() {
        return tipoArte;
    }

    public final void setTipoArte(TipoArte tipoArte) {
        if (tipoArte == null) {
            throw new IllegalArgumentException("El tipo de arte es obligatorio");
        }
        this.tipoArte = tipoArte;
    }
}
