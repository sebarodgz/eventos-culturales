package com.municipio.eventos.model.entity;

public class ProyeccionCine {
    private final Integer orden;
    private final Pelicula pelicula;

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

    public Integer getOrden() {
        return orden;
    }

    public Pelicula getPelicula() {
        return pelicula;
    }
}
