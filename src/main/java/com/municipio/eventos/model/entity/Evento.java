package com.municipio.eventos.model.entity;

import com.municipio.eventos.model.enums.EstadoEvento;
import com.municipio.eventos.model.enums.RolPersona;

import jakarta.persistence.Access;
import jakarta.persistence.AccessType;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "eventos")
@Access(AccessType.FIELD)
@Inheritance(strategy = InheritanceType.JOINED)
public abstract class Evento {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, columnDefinition = "text")
    private String nombre;
    @Column(name = "fecha_inicio", nullable = false)
    private LocalDateTime fechaInicio;
    @Column(name = "duracion_estimada_minutos", nullable = false)
    private Integer duracionEstimadaMinutos;
    @Column(name = "requiere_inscripcion", nullable = false)
    private Boolean requiereInscripcion;
    @Column(name = "cupo_maximo")
    private Integer cupoMaximo;
    @OneToMany(mappedBy = "evento", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ParticipacionEvento> participaciones = new ArrayList<>();
    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false)
    private EstadoEvento estado = EstadoEvento.EN_PLANIFICACION;

    protected Evento() {
    }

    protected Evento(Long id, String nombre, LocalDateTime fechaInicio,
                     Integer duracionEstimadaMinutos, Boolean requiereInscripcion,
                     Integer cupoMaximo) {
        this.id = id;
        this.nombre = validarNombre(nombre);
        this.fechaInicio = validarFechaInicio(fechaInicio);
        this.duracionEstimadaMinutos = validarDuracionEstimadaMinutos(duracionEstimadaMinutos);
        this.requiereInscripcion = validarRequiereInscripcion(requiereInscripcion);
        actualizarCupoMaximo(cupoMaximo);
    }

    public Long getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = validarNombre(nombre);
    }

    private static String validarNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre del evento es obligatorio");
        }
        return nombre;
    }

    public LocalDateTime getFechaInicio() {
        return fechaInicio;
    }

    public void setFechaInicio(LocalDateTime fechaInicio) {
        this.fechaInicio = validarFechaInicio(fechaInicio);
    }

    private static LocalDateTime validarFechaInicio(LocalDateTime fechaInicio) {
        if (fechaInicio == null) {
            throw new IllegalArgumentException("La fecha de inicio es obligatoria");
        }
        return fechaInicio;
    }

    public Integer getDuracionEstimadaMinutos() {
        return duracionEstimadaMinutos;
    }

    public void setDuracionEstimadaMinutos(Integer duracionEstimadaMinutos) {
        this.duracionEstimadaMinutos = validarDuracionEstimadaMinutos(duracionEstimadaMinutos);
    }

    private static Integer validarDuracionEstimadaMinutos(Integer duracionEstimadaMinutos) {
        if (duracionEstimadaMinutos == null || duracionEstimadaMinutos <= 0) {
            throw new IllegalArgumentException("La duración debe ser mayor que cero");
        }
        return duracionEstimadaMinutos;
    }

    public Boolean getRequiereInscripcion() {
        return requiereInscripcion;
    }

    public void setRequiereInscripcion(Boolean requiereInscripcion) {
        this.requiereInscripcion = validarRequiereInscripcion(requiereInscripcion);
    }

    private static Boolean validarRequiereInscripcion(Boolean requiereInscripcion) {
        if (requiereInscripcion == null) {
            throw new IllegalArgumentException("Debe indicarse si el evento requiere inscripción");
        }
        return requiereInscripcion;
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

    public boolean desasociarPersona(Long personaId, RolPersona rol) {
        Objects.requireNonNull(personaId, "El ID de la persona es obligatorio");
        Objects.requireNonNull(rol, "El rol es obligatorio");

        return participaciones.removeIf(p ->
                p.getPersona() != null
                && Objects.equals(p.getPersona().getId(), personaId)
                && p.getRol() == rol
        );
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
