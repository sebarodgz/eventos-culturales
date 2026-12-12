package com.municipio.eventos.model.entity;

public class Pelicula {
    private final String titulo;
    private final String director;
    private final Integer duracionMinutos;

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
