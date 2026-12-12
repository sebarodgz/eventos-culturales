package com.municipio.eventos.model.entity;

import com.municipio.eventos.model.enums.EstadoEvento;
import com.municipio.eventos.model.enums.RolPersona;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public abstract class Evento {
    private final Long id;
    private String nombre;
    private LocalDateTime fechaInicio;
    private Integer duracionEstimadaMinutos;
    private Boolean requiereInscripcion;
    private Integer cupoMaximo;
    private final List<ParticipacionEvento> participaciones = new ArrayList<>();
    private EstadoEvento estado = EstadoEvento.EN_PLANIFICACION;

    protected Evento(Long id, String nombre, LocalDateTime fechaInicio,
                     Integer duracionEstimadaMinutos, Boolean requiereInscripcion,
                     Integer cupoMaximo) {
        this.id = id;
        setNombre(nombre);
        setFechaInicio(fechaInicio);
        setDuracionEstimadaMinutos(duracionEstimadaMinutos);
        setRequiereInscripcion(requiereInscripcion);
        actualizarCupoMaximo(cupoMaximo);
    }

    public Long getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public final void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre del evento es obligatorio");
        }
        this.nombre = nombre;
    }

    public LocalDateTime getFechaInicio() {
        return fechaInicio;
    }

    public final void setFechaInicio(LocalDateTime fechaInicio) {
        if (fechaInicio == null) {
            throw new IllegalArgumentException("La fecha de inicio es obligatoria");
        }
        this.fechaInicio = fechaInicio;
    }

    public Integer getDuracionEstimadaMinutos() {
        return duracionEstimadaMinutos;
    }

    public final void setDuracionEstimadaMinutos(Integer duracionEstimadaMinutos) {
        if (duracionEstimadaMinutos == null || duracionEstimadaMinutos <= 0) {
            throw new IllegalArgumentException("La duración debe ser mayor que cero");
        }
        this.duracionEstimadaMinutos = duracionEstimadaMinutos;
    }

    public Boolean getRequiereInscripcion() {
        return requiereInscripcion;
    }

    public final void setRequiereInscripcion(Boolean requiereInscripcion) {
        if (requiereInscripcion == null) {
            throw new IllegalArgumentException("Debe indicarse si el evento requiere inscripción");
        }
        this.requiereInscripcion = requiereInscripcion;
    }

    public Integer getCupoMaximo() {
        return cupoMaximo;
    }

    public void setCupoMaximo(Integer cupoMaximo) {
        actualizarCupoMaximo(cupoMaximo);
    }

    private void actualizarCupoMaximo(Integer cupoMaximo) {
        if (cupoMaximo != null && cupoMaximo <= 0) {
            throw new IllegalArgumentException("El cupo máximo debe ser mayor que cero");
        }
        if (cupoMaximo != null && cupoMaximo < contarParticipantes()) {
            throw new IllegalArgumentException("El cupo máximo es menor que la cantidad de inscritos");
        }
        this.cupoMaximo = cupoMaximo;
    }

    public List<ParticipacionEvento> getParticipaciones() {
        return List.copyOf(participaciones);
    }

    public EstadoEvento getEstado() {
        return estado;
    }

    public Boolean inscribirParticipante(Persona persona) {
        if (persona == null || estado != EstadoEvento.CONFIRMADO
                || !requiereInscripcion || !tieneCupoDisponible()) {
            return false;
        }

        return registrarParticipacion(persona, RolPersona.PARTICIPANTE);
    }

    public Boolean asociarPersona(Persona persona, RolPersona rol) {
        if (rol == RolPersona.PARTICIPANTE) {
            return inscribirParticipante(persona);
        }
        if (persona == null || rol == null) {
            return false;
        }

        return registrarParticipacion(persona, rol);
    }

    private boolean registrarParticipacion(Persona persona, RolPersona rol) {
        for (ParticipacionEvento participacion : participaciones) {
            if (participacion.getRol() == rol
                    && persona.getDni().equals(participacion.getPersona().getDni())) {
                return false;
            }
        }
        participaciones.add(new ParticipacionEvento(null, rol, LocalDateTime.now(), persona, this));
        return true;
    }

    public void cambiarEstado(EstadoEvento nuevoEstado) {
        if (nuevoEstado == null) {
            throw new IllegalArgumentException("El nuevo estado es obligatorio");
        }
        estado = nuevoEstado;
    }

    public Boolean tieneCupoDisponible() {
        return cupoMaximo == null || contarParticipantes() < cupoMaximo;
    }

    private long contarParticipantes() {
        return participaciones.stream()
                .filter(participacion -> participacion.getRol() == RolPersona.PARTICIPANTE)
                .count();
    }

    public Boolean esAbierto() {
        return !requiereInscripcion;
    }

    public List<Persona> obtenerPersonasPorRol(RolPersona rol) {
        return participaciones.stream()
                .filter(participacion -> participacion.getRol() == rol)
                .map(ParticipacionEvento::getPersona)
                .toList();
    }

    public List<Persona> obtenerParticipantes() {
        return obtenerPersonasPorRol(RolPersona.PARTICIPANTE);
    }
}
