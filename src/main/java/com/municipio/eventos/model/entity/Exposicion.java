package com.municipio.eventos.model.entity;

import com.municipio.eventos.model.enums.TipoArte;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "exposiciones")
public class Exposicion extends Evento {
    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_arte", nullable = false)
    private TipoArte tipoArte;

    protected Exposicion() {
    }

    public Exposicion(Long id, String nombre, LocalDateTime fechaInicio,
                      Integer duracionEstimadaMinutos, Boolean requiereInscripcion,
                      Integer cupoMaximo, TipoArte tipoArte) {
        super(id, nombre, fechaInicio, duracionEstimadaMinutos, requiereInscripcion, cupoMaximo);
        this.tipoArte = validarTipoArte(tipoArte);
    }

    public TipoArte getTipoArte() {
        return tipoArte;
    }

    public void setTipoArte(TipoArte tipoArte) {
        this.tipoArte = validarTipoArte(tipoArte);
    }

    private static TipoArte validarTipoArte(TipoArte tipoArte) {
        if (tipoArte == null) {
            throw new IllegalArgumentException("El tipo de arte es obligatorio");
        }
        return tipoArte;
    }
}
