package com.futbol5.enums;

/**
 * Motivos por los cuales se puede aplicar una infracción a un jugador.
 */
public enum MotivoInfraccion {
    AUSENCIA("El jugador faltó al partido"),
    BAJA_SIN_SUPLENTE("El jugador se dio de baja sin indicar suplente"),
    SANCION_ADMIN("Sanción aplicada por el administrador");

    private final String descripcion;

    MotivoInfraccion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getDescripcion() {
        return descripcion;
    }
}
