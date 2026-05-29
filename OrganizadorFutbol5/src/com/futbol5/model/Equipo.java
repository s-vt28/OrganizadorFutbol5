package com.futbol5.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Equipo armado por un algoritmo de armado a partir de las inscripciones del partido.
 * Un partido tiene 2 equipos. Cada equipo puede ser modificado manualmente
 * (intercambio de jugadores) por el administrador antes de la confirmación.
 */
public class Equipo {

    private final String nombre;
    private final List<Jugador> jugadores;

    public Equipo(String nombre) {
        this.nombre = nombre;
        this.jugadores = new ArrayList<>();
    }

    public void agregarJugador(Jugador jugador) {
        if (!jugadores.contains(jugador)) {
            jugadores.add(jugador);
        }
    }

    public void quitarJugador(Jugador jugador) {
        jugadores.remove(jugador);
    }

    public boolean contiene(Jugador jugador) {
        return jugadores.contains(jugador);
    }

    public String getNombre() {
        return nombre;
    }

    public List<Jugador> getJugadores() {
        return new ArrayList<>(jugadores);
    }

    public int tamanio() {
        return jugadores.size();
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("Equipo ").append(nombre).append(": ");
        for (int i = 0; i < jugadores.size(); i++) {
            sb.append(jugadores.get(i).getNombre());
            if (i < jugadores.size() - 1) sb.append(", ");
        }
        return sb.toString();
    }
}
