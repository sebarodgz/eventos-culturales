package com.municipio.eventos.service;

import com.municipio.eventos.model.entity.CicloCine;
import com.municipio.eventos.model.entity.Concierto;
import com.municipio.eventos.model.entity.Evento;
import com.municipio.eventos.model.entity.Exposicion;
import com.municipio.eventos.model.entity.Feria;
import com.municipio.eventos.model.entity.ParticipacionEvento;
import com.municipio.eventos.model.entity.Pelicula;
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
import java.time.YearMonth;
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

    public boolean eliminarParticipacion(Long eventoId, Long personaId, RolPersona rol) {
        return ejecutarEscritura(entityManager -> {
            Evento evento = buscarEventoParaEscritura(new EventoRepository(entityManager), eventoId);
            return evento.desasociarPersona(personaId, rol);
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

    public List<Evento> obtenerEventosPorMes(int anio, int mes) {
        LocalDateTime inicio = YearMonth.of(anio, mes).atDay(1).atStartOfDay();
        return listarEntreFechas(inicio, inicio.plusMonths(1));
    }

    public List<Persona> obtenerParticipantes(Long eventoId) {
        return consultarPersonas(eventoId, Evento::obtenerParticipantes);
    }

    public List<Persona> obtenerPersonasPorRol(Long eventoId, RolPersona rol) {
        return consultarPersonas(eventoId, evento -> evento.obtenerPersonasPorRol(rol));
    }

    public void agregarPelicula(Long eventoId, Pelicula pelicula, Integer orden) {
        ejecutarEscritura(entityManager -> {
            Evento evento = buscarEventoParaEscritura(new EventoRepository(entityManager), eventoId);
            CicloCine ciclo = exigirCicloCine(evento);
            Long peliculaId = pelicula == null ? null : pelicula.getId();

            if (peliculaId == null) {
                ciclo.agregarPelicula(pelicula, orden);
                entityManager.persist(pelicula);
            } else {
                Pelicula existente = entityManager.find(Pelicula.class, peliculaId);
                if (existente == null) {
                    throw new NoSuchElementException("No existe una película con ID " + peliculaId);
                }
                ciclo.agregarPelicula(existente, orden);
            }
            return null;
        });
    }

    public List<ProyeccionCine> obtenerCarteleraOrdenada(Long eventoId) {
        return consultarEvento(eventoId, evento -> {
            CicloCine ciclo = exigirCicloCine(evento);
            return cargarProyecciones(ciclo.obtenerCarteleraOrdenada());
        });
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

    private CicloCine exigirCicloCine(Evento evento) {
        if (evento instanceof CicloCine ciclo) {
            return ciclo;
        }
        throw new IllegalArgumentException("El evento con ID " + evento.getId() + " no es un ciclo de cine");
    }

    private <T> T consultarEvento(Long id, Function<Evento, T> consulta) {
        try (EntityManager entityManager = JPAUtil.getEntityManager()) {
            Evento evento = new EventoRepository(entityManager).buscarPorId(id)
                    .orElseThrow(() -> new NoSuchElementException("No existe un evento con ID " + id));
            return consulta.apply(evento);
        }
    }

    private List<Persona> consultarPersonas(Long eventoId, Function<Evento, List<Persona>> consulta) {
        return consultarEvento(eventoId, evento -> {
            List<Persona> personas = consulta.apply(evento);
            personas.forEach(Hibernate::initialize);
            return personas;
        });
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
            cargarProyecciones(ciclo.getProyecciones());
        }
        return evento;
    }

    private List<ProyeccionCine> cargarProyecciones(List<ProyeccionCine> proyecciones) {
        for (ProyeccionCine proyeccion : proyecciones) {
            Hibernate.initialize(proyeccion.getPelicula());
            Hibernate.initialize(proyeccion.getCicloCine());
        }
        return proyecciones;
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
