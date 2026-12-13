package com.municipio.eventos.repository;

import com.municipio.eventos.model.entity.Evento;
import com.municipio.eventos.model.enums.EstadoEvento;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public class EventoRepository {
    private final EntityManager entityManager;

    public EventoRepository(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    public Evento guardar(Evento evento) {
        entityManager.persist(evento);
        return evento;
    }

    public Evento actualizar(Evento evento) {
        return entityManager.merge(evento);
    }

    public void eliminar(Evento evento) {
        if (evento.getId() == null) {
            return;
        }

        buscarPorId(evento.getId()).ifPresent(entityManager::remove);
    }

    public Optional<Evento> buscarPorId(Long id) {
        return Optional.ofNullable(entityManager.find(Evento.class, id));
    }

    public Optional<Evento> buscarPorIdConBloqueo(Long id) {
        // Bloqueamos la fila base antes de cargar el subtipo y su estado.
        List<Long> ids = entityManager.createQuery("SELECT e.id FROM Evento e WHERE e.id = :id", Long.class)
                .setParameter("id", id)
                .setLockMode(LockModeType.PESSIMISTIC_WRITE)
                .getResultList();
        return ids.isEmpty() ? Optional.empty() : buscarPorId(id);
    }

    public List<Evento> listarTodos() {
        return entityManager.createQuery("SELECT e FROM Evento e ORDER BY e.fechaInicio", Evento.class)
                .getResultList();
    }

    public List<Evento> listarPorEstado(EstadoEvento estado) {
        return entityManager.createQuery("""
                SELECT e FROM Evento e
                WHERE e.estado = :estado
                ORDER BY e.fechaInicio
                """, Evento.class)
                .setParameter("estado", estado)
                .getResultList();
    }

    public List<Evento> listarEntreFechas(LocalDateTime inicio, LocalDateTime fin) {
        return entityManager.createQuery("""
                SELECT e FROM Evento e
                WHERE e.fechaInicio >= :inicio AND e.fechaInicio < :fin
                ORDER BY e.fechaInicio
                """, Evento.class)
                .setParameter("inicio", inicio)
                .setParameter("fin", fin)
                .getResultList();
    }
}
