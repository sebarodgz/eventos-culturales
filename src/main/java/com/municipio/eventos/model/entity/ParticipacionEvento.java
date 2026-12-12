package com.municipio.eventos.model.entity;

import com.municipio.eventos.model.enums.RolPersona;

import java.time.LocalDateTime;
import java.util.Objects;

public class ParticipacionEvento {
    private final Long id;
    private final RolPersona rol;
    private final LocalDateTime fechaRegistro;
    private final Persona persona;
    private final Evento evento;

    public ParticipacionEvento(Long id, RolPersona rol, LocalDateTime fechaRegistro,
                               Persona persona, Evento evento) {
        this.id = id;
        this.rol = rol;
        this.fechaRegistro = fechaRegistro;
        this.persona = Objects.requireNonNull(persona, "La persona es obligatoria");
        this.evento = Objects.requireNonNull(evento, "El evento es obligatorio");
    }

    public Long getId() {
        return id;
    }

    public RolPersona getRol() {
        return rol;
    }

    public LocalDateTime getFechaRegistro() {
        return fechaRegistro;
    }

    public Persona getPersona() {
        return persona;
    }

    public Evento getEvento() {
        return evento;
    }
}
