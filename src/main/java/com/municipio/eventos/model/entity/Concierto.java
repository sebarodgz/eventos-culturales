package com.municipio.eventos.model.entity;

import com.municipio.eventos.model.enums.RolPersona;
import com.municipio.eventos.model.enums.TipoEntrada;

import java.time.LocalDateTime;
import java.util.List;

public class Concierto extends Evento {
    private TipoEntrada tipoEntrada;

    public Concierto(Long id, String nombre, LocalDateTime fechaInicio,
                     Integer duracionEstimadaMinutos, Boolean requiereInscripcion,
                     Integer cupoMaximo, TipoEntrada tipoEntrada) {
        super(id, nombre, fechaInicio, duracionEstimadaMinutos, requiereInscripcion, cupoMaximo);
        setTipoEntrada(tipoEntrada);
    }

    public TipoEntrada getTipoEntrada() {
        return tipoEntrada;
    }

    public final void setTipoEntrada(TipoEntrada tipoEntrada) {
        if (tipoEntrada == null) {
            throw new IllegalArgumentException("El tipo de entrada es obligatorio");
        }
        this.tipoEntrada = tipoEntrada;
    }

    public List<Persona> obtenerArtistas() {
        return obtenerPersonasPorRol(RolPersona.ARTISTA);
    }
}
