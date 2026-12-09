package com.pirry.api.exception;

/** Se lanza cuando la operación choca con el estado actual de los datos (duplicados, registros relacionados). HTTP 409. */
public class ConflictException extends RuntimeException {
    public ConflictException(String message) {
        super(message);
    }
}
