package com.municipio.eventos.model.entity;

import com.municipio.eventos.model.enums.RolPersona;

import jakarta.persistence.Access;
import jakarta.persistence.AccessType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.LocalDateTime;

@Entity
@Table(name = "participaciones_evento", uniqueConstraints =
    @UniqueConstraint(name = "uk_participacion_evento_persona_rol",
            columnNames = {"evento_id", "persona_id", "rol"}))
@Access(AccessType.FIELD)
public class ParticipacionEvento {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Enumerated(EnumType.STRING)
    @Column(name = "rol", nullable = false)
    private RolPersona rol;
    @Column(name = "fecha_registro", nullable = false)
    private LocalDateTime fechaRegistro;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "persona_id", nullable = false)
    private Persona persona;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "evento_id", nullable = false)
    private Evento evento;

    protected ParticipacionEvento() {
    }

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
