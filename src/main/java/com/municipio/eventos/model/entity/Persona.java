package com.municipio.eventos.model.entity;

public class Persona {
    private final Long id;
    private String nombreCompleto;
    private final String dni;
    private String telefono;
    private String email;

    public Persona(Long id, String nombreCompleto, String dni, String telefono, String email) {
        this.id = id;
        setNombreCompleto(nombreCompleto);
        this.dni = validarDni(dni);
        setTelefono(telefono);
        setEmail(email);
    }

    public Long getId() {
        return id;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public final void setNombreCompleto(String nombreCompleto) {
        if (nombreCompleto == null
                || !nombreCompleto.matches("(?=.*\\p{L})(?:\\p{L}\\p{M}*|[ ’'-])+")) {
            throw new IllegalArgumentException(
                    "El nombre debe contener letras y solo admite espacios, guiones y apóstrofos como separadores");
        }
        this.nombreCompleto = nombreCompleto;
    }

    public String getDni() {
        return dni;
    }

    private static String validarDni(String dni) {
        String dniNormalizado = dni == null ? "" : dni.strip();
        if (!dniNormalizado.matches("[0-9]{1,8}")) {
            throw new IllegalArgumentException("El DNI debe contener entre 1 y 8 dígitos del 0 al 9");
        }
        return dniNormalizado;
    }

    public String getTelefono() {
        return telefono;
    }

    public final void setTelefono(String telefono) {
        if (!telefonoValido(telefono)) {
            throw new IllegalArgumentException("El teléfono debe contener únicamente dígitos del 0 al 9");
        }
        this.telefono = telefono;
    }

    public String getEmail() {
        return email;
    }

    public final void setEmail(String email) {
        if (!emailValido(email)) {
            throw new IllegalArgumentException("El correo electrónico debe tener un formato válido");
        }
        this.email = email;
    }

    public Boolean validarContacto() {
        return telefonoValido(telefono) && emailValido(email);
    }

    private static boolean telefonoValido(String telefono) {
        return telefono != null && telefono.matches("[0-9]+");
    }

    private static boolean emailValido(String email) {
        String parteLocal = "[\\p{L}0-9!#$%&'*+/=?^_\\x60{|}~-]+";
        String etiquetaDominio = "[\\p{L}0-9](?:[\\p{L}0-9-]*[\\p{L}0-9])?";
        return email != null && email.matches(parteLocal + "(?:\\." + parteLocal + ")*@"
                + etiquetaDominio + "(?:\\." + etiquetaDominio + ")+");
    }
}
