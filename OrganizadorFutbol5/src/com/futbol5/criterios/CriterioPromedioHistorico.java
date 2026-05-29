package com.futbol5.criterios;

import com.futbol5.interfaces.ICriterioOrdenamiento;
import com.futbol5.model.Jugador;
import com.futbol5.model.Partido;
import java.util.List;

/**
 * Criterio que ordena por el promedio histórico del jugador,
 * considerando todos los partidos confirmados que haya jugado.
 * Un jugador que nunca jugó tiene 5.0 de promedio.
 */
public class CriterioPromedioHistorico implements ICriterioOrdenamiento {

    private final List<Partido> todosLosPartidos;

    public CriterioPromedioHistorico(List<Partido> todosLosPartidos) {
        this.todosLosPartidos = todosLosPartidos;
    }

    @Override
    public double calcularPuntaje(Jugador jugador) {
        return jugador.promedioHistorico(todosLosPartidos);
    }

    @Override
    public String getNombre() {
        return "Promedio histórico";
    }
}
