package com.futbol5.algoritmos;

import com.futbol5.interfaces.IAlgoritmoArmado;
import com.futbol5.model.Equipo;
import com.futbol5.model.Inscripcion;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Algoritmo "Alternado / Snake":
 * - Equipo A: 1°, 4°, 5°, 8°, 9°
 * - Equipo B: 2°, 3°, 6°, 7°, 10°
 *
 * Es una distribución más balanceada que par/impar para 10 jugadores,
 * ya que distribuye el "talento" en forma de serpiente.
 */
public class AlgoritmoAlternado implements IAlgoritmoArmado {

    // Posiciones (1-based) que van al Equipo A según la consigna
    private static final Set<Integer> POSICIONES_EQUIPO_A =
            new HashSet<>(Arrays.asList(1, 4, 5, 8, 9));

    @Override
    public Equipo[] armarEquipos(List<Inscripcion> inscripcionesOrdenadas) {
        Equipo equipoA = new Equipo("A");
        Equipo equipoB = new Equipo("B");

        for (int i = 0; i < inscripcionesOrdenadas.size(); i++) {
            int posicion = i + 1; // 1-based
            if (POSICIONES_EQUIPO_A.contains(posicion)) {
                equipoA.agregarJugador(inscripcionesOrdenadas.get(i).getJugador());
            } else {
                equipoB.agregarJugador(inscripcionesOrdenadas.get(i).getJugador());
            }
        }
        return new Equipo[]{equipoA, equipoB};
    }

    @Override
    public String getNombre() {
        return "Algoritmo Alternado (1,4,5,8,9 vs 2,3,6,7,10)";
    }
}
