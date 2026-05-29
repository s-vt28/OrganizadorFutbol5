package com.futbol5.model;

import com.futbol5.enums.FormaParticipacion;
import java.time.LocalDateTime;

/**
 * Asocia un Jugador con un Partido, registrando:
 *  - su forma de participación en ese partido (ESTANDAR / SOLIDARIO),
 *  - el momento en que se inscribió (para determinar el primer solidario en desplazar),
 *  - si finalmente estuvo ausente.
 *
 * Decisión de diseño: se modela como clase de asociación (no como atributo en Jugador
 * ni en Partido) porque concentra el estado específico de "jugador X en partido Y"
 * sin polucionar a ninguna de las dos clases.
 */
public class Inscripcion {

    private final Jugador jugador;
    private FormaParticipacion forma;
    private final LocalDateTime momentoInscripcion;
    private boolean ausente;

    public Inscripcion(Jugador jugador, FormaParticipacion forma) {
        if (jugador == null || forma == null) {
            throw new IllegalArgumentException("Jugador y forma son obligatorios");
        }
        this.jugador = jugador;
        this.forma = forma;
        this.momentoInscripcion = LocalDateTime.now();
        this.ausente = false;
    }

    public Jugador getJugador() {
        return jugador;
    }

    public FormaParticipacion getForma() {
        return forma;
    }

    public void setForma(FormaParticipacion forma) {
        this.forma = forma;
    }

    public LocalDateTime getMomentoInscripcion() {
        return momentoInscripcion;
    }

    public boolean isAusente() {
        return ausente;
    }

    public void marcarAusente() {
        this.ausente = true;
    }

    public boolean esSolidario() {
        return forma == FormaParticipacion.SOLIDARIO;
    }

    public boolean esEstandar() {
        return forma == FormaParticipacion.ESTANDAR;
    }

    @Override
    public String toString() {
        return jugador.getNombre() + " [" + forma + "]" + (ausente ? " (AUSENTE)" : "");
    }
}
