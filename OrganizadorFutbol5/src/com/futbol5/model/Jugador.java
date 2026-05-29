package com.futbol5.model;

import com.futbol5.enums.FormaParticipacion;
import com.futbol5.enums.ModoSuscripcion;
import java.util.ArrayList;
import java.util.List;

/**
 * Representa a un jugador del sistema.
 *
 * Decisiones de diseño:
 * - El jugador conoce su modo de suscripción (FRECUENTE/OCASIONAL) y, cuando es
 *   FRECUENTE, su forma preferida (ESTANDAR/SOLIDARIO).
 * - El jugador NO mantiene la lista de partidos: la dirección de la relación va
 *   desde Partido -> Inscripcion -> Jugador. Esto evita acoplamiento bidireccional.
 * - Las infracciones se modelan como una lista interna (un jugador puede consultar
 *   sus infracciones recientes para determinar si está penalizado).
 */
public class Jugador {

    private final String nombre;
    private final String email;
    private ModoSuscripcion modoSuscripcion;
    private FormaParticipacion formaPreferida; // sólo aplica si es FRECUENTE
    private final List<Infraccion> infracciones;

    public Jugador(String nombre, String email, ModoSuscripcion modoSuscripcion) {
        this(nombre, email, modoSuscripcion, FormaParticipacion.ESTANDAR);
    }

    public Jugador(String nombre, String email, ModoSuscripcion modoSuscripcion,
                   FormaParticipacion formaPreferida) {
        this.nombre = nombre;
        this.email = email;
        this.modoSuscripcion = modoSuscripcion;
        this.formaPreferida = formaPreferida;
        this.infracciones = new ArrayList<>();
    }

    /**
     * Determina si el jugador está penalizado.
     * Regla: 2 o más infracciones en los últimos 10 partidos.
     *
     * @param ultimos10Partidos los últimos 10 partidos del sistema (no del jugador)
     * @return true si está penalizado
     */
    public boolean estaPenalizado(List<Partido> ultimos10Partidos) {
        long cantidad = infracciones.stream()
                .filter(i -> i.getPartido() != null && ultimos10Partidos.contains(i.getPartido()))
                .count();
        return cantidad >= 2;
    }

    /**
     * Agrega una infracción a este jugador.
     */
    public void agregarInfraccion(Infraccion infraccion) {
        infracciones.add(infraccion);
    }

    /**
     * Permite al administrador quitar una infracción.
     */
    public void quitarInfraccion(Infraccion infraccion) {
        infracciones.remove(infraccion);
    }

    /**
     * Calcula el promedio de las calificaciones del jugador en un partido específico.
     * Si no fue calificado en ese partido, devuelve 5 (valor por defecto).
     */
    public double promedioEnPartido(Partido partido) {
        List<Calificacion> calificaciones = partido.getCalificacionesDe(this);
        if (calificaciones.isEmpty()) {
            return 5.0;
        }
        return calificaciones.stream()
                .mapToInt(Calificacion::getNota)
                .average()
                .orElse(5.0);
    }

    /**
     * Calcula el promedio histórico del jugador considerando todos los partidos
     * confirmados en los que participó.
     *
     * @param todosLosPartidos partidos del sistema
     * @return promedio (5.0 si nunca jugó)
     */
    public double promedioHistorico(List<Partido> todosLosPartidos) {
        List<Double> promediosPorPartido = new ArrayList<>();
        for (Partido partido : todosLosPartidos) {
            if (partido.fueConfirmado() && partido.jugadorParticipo(this)) {
                promediosPorPartido.add(promedioEnPartido(partido));
            }
        }
        if (promediosPorPartido.isEmpty()) {
            return 5.0;
        }
        return promediosPorPartido.stream()
                .mapToDouble(Double::doubleValue)
                .average()
                .orElse(5.0);
    }

    /**
     * Calcula el promedio del último partido confirmado en que jugó.
     * Devuelve 5.0 si nunca jugó.
     */
    public double promedioUltimoPartido(List<Partido> todosLosPartidos) {
        Partido ultimo = null;
        for (Partido partido : todosLosPartidos) {
            if (partido.fueConfirmado() && partido.jugadorParticipo(this)) {
                if (ultimo == null || partido.getFecha().isAfter(ultimo.getFecha())) {
                    ultimo = partido;
                }
            }
        }
        if (ultimo == null) {
            return 5.0;
        }
        return promedioEnPartido(ultimo);
    }

    // ===== Getters / Setters =====

    public String getNombre() {
        return nombre;
    }

    public String getEmail() {
        return email;
    }

    public ModoSuscripcion getModoSuscripcion() {
        return modoSuscripcion;
    }

    public void setModoSuscripcion(ModoSuscripcion modoSuscripcion) {
        this.modoSuscripcion = modoSuscripcion;
    }

    public FormaParticipacion getFormaPreferida() {
        return formaPreferida;
    }

    public void setFormaPreferida(FormaParticipacion formaPreferida) {
        this.formaPreferida = formaPreferida;
    }

    public List<Infraccion> getInfracciones() {
        return new ArrayList<>(infracciones);
    }

    @Override
    public String toString() {
        return nombre + " (" + modoSuscripcion + ")";
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof Jugador)) return false;
        Jugador other = (Jugador) obj;
        return this.email != null && this.email.equals(other.email);
    }

    @Override
    public int hashCode() {
        return email == null ? 0 : email.hashCode();
    }
}
