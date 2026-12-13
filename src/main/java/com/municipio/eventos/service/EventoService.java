package com.municipio.eventos.service;

import com.municipio.eventos.model.entity.CicloCine;
import com.municipio.eventos.model.entity.Concierto;
import com.municipio.eventos.model.entity.Evento;
import com.municipio.eventos.model.entity.Exposicion;
import com.municipio.eventos.model.entity.Feria;
import com.municipio.eventos.model.entity.ParticipacionEvento;
import com.municipio.eventos.model.entity.Persona;
import com.municipio.eventos.model.entity.ProyeccionCine;
import com.municipio.eventos.model.entity.Taller;
import com.municipio.eventos.model.enums.EstadoEvento;
import com.municipio.eventos.model.enums.RolPersona;
import com.municipio.eventos.repository.EventoRepository;
import com.municipio.eventos.repository.PersonaRepository;
import com.municipio.eventos.util.JPAUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import org.hibernate.Hibernate;

import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;

public class EventoService {
    public Evento crearEvento(Evento evento) {
        return ejecutarEscritura(entityManager -> cargarDatos(new EventoRepository(entityManager).guardar(evento)));
    }

    public Evento actualizarEvento(Long id, Evento datosActualizados) {
        Objects.requireNonNull(datosActualizados, "Los datos actualizados del evento son obligatorios");
        return ejecutarEscritura(entityManager -> {
            Evento evento = buscarEventoParaEscritura(new EventoRepository(entityManager), id);
            Evento datos = Hibernate.unproxy(datosActualizados, Evento.class);
            if (evento.getClass() != datos.getClass()) {
                throw new IllegalArgumentException("No se puede cambiar el tipo de un evento existente");
            }

            evento.setNombre(datos.getNombre());
            evento.setFechaInicio(datos.getFechaInicio());
            evento.setDuracionEstimadaMinutos(datos.getDuracionEstimadaMinutos());
            evento.setRequiereInscripcion(datos.getRequiereInscripcion());
            evento.setCupoMaximo(datos.getCupoMaximo());
            actualizarDatosDelTipo(evento, datos);
            return cargarDatos(evento);
        });
    }

    public void eliminarEvento(Long id) {
        ejecutarEscritura(entityManager -> {
            EventoRepository repositorio = new EventoRepository(entityManager);
            repositorio.eliminar(buscarEventoParaEscritura(repositorio, id));
            return null;
        });
    }

    public boolean asociarPersona(Long eventoId, Long personaId, RolPersona rol) {
        return ejecutarEscritura(entityManager -> {
            Evento evento = buscarEventoParaEscritura(new EventoRepository(entityManager), eventoId);
            Persona persona = buscarPersonaObligatoria(entityManager, personaId);
            return evento.asociarPersona(persona, rol);
        });
    }

    public boolean inscribirParticipante(Long eventoId, Long personaId) {
        return ejecutarEscritura(entityManager -> {
            Evento evento = buscarEventoParaEscritura(new EventoRepository(entityManager), eventoId);
            Persona persona = buscarPersonaObligatoria(entityManager, personaId);
            return evento.inscribirParticipante(persona);
        });
    }

    public void cambiarEstado(Long eventoId, EstadoEvento nuevoEstado) {
        ejecutarEscritura(entityManager -> {
            Evento evento = buscarEventoParaEscritura(new EventoRepository(entityManager), eventoId);
            evento.cambiarEstado(nuevoEstado);
            return null;
        });
    }

    public Optional<Evento> buscarPorId(Long id) {
        try (EntityManager entityManager = JPAUtil.getEntityManager()) {
            return new EventoRepository(entityManager).buscarPorId(id).map(this::cargarDatos);
        }
    }

    public List<Evento> listarTodos() {
        return consultarListado(EventoRepository::listarTodos);
    }

    public List<Evento> listarPorEstado(EstadoEvento estado) {
        return consultarListado(repositorio -> repositorio.listarPorEstado(estado));
    }

    public List<Evento> listarEntreFechas(LocalDateTime inicio, LocalDateTime fin) {
        if (inicio == null || fin == null || !inicio.isBefore(fin)) {
            throw new IllegalArgumentException("El intervalo requiere una fecha de inicio anterior a la fecha de fin");
        }
        return consultarListado(repositorio -> repositorio.listarEntreFechas(inicio, fin));
    }

    private void actualizarDatosDelTipo(Evento evento, Evento datos) {
        switch (evento) {
            case Feria feria -> {
                Feria datosFeria = (Feria) datos;
                feria.setCantidadStands(datosFeria.getCantidadStands());
                feria.setTipoEspacio(datosFeria.getTipoEspacio());
            }
            case Concierto concierto -> concierto.setTipoEntrada(((Concierto) datos).getTipoEntrada());
            case Exposicion exposicion -> exposicion.setTipoArte(((Exposicion) datos).getTipoArte());
            case Taller taller -> taller.setModalidad(((Taller) datos).getModalidad());
            case CicloCine ciclo -> ciclo.setTieneCharlaPosterior(((CicloCine) datos).getTieneCharlaPosterior());
            default -> throw new IllegalArgumentException("Tipo de evento no admitido");
        }
    }

    private Evento buscarEventoParaEscritura(EventoRepository repositorio, Long id) {
        return repositorio.buscarPorIdConBloqueo(id)
                .orElseThrow(() -> new NoSuchElementException("No existe un evento con ID " + id));
    }

    private Persona buscarPersonaObligatoria(EntityManager entityManager, Long id) {
        return new PersonaRepository(entityManager).buscarPorId(id)
                .orElseThrow(() -> new NoSuchElementException("No existe una persona con ID " + id));
    }

    private List<Evento> consultarListado(Function<EventoRepository, List<Evento>> consulta) {
        try (EntityManager entityManager = JPAUtil.getEntityManager()) {
            List<Evento> eventos = consulta.apply(new EventoRepository(entityManager));
            eventos.forEach(this::cargarDatos);
            return eventos;
        }
    }

    private Evento cargarDatos(Evento evento) {
        for (ParticipacionEvento participacion : evento.getParticipaciones()) {
            Hibernate.initialize(participacion.getPersona());
            Hibernate.initialize(participacion.getEvento());
        }

        if (evento instanceof CicloCine ciclo) {
            for (ProyeccionCine proyeccion : ciclo.getProyecciones()) {
                Hibernate.initialize(proyeccion.getPelicula());
                Hibernate.initialize(proyeccion.getCicloCine());
            }
        }
        return evento;
    }

    private <T> T ejecutarEscritura(Function<EntityManager, T> operacion) {
        try (EntityManager entityManager = JPAUtil.getEntityManager()) {
            EntityTransaction transaccion = entityManager.getTransaction();
            try {
                transaccion.begin();
                T resultado = operacion.apply(entityManager);
                transaccion.commit();
                return resultado;
            } catch (RuntimeException ex) {
                try {
                    if (transaccion.isActive()) {
                        transaccion.rollback();
                    }
                } catch (RuntimeException errorRollback) {
                    ex.addSuppressed(errorRollback);
                }
                throw ex;
            }
        }
    }
}
