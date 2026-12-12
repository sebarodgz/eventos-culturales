package com.municipio.eventos.model.entity;

public class Persona {
    private final Long id;
    private final String nombreCompleto;
    private final String dni;
    private final String telefono;
    private final String email;

    public Persona(Long id, String nombreCompleto, String dni, String telefono, String email) {
        this.id = id;
        this.nombreCompleto = nombreCompleto;
        this.dni = dni;
        this.telefono = telefono;
        this.email = email;
    }

    public Long getId() {
        return id;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public String getDni() {
        return dni;
    }

    public String getTelefono() {
        return telefono;
    }

    public String getEmail() {
        return email;
    }

    public Boolean validarContacto() {
        return telefono != null && !telefono.isBlank()
                && email != null && email.matches("[^@\\s]+@[^@\\s.]+(\\.[^@\\s.]+)+");
    }
}
