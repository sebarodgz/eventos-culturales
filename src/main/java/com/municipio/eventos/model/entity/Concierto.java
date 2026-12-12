package com.municipio.eventos.model.entity;

import com.municipio.eventos.model.enums.RolPersona;
import com.municipio.eventos.model.enums.TipoEntrada;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "conciertos")
public class Concierto extends Evento {
    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_entrada", nullable = false)
    private TipoEntrada tipoEntrada;

    protected Concierto() {
    }

    public Concierto(Long id, String nombre, LocalDateTime fechaInicio,
                     Integer duracionEstimadaMinutos, Boolean requiereInscripcion,
                     Integer cupoMaximo, TipoEntrada tipoEntrada) {
        super(id, nombre, fechaInicio, duracionEstimadaMinutos, requiereInscripcion, cupoMaximo);
        this.tipoEntrada = validarTipoEntrada(tipoEntrada);
    }

    public TipoEntrada getTipoEntrada() {
        return tipoEntrada;
    }

    public void setTipoEntrada(TipoEntrada tipoEntrada) {
        this.tipoEntrada = validarTipoEntrada(tipoEntrada);
    }

    private static TipoEntrada validarTipoEntrada(TipoEntrada tipoEntrada) {
        if (tipoEntrada == null) {
            throw new IllegalArgumentException("El tipo de entrada es obligatorio");
        }
        return tipoEntrada;
    }

    public List<Persona> obtenerArtistas() {
        return obtenerPersonasPorRol(RolPersona.ARTISTA);
    }
}
