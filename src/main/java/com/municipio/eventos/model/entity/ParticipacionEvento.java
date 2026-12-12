package com.municipio.eventos.model.entity;

import com.municipio.eventos.model.enums.RolPersona;

import java.time.LocalDateTime;

public class ParticipacionEvento {
    private final Long id;
    private final RolPersona rol;
    private final LocalDateTime fechaRegistro;
    private final Persona persona;
    private final Evento evento;

    public ParticipacionEvento(Long id, RolPersona rol, LocalDateTime fechaRegistro,
                               Persona persona, Evento evento) {
        if (rol == null) {
            throw new IllegalArgumentException("El rol es obligatorio");
        }
        if (fechaRegistro == null) {
            throw new IllegalArgumentException("La fecha de registro es obligatoria");
        }
        if (persona == null) {
            throw new IllegalArgumentException("La persona es obligatoria");
        }
        if (evento == null) {
            throw new IllegalArgumentException("El evento es obligatorio");
        }
        this.id = id;
        this.rol = rol;
        this.fechaRegistro = fechaRegistro;
        this.persona = persona;
        this.evento = evento;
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
