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
@Table(name = "personas")
@Access(AccessType.FIELD)
public class Persona {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "nombre_completo", nullable = false, columnDefinition = "text")
    private String nombreCompleto;
    @Column(nullable = false, unique = true, length = 8)
    private String dni;
    @Column(nullable = false, columnDefinition = "text")
    private String telefono;
    @Column(nullable = false, columnDefinition = "text")
    private String email;

    protected Persona() {
    }

    public Persona(Long id, String nombreCompleto, String dni, String telefono, String email) {
        this.id = id;
        this.nombreCompleto = validarNombreCompleto(nombreCompleto);
        this.dni = validarDni(dni);
        this.telefono = validarTelefono(telefono);
        this.email = validarEmail(email);
    }

    public Long getId() {
        return id;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        this.nombreCompleto = validarNombreCompleto(nombreCompleto);
    }

    private static String validarNombreCompleto(String nombreCompleto) {
        if (nombreCompleto == null
                || !nombreCompleto.matches("(?=.*\\p{L})(?:\\p{L}\\p{M}*|[ ’'-])+")) {
            throw new IllegalArgumentException(
                    "El nombre debe contener letras y solo admite espacios, guiones y apóstrofos como separadores");
        }
        return nombreCompleto;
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

    public void setTelefono(String telefono) {
        this.telefono = validarTelefono(telefono);
    }

    private static String validarTelefono(String telefono) {
        if (!telefonoValido(telefono)) {
            throw new IllegalArgumentException("El teléfono debe contener únicamente dígitos del 0 al 9");
        }
        return telefono;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = validarEmail(email);
    }

    private static String validarEmail(String email) {
        if (!emailValido(email)) {
            throw new IllegalArgumentException("El correo electrónico debe tener un formato válido");
        }
        return email;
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
