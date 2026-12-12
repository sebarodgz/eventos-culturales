package com.municipio.eventos.model.entity;

import java.util.Objects;

public class ProyeccionCine {
    private final Integer orden;
    private final Pelicula pelicula;

    public ProyeccionCine(Integer orden, Pelicula pelicula) {
        if (orden == null || orden <= 0) {
            throw new IllegalArgumentException("El orden de proyección debe ser mayor que cero");
        }
        this.orden = orden;
        this.pelicula = Objects.requireNonNull(pelicula, "La película es obligatoria");
    }

    public Integer getOrden() {
        return orden;
    }

    public Pelicula getPelicula() {
        return pelicula;
    }
}
