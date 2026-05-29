package com.futbol5.model;

import com.futbol5.enums.MotivoInfraccion;
import java.time.LocalDateTime;

/**
 * Infracción aplicada a un jugador.
 * Se asocia a un partido (cuando aplica) y a un motivo.
 */
public class Infraccion {

    private final Jugador jugador;
    private final Partido partido; // puede ser null si es sanción del admin sin partido
    private final MotivoInfraccion motivo;
    private final LocalDateTime fecha;

    public Infraccion(Jugador jugador, Partido partido, MotivoInfraccion motivo) {
        if (jugador == null || motivo == null) {
            throw new IllegalArgumentException("Jugador y motivo son obligatorios");
        }
        this.jugador = jugador;
        this.partido = partido;
        this.motivo = motivo;
        this.fecha = LocalDateTime.now();
    }

    public Jugador getJugador() {
        return jugador;
    }

    public Partido getPartido() {
        return partido;
    }

    public MotivoInfraccion getMotivo() {
        return motivo;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    @Override
    public String toString() {
        return String.format("Infracción a %s [%s] - %s",
                jugador.getNombre(), motivo, motivo.getDescripcion());
    }
}
