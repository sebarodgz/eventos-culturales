package com.municipio.eventos.util;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import org.postgresql.ds.PGSimpleDataSource;

import java.util.Map;

public final class JPAUtil {
    private static EntityManagerFactory fabrica;

    private JPAUtil() {
    }

    public static synchronized EntityManager getEntityManager() {
        if (fabrica == null) {
            fabrica = crearFabrica();
        }
        return fabrica.createEntityManager();
    }

    public static synchronized void cerrar() {
        if (fabrica != null) {
            try {
                fabrica.close();
            } finally {
                fabrica = null;
            }
        }
    }

    private static EntityManagerFactory crearFabrica() {
        String url = leerVariable("DB_URL");
        String usuario = leerVariable("DB_USER");
        String password = leerVariable("DB_PASSWORD");

        try {
            PGSimpleDataSource origenDatos = new PGSimpleDataSource();
            origenDatos.setUrl(url);
            origenDatos.setUser(usuario);
            origenDatos.setPassword(password);

            return Persistence.createEntityManagerFactory("eventosPU",
                    Map.of("jakarta.persistence.nonJtaDataSource", origenDatos));
        } catch (RuntimeException ex) {
            // El mensaje del proveedor puede contener datos de conexión.
            throw new IllegalStateException(
                    "No se pudo iniciar eventosPU. Verifique DB_URL, DB_USER, DB_PASSWORD y el servidor PostgreSQL.");
        }
    }

    private static String leerVariable(String nombre) {
        String valor = System.getenv(nombre);
        if (valor == null || valor.isBlank()) {
            throw new IllegalStateException("La variable de entorno " + nombre + " no está configurada o está vacía.");
        }
        return valor;
    }
}
