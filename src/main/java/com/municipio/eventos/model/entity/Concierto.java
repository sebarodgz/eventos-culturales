package com.municipio.eventos.model.entity;

import com.municipio.eventos.model.enums.RolPersona;
import com.municipio.eventos.model.enums.TipoEntrada;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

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
        this.tipoEntrada = Objects.requireNonNull(tipoEntrada, "El tipo de entrada es obligatorio");
    }

    public List<Persona> obtenerArtistas() {
        return obtenerPersonasPorRol(RolPersona.ARTISTA);
    }
}
