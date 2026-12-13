package com.municipio.eventos.repository;

import com.municipio.eventos.model.entity.Persona;
import jakarta.persistence.EntityManager;

import java.util.List;
import java.util.Optional;

public class PersonaRepository {
    private final EntityManager entityManager;

    public PersonaRepository(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    public Persona guardar(Persona persona) {
        entityManager.persist(persona);
        return persona;
    }

    public Persona actualizar(Persona persona) {
        return entityManager.merge(persona);
    }

    public void eliminar(Persona persona) {
        if (persona.getId() == null) {
            return;
        }

        buscarPorId(persona.getId()).ifPresent(entityManager::remove);
    }

    public Optional<Persona> buscarPorId(Long id) {
        return Optional.ofNullable(entityManager.find(Persona.class, id));
    }

    public Optional<Persona> buscarPorDni(String dni) {
        if (dni == null) {
            return Optional.empty();
        }

        return entityManager.createQuery("SELECT p FROM Persona p WHERE p.dni = :dni", Persona.class)
                .setParameter("dni", dni.strip())
                .getResultList()
                .stream()
                .findFirst();
    }

    public List<Persona> listarTodos() {
        return entityManager.createQuery("SELECT p FROM Persona p", Persona.class)
                .getResultList();
    }

    public boolean existePorDni(String dni) {
        return buscarPorDni(dni).isPresent();
    }

    public boolean tieneParticipaciones(Long personaId) {
        return !entityManager.createQuery("""
                SELECT p.id FROM ParticipacionEvento p WHERE p.persona.id = :personaId
                """, Long.class)
                .setParameter("personaId", personaId)
                .setMaxResults(1)
                .getResultList()
                .isEmpty();
    }
}
