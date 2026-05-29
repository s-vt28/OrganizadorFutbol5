package com.futbol5.algoritmos;

import com.futbol5.interfaces.IAlgoritmoArmado;
import com.futbol5.model.Equipo;
import com.futbol5.model.Inscripcion;
import java.util.List;

/**
 * Algoritmo "Par/Impar":
 * - Equipo A: jugadores en posiciones impares (1°, 3°, 5°, 7°, 9°)
 * - Equipo B: jugadores en posiciones pares  (2°, 4°, 6°, 8°, 10°)
 *
 * Asume que la lista llega ordenada de mejor a peor.
 */
public class AlgoritmoParImpar implements IAlgoritmoArmado {

    @Override
    public Equipo[] armarEquipos(List<Inscripcion> inscripcionesOrdenadas) {
        Equipo equipoA = new Equipo("A");
        Equipo equipoB = new Equipo("B");

        for (int i = 0; i < inscripcionesOrdenadas.size(); i++) {
            // i es 0-based, así que i % 2 == 0 representa las posiciones 1°, 3°, 5°...
            if (i % 2 == 0) {
                equipoA.agregarJugador(inscripcionesOrdenadas.get(i).getJugador());
            } else {
                equipoB.agregarJugador(inscripcionesOrdenadas.get(i).getJugador());
            }
        }
        return new Equipo[]{equipoA, equipoB};
    }

    @Override
    public String getNombre() {
        return "Algoritmo Par/Impar";
    }
}
