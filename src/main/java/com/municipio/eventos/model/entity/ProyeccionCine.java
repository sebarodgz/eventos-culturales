package com.municipio.eventos.model.entity;

import jakarta.persistence.Access;
import jakarta.persistence.AccessType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "proyecciones_cine", uniqueConstraints =
    @UniqueConstraint(name = "uk_proyeccion_ciclo_orden", columnNames = {"ciclo_cine_id", "orden"}))
@Access(AccessType.FIELD)
public class ProyeccionCine {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "orden", nullable = false)
    private Integer orden;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pelicula_id", nullable = false)
    private Pelicula pelicula;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ciclo_cine_id", nullable = false)
    private CicloCine cicloCine;

    protected ProyeccionCine() {
    }

    /**
     * Crea una proyección sin asociar. Para persistirla, usar CicloCine.agregarPelicula.
     */
    public ProyeccionCine(Integer orden, Pelicula pelicula) {
        if (orden == null || orden <= 0) {
            throw new IllegalArgumentException("El orden de proyección debe ser mayor que cero");
        }
        this.orden = orden;
        if (pelicula == null) {
            throw new IllegalArgumentException("La película es obligatoria");
        }
        this.pelicula = pelicula;
    }

    ProyeccionCine(CicloCine cicloCine, Integer orden, Pelicula pelicula) {
        this(orden, pelicula);
        if (cicloCine == null) {
            throw new IllegalArgumentException("El ciclo de cine es obligatorio");
        }
        this.cicloCine = cicloCine;
    }

    public Long getId() {
        return id;
    }

    public Integer getOrden() {
        return orden;
    }

    public Pelicula getPelicula() {
        return pelicula;
    }

    public CicloCine getCicloCine() {
        return cicloCine;
    }
}
