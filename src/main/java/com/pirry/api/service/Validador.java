package com.pirry.api.service;

import com.pirry.api.exception.BadRequestException;

import java.util.Locale;

/** Validaciones reutilizables por todos los servicios. */
public final class Validador {

    public static final int MAX_SIZE = 100;

    private Validador() {
    }

    public static void paginacion(int page, int size) {
        if (page < 0) {
            throw new BadRequestException("El número de página no puede ser menor a 0.");
        }
        if (size <= 0 || size > MAX_SIZE) {
            throw new BadRequestException("El tamaño de página debe estar entre 1 y " + MAX_SIZE + ".");
        }
    }

    public static void id(int id, String entidad) {
        if (id <= 0) {
            throw new BadRequestException("El ID de " + entidad + " debe ser un entero positivo mayor a 0.");
        }
    }

    public static String textoObligatorio(String valor, String campo, int max) {
        if (valor == null || valor.trim().isEmpty()) {
            throw new BadRequestException("El campo \u0027" + campo + "\u0027 es obligatorio.");
        }
        String limpio = valor.trim();
        if (limpio.length() > max) {
            throw new BadRequestException("El campo \u0027" + campo + "\u0027 no puede superar " + max + " caracteres.");
        }
        return limpio;
    }

    public static String textoOpcional(String valor, String campo, int max) {
        if (valor == null || valor.trim().isEmpty()) {
            return null;
        }
        String limpio = valor.trim();
        if (limpio.length() > max) {
            throw new BadRequestException("El campo \u0027" + campo + "\u0027 no puede superar " + max + " caracteres.");
        }
        return limpio;
    }

    /** Estado de un registro: solo "activo" o "inactivo". Si viene vacío se asume "activo". */
    public static String estado(String valor) {
        if (valor == null || valor.trim().isEmpty()) {
            return "activo";
        }
        return estadoFiltro(valor);
    }

    /** Igual que estado(), pero si viene vacío devuelve null (sin filtro). */
    public static String estadoFiltro(String valor) {
        if (valor == null || valor.trim().isEmpty()) {
            return null;
        }
        String e = valor.trim().toLowerCase(Locale.ROOT);
        if (!e.equals("activo") && !e.equals("inactivo")) {
            throw new BadRequestException("El estado debe ser \u0027activo\u0027 o \u0027inactivo\u0027.");
        }
        return e;
    }
}
