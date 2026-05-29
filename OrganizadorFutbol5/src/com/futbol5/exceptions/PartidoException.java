package com.futbol5.exceptions;

/**
 * Excepción base para errores del dominio del organizador de partidos.
 */
public class PartidoException extends RuntimeException {
    public PartidoException(String mensaje) {
        super(mensaje);
    }
}
