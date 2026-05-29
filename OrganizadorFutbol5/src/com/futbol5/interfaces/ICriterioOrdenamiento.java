package com.futbol5.interfaces;

import com.futbol5.model.Jugador;

/**
 * Strategy: criterio que define cuándo un jugador es "mejor" que otro.
 * Permite agregar nuevos criterios a futuro (OCP - Open/Closed Principle).
 *
 * Implementaciones provistas:
 * - CriterioPromedioHistorico: promedio de todos los partidos jugados
 * - CriterioUltimoPartido: promedio del último partido jugado
 */
public interface ICriterioOrdenamiento {

    /**
     * Calcula un puntaje numérico del jugador según este criterio.
     * A mayor puntaje, mejor jugador.
     *
     * @param jugador el jugador a evaluar
     * @return puntaje (escala 1 a 10)
     */
    double calcularPuntaje(Jugador jugador);

    /**
     * Nombre descriptivo del criterio (para logs / UI).
     */
    String getNombre();
}
