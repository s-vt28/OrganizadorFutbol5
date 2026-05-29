package com.futbol5.interfaces;

import com.futbol5.model.Inscripcion;
import java.util.Comparator;
import java.util.List;

/**
 * Interfaz del componente encargado de ordenar la lista de jugadores
 * inscriptos a un partido, de mejor a peor según un Comparator dado.
 * La implementación NO debe ser desarrollada (consigna explícita).
 */
public interface IOrdenadorJugadores {

    /**
     * Devuelve una nueva lista con las inscripciones ordenadas de mejor a peor
     * según el comparator pasado por parámetro.
     *
     * @param inscripciones lista a ordenar
     * @param comparator criterio de ordenamiento
     * @return lista ordenada (nueva instancia, no modifica la original)
     */
    List<Inscripcion> ordenar(List<Inscripcion> inscripciones, Comparator<Inscripcion> comparator);
}
