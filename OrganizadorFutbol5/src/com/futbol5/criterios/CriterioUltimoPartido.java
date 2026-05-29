package com.futbol5.criterios;

import com.futbol5.interfaces.ICriterioOrdenamiento;
import com.futbol5.model.Jugador;
import com.futbol5.model.Partido;
import java.util.List;

/**
 * Criterio que ordena por el promedio del último partido confirmado que jugó.
 * Un jugador que nunca jugó tiene 5.0.
 */
public class CriterioUltimoPartido implements ICriterioOrdenamiento {

    private final List<Partido> todosLosPartidos;

    public CriterioUltimoPartido(List<Partido> todosLosPartidos) {
        this.todosLosPartidos = todosLosPartidos;
    }

    @Override
    public double calcularPuntaje(Jugador jugador) {
        return jugador.promedioUltimoPartido(todosLosPartidos);
    }

    @Override
    public String getNombre() {
        return "Promedio del último partido";
    }
}
