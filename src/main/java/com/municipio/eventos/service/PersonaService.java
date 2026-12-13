package com.municipio.eventos.service;

import com.municipio.eventos.model.entity.Persona;
import com.municipio.eventos.repository.PersonaRepository;
import com.municipio.eventos.util.JPAUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.PersistenceException;
import org.postgresql.util.PSQLException;
import org.postgresql.util.ServerErrorMessage;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.function.Function;

public class PersonaService {
    private static final String DNI_DUPLICADO = "Ya existe una persona con ese DNI";
    private static final String PERSONA_VINCULADA = "No se puede eliminar la persona porque está vinculada a eventos";

    public Persona crearPersona(String nombreCompleto, String dni, String telefono, String email) {
        Persona persona = new Persona(null, nombreCompleto, dni, telefono, email);
        try {
            return ejecutarEscritura(repositorio -> {
                if (repositorio.existePorDni(persona.getDni())) {
                    throw new IllegalArgumentException(DNI_DUPLICADO);
                }
                return repositorio.guardar(persona);
            });
        } catch (PersistenceException ex) {
            PSQLException error = buscarErrorPostgres(ex, "23505");
            if (error != null && correspondeAlDni(error.getServerErrorMessage())) {
                throw new IllegalArgumentException(DNI_DUPLICADO, ex);
            }
            throw ex;
        }
    }

    public Persona actualizarPersona(Long id, String nombreCompleto, String telefono, String email) {
        return ejecutarEscritura(repositorio -> {
            Persona persona = buscarPersonaObligatoria(repositorio, id);
            persona.setNombreCompleto(nombreCompleto);
            persona.setTelefono(telefono);
            persona.setEmail(email);
            return persona;
        });
    }

    public void eliminarPersona(Long id) {
        try {
            ejecutarEscritura(repositorio -> {
                Persona persona = buscarPersonaObligatoria(repositorio, id);
                if (repositorio.tieneParticipaciones(id)) {
                    throw new IllegalStateException(PERSONA_VINCULADA);
                }
                repositorio.eliminar(persona);
                return null;
            });
        } catch (PersistenceException ex) {
            if (buscarErrorPostgres(ex, "23503") != null) {
                throw new IllegalStateException("No se puede eliminar la persona porque otros registros la referencian", ex);
            }
            throw ex;
        }
    }

    public Optional<Persona> buscarPorId(Long id) {
        try (EntityManager entityManager = JPAUtil.getEntityManager()) {
            return new PersonaRepository(entityManager).buscarPorId(id);
        }
    }

    public Optional<Persona> buscarPorDni(String dni) {
        try (EntityManager entityManager = JPAUtil.getEntityManager()) {
            return new PersonaRepository(entityManager).buscarPorDni(dni);
        }
    }

    public List<Persona> listarTodas() {
        try (EntityManager entityManager = JPAUtil.getEntityManager()) {
            return new PersonaRepository(entityManager).listarTodos();
        }
    }

    private <T> T ejecutarEscritura(Function<PersonaRepository, T> operacion) {
        try (EntityManager entityManager = JPAUtil.getEntityManager()) {
            EntityTransaction transaccion = entityManager.getTransaction();
            try {
                transaccion.begin();
                T resultado = operacion.apply(new PersonaRepository(entityManager));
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

    private Persona buscarPersonaObligatoria(PersonaRepository repositorio, Long id) {
        return repositorio.buscarPorId(id)
                .orElseThrow(() -> new NoSuchElementException("No existe una persona con ID " + id));
    }

    private static PSQLException buscarErrorPostgres(Throwable error, String estadoSql) {
        for (Throwable causa = error; causa != null; causa = causa.getCause()) {
            if (causa instanceof PSQLException sql && estadoSql.equals(sql.getSQLState())) {
                return sql;
            }
        }
        return null;
    }

    private static boolean correspondeAlDni(ServerErrorMessage error) {
        return error != null && "personas".equals(error.getTable())
                && error.getDetail() != null && error.getDetail().contains("(dni)=(");
    }
}
