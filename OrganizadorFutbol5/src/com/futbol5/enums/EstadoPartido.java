package com.futbol5.enums;

/**
 * Estados posibles del ciclo de vida de un partido.
 * - EN_ARMADO: se está construyendo la lista de participantes.
 * - JUGADO: se jugó el partido pero aún no fue confirmado por el administrador.
 * - CONFIRMADO: el administrador confirmó los equipos y se pueden calificar jugadores.
 */
public enum EstadoPartido {
    EN_ARMADO,
    JUGADO,
    CONFIRMADO
}
