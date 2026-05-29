package com.futbol5.interfaces;

import com.futbol5.model.Equipo;
import com.futbol5.model.Inscripcion;
import java.util.List;

/**
 * Strategy: algoritmo que reparte una lista ordenada de jugadores en 2 equipos.
 * Permite agregar nuevos algoritmos a futuro (OCP).
 *
 * Implementaciones provistas:
 * - AlgoritmoParImpar: posiciones impares vs pares
 * - AlgoritmoAlternado: 1°,4°,5°,8°,9° vs 2°,3°,6°,7°,10°
 */
public interface IAlgoritmoArmado {

    /**
     * Reparte una lista ordenada (mejor a peor) en 2 equipos.
     *
     * @param inscripcionesOrdenadas inscripciones ya ordenadas de mejor a peor
     * @return arreglo de exactamente 2 equipos
     */
    Equipo[] armarEquipos(List<Inscripcion> inscripcionesOrdenadas);

    /**
     * Nombre descriptivo del algoritmo.
     */
    String getNombre();
}
