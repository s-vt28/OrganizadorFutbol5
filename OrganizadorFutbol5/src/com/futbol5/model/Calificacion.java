package com.futbol5.model;

/**
 * Calificación que un jugador realiza sobre otro jugador en un partido.
 * Contiene una nota numérica del 1 al 10 y un texto a modo de crítica.
 */
public class Calificacion {

    private final Jugador calificador;
    private final Jugador calificado;
    private final int nota;
    private final String critica;

    public Calificacion(Jugador calificador, Jugador calificado, int nota, String critica) {
        if (nota < 1 || nota > 10) {
            throw new IllegalArgumentException("La nota debe estar entre 1 y 10. Recibida: " + nota);
        }
        if (calificador == null || calificado == null) {
            throw new IllegalArgumentException("Calificador y calificado no pueden ser null");
        }
        this.calificador = calificador;
        this.calificado = calificado;
        this.nota = nota;
        this.critica = critica == null ? "" : critica;
    }

    public Jugador getCalificador() {
        return calificador;
    }

    public Jugador getCalificado() {
        return calificado;
    }

    public int getNota() {
        return nota;
    }

    public String getCritica() {
        return critica;
    }

    @Override
    public String toString() {
        return String.format("%s -> %s: %d/10 (%s)",
                calificador.getNombre(), calificado.getNombre(), nota, critica);
    }
}
