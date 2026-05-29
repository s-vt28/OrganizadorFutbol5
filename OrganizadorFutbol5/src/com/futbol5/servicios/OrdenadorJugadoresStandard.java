package com.futbol5.servicios;

import com.futbol5.interfaces.IOrdenadorJugadores;
import com.futbol5.model.Inscripcion;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Implementación de prueba del ordenador. Usa Collections.sort estándar.
 *
 * NOTA: la consigna del parcial pide NO desarrollar el algoritmo de
 * ordenamiento (sólo definir su interfaz). Esta clase existe sólo para
 * que la demo corra extremo a extremo.
 */
public class OrdenadorJugadoresStandard implements IOrdenadorJugadores {

    @Override
    public List<Inscripcion> ordenar(List<Inscripcion> inscripciones,
                                     Comparator<Inscripcion> comparator) {
        List<Inscripcion> copia = new ArrayList<>(inscripciones);
        copia.sort(comparator);
        return copia;
    }
}
