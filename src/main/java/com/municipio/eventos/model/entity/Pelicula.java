package com.municipio.eventos.model.entity;

import jakarta.persistence.Access;
import jakarta.persistence.AccessType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "peliculas")
@Access(AccessType.FIELD)
public class Pelicula {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, columnDefinition = "text")
    private String titulo;
    @Column(nullable = false, columnDefinition = "text")
    private String director;
    @Column(name = "duracion_minutos", nullable = false)
    private Integer duracionMinutos;

    protected Pelicula() {
    }

    public Pelicula(String titulo, String director, Integer duracionMinutos) {
        if (titulo == null || titulo.isBlank()) {
            throw new IllegalArgumentException("El título de la película es obligatorio");
        }
        if (director == null || director.isBlank()) {
            throw new IllegalArgumentException("El director de la película es obligatorio");
        }
        if (duracionMinutos == null || duracionMinutos <= 0) {
            throw new IllegalArgumentException("La duración de la película debe ser mayor que cero");
        }
        this.titulo = titulo;
        this.director = director;
        this.duracionMinutos = duracionMinutos;
    }

    public Long getId() {
        return id;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getDirector() {
        return director;
    }

    public Integer getDuracionMinutos() {
        return duracionMinutos;
    }
}
