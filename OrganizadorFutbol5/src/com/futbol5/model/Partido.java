package com.futbol5.model;

import com.futbol5.enums.EstadoPartido;
import com.futbol5.enums.FormaParticipacion;
import com.futbol5.enums.MotivoInfraccion;
import com.futbol5.exceptions.JugadorPenalizadoException;
import com.futbol5.exceptions.ListaCompletaException;
import com.futbol5.exceptions.PartidoConfirmadoException;
import com.futbol5.exceptions.PartidoException;
import com.futbol5.interfaces.IAlgoritmoArmado;
import com.futbol5.interfaces.ICriterioOrdenamiento;
import com.futbol5.interfaces.INotificador;
import com.futbol5.interfaces.IOrdenadorJugadores;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Representa un partido de fútbol 5.
 *
 * Responsabilidades principales:
 *  - Mantener la lista de inscripciones (jugadores anotados al partido).
 *  - Aplicar reglas de validación según el estado del partido.
 *  - Gestionar la regla del "desplazamiento del solidario" cuando hay 10 jugadores
 *    pero alguno está como SOLIDARIO.
 *  - Coordinar el armado tentativo de equipos delegando en los Strategy.
 *  - Almacenar las calificaciones de los jugadores luego de jugado.
 *
 * Decisiones de diseño:
 *  - Notificaciones por dependencia inyectada (INotificador). Esto cumple DIP.
 *  - Algoritmo de armado y criterio de orden son Strategy.
 *  - La validación "no más de 10 ESTANDAR" se aplica al agregar.
 *  - La lista mantiene el orden temporal de inscripción.
 */
public class Partido {

    public static final int CUPO_MAXIMO_ESTANDAR = 10;

    private final LocalDateTime fecha;
    private final List<Inscripcion> inscripciones;
    private EstadoPartido estado;

    private Equipo equipoA;
    private Equipo equipoB;

    private final List<Calificacion> calificaciones;
    private final INotificador notificador;

    public Partido(LocalDateTime fecha, INotificador notificador) {
        if (notificador == null) {
            throw new IllegalArgumentException("Notificador es obligatorio (inyección de dependencia)");
        }
        this.fecha = fecha;
        this.inscripciones = new ArrayList<>();
        this.estado = EstadoPartido.EN_ARMADO;
        this.calificaciones = new ArrayList<>();
        this.notificador = notificador;
    }

    // =====================================================================
    // ALTA Y BAJA DE JUGADORES
    // =====================================================================

    /**
     * Agrega un jugador al partido en la forma indicada.
     *
     * Si el partido ya está confirmado, no se permite.
     * Si el jugador está penalizado, sólo puede ser SOLIDARIO.
     * Si la lista está completa con 10 ESTANDAR, se rechaza.
     * Si la lista tiene 10 pero alguno es SOLIDARIO, se desplaza al primer solidario.
     *
     * @param jugador jugador a inscribir
     * @param forma forma de participación deseada
     * @param ultimos10Partidos para evaluar penalización
     * @param todosLosJugadores para notificación a la comunidad
     */
    public void agregarJugador(Jugador jugador, FormaParticipacion forma,
                               List<Partido> ultimos10Partidos,
                               List<Jugador> todosLosJugadores) {
        validarNoConfirmado();

        // ¿ya está en la lista?
        if (estaInscripto(jugador)) {
            throw new PartidoException("El jugador " + jugador.getNombre() + " ya está inscripto");
        }

        // Penalizado fuerza forma SOLIDARIO
        if (jugador.estaPenalizado(ultimos10Partidos) && forma != FormaParticipacion.SOLIDARIO) {
            throw new JugadorPenalizadoException(
                "El jugador " + jugador.getNombre()
                        + " está penalizado: sólo puede agregarse en forma SOLIDARIA");
        }

        boolean estabaCompletoAntes = listaEstaCompleta();

        if (estabaCompletoAntes) {
            // Sólo se puede agregar si hay un solidario para desplazar y el nuevo no es solidario
            if (forma == FormaParticipacion.SOLIDARIO) {
                throw new ListaCompletaException(
                    "La lista está completa y el nuevo jugador es SOLIDARIO: no puede desplazar");
            }
            Inscripcion solidarioADesplazar = primerSolidario();
            if (solidarioADesplazar == null) {
                throw new ListaCompletaException(
                    "La lista tiene 10 jugadores ESTANDAR. No es posible agregar más jugadores");
            }
            // Se desplaza al primer solidario
            inscripciones.remove(solidarioADesplazar);
            notificador.notificar(todosLosJugadores,
                    "Jugador desplazado",
                    "El jugador " + solidarioADesplazar.getJugador().getNombre()
                            + " (solidario) fue desplazado por " + jugador.getNombre());
        }

        Inscripcion nuevaInscripcion = new Inscripcion(jugador, forma);
        inscripciones.add(nuevaInscripcion);

        boolean estaCompletoAhora = listaEstaCompleta();
        if (!estabaCompletoAntes && estaCompletoAhora) {
            notificador.notificar(todosLosJugadores,
                    "Lista completa",
                    "La lista del partido se completó: ya no hay más cupos estándar.");
        }
    }

    /**
     * Un jugador se da de baja indicando un suplente.
     * Si suplente es null, se considera baja sin suplente -> infracción.
     */
    public void bajarJugador(Jugador jugador, Jugador suplente,
                             List<Partido> ultimos10Partidos,
                             List<Jugador> todosLosJugadores) {
        validarNoConfirmado();

        Inscripcion inscripcion = buscarInscripcion(jugador);
        if (inscripcion == null) {
            throw new PartidoException("El jugador " + jugador.getNombre() + " no está inscripto");
        }

        boolean estabaCompletoAntes = listaEstaCompleta();
        inscripciones.remove(inscripcion);

        if (suplente == null) {
            // Genera infracción
            Infraccion inf = new Infraccion(jugador, this, MotivoInfraccion.BAJA_SIN_SUPLENTE);
            jugador.agregarInfraccion(inf);
            verificarFormaPorInfraccion(jugador, ultimos10Partidos);

            notificador.notificar(todosLosJugadores,
                    "Baja sin suplente",
                    "El jugador " + jugador.getNombre()
                            + " se dio de baja sin indicar suplente.");
        } else {
            if (estaInscripto(suplente)) {
                // restituir la inscripción original para mantener consistencia
                inscripciones.add(inscripcion);
                throw new PartidoException(
                        "El suplente " + suplente.getNombre() + " ya está inscripto");
            }
            // Inscribir al suplente con forma ESTANDAR por defecto, validando penalización
            FormaParticipacion formaSuplente = suplente.estaPenalizado(ultimos10Partidos)
                    ? FormaParticipacion.SOLIDARIO
                    : FormaParticipacion.ESTANDAR;
            inscripciones.add(new Inscripcion(suplente, formaSuplente));

            notificador.notificar(todosLosJugadores,
                    "Baja con suplente",
                    "El jugador " + jugador.getNombre()
                            + " se dio de baja. Lo reemplaza " + suplente.getNombre() + ".");
        }

        boolean estaCompletoAhora = listaEstaCompleta();
        if (estabaCompletoAntes && !estaCompletoAhora) {
            notificador.notificar(todosLosJugadores,
                    "Cupo disponible",
                    "Se liberó un cupo: la lista vuelve a aceptar jugadores.");
        }
    }

    /**
     * El administrador registra que un jugador faltó al partido.
     * Genera infracción.
     */
    public void registrarAusencia(Jugador jugador, List<Partido> ultimos10Partidos) {
        validarNoConfirmado();
        Inscripcion inscripcion = buscarInscripcion(jugador);
        if (inscripcion == null) {
            throw new PartidoException("El jugador " + jugador.getNombre() + " no está inscripto");
        }
        inscripcion.marcarAusente();
        Infraccion inf = new Infraccion(jugador, this, MotivoInfraccion.AUSENCIA);
        jugador.agregarInfraccion(inf);
        verificarFormaPorInfraccion(jugador, ultimos10Partidos);
    }

    /**
     * Mueve un jugador de un equipo a otro de forma manual (sólo después de armar equipos).
     */
    public void moverJugadorDeEquipo(Jugador jugador) {
        validarNoConfirmado();
        if (equipoA == null || equipoB == null) {
            throw new PartidoException("Los equipos aún no fueron generados");
        }
        if (equipoA.contiene(jugador)) {
            equipoA.quitarJugador(jugador);
            equipoB.agregarJugador(jugador);
        } else if (equipoB.contiene(jugador)) {
            equipoB.quitarJugador(jugador);
            equipoA.agregarJugador(jugador);
        } else {
            throw new PartidoException(
                    "El jugador " + jugador.getNombre() + " no pertenece a ningún equipo");
        }
    }

    // =====================================================================
    // ARMADO DE EQUIPOS
    // =====================================================================

    /**
     * Genera los equipos tentativos usando el algoritmo y criterio dados.
     * Delega el ordenamiento en IOrdenadorJugadores (no se implementa aquí).
     */
    public void generarEquipos(IAlgoritmoArmado algoritmo,
                               ICriterioOrdenamiento criterio,
                               IOrdenadorJugadores ordenador,
                               List<Partido> todosLosPartidos) {
        if (estado == EstadoPartido.CONFIRMADO) {
            throw new PartidoConfirmadoException(
                    "El partido ya fue confirmado: no se pueden modificar equipos");
        }

        Comparator<Inscripcion> comparator = (a, b) ->
                Double.compare(
                        criterio.calcularPuntaje(b.getJugador()),
                        criterio.calcularPuntaje(a.getJugador())
                );

        List<Inscripcion> ordenadas = ordenador.ordenar(new ArrayList<>(inscripciones), comparator);
        Equipo[] equipos = algoritmo.armarEquipos(ordenadas);
        if (equipos == null || equipos.length != 2) {
            throw new PartidoException("El algoritmo debe retornar exactamente 2 equipos");
        }
        this.equipoA = equipos[0];
        this.equipoB = equipos[1];
    }

    // =====================================================================
    // CICLO DE VIDA
    // =====================================================================

    /**
     * Marca el partido como JUGADO. Sólo se puede pasar a CONFIRMADO si fue JUGADO antes.
     */
    public void marcarComoJugado() {
        if (estado != EstadoPartido.EN_ARMADO) {
            throw new PartidoException("Sólo se puede marcar como JUGADO un partido EN_ARMADO");
        }
        this.estado = EstadoPartido.JUGADO;
    }

    /**
     * Confirma el partido. Requiere equipos cargados y estado JUGADO.
     * Habilita la posibilidad de calificar a los jugadores.
     */
    public void confirmar() {
        if (equipoA == null || equipoB == null) {
            throw new PartidoException("No se puede confirmar: faltan equipos");
        }
        if (estado != EstadoPartido.JUGADO) {
            throw new PartidoException(
                    "Sólo se puede confirmar un partido jugado. Estado actual: " + estado);
        }
        this.estado = EstadoPartido.CONFIRMADO;
    }

    /**
     * Agrega una calificación. Sólo se puede luego de confirmado y entre jugadores que
     * efectivamente participaron.
     */
    public void agregarCalificacion(Calificacion calificacion) {
        if (estado != EstadoPartido.CONFIRMADO) {
            throw new PartidoException(
                    "Sólo se pueden calificar partidos confirmados");
        }
        if (!jugadorParticipo(calificacion.getCalificador())) {
            throw new PartidoException(
                    "El calificador no participó en el partido");
        }
        if (!jugadorParticipo(calificacion.getCalificado())) {
            throw new PartidoException(
                    "El calificado no participó en el partido");
        }
        calificaciones.add(calificacion);
    }

    // =====================================================================
    // CONSULTAS DE APOYO
    // =====================================================================

    /**
     * Indica si la lista tiene 10 jugadores en total (cupo del partido).
     */
    public boolean listaEstaCompleta() {
        return inscripciones.size() >= CUPO_MAXIMO_ESTANDAR;
    }

    /**
     * Indica si la lista tiene 10 jugadores en modo ESTANDAR (situación límite
     * en la que no es posible agregar a nadie más porque no hay solidarios para
     * desplazar).
     */
    public boolean listaTieneSoloEstandar() {
        long solidarios = inscripciones.stream()
                .filter(Inscripcion::esSolidario)
                .count();
        return inscripciones.size() >= CUPO_MAXIMO_ESTANDAR && solidarios == 0;
    }

    /**
     * Devuelve la inscripción del primer solidario (más antiguo) o null si no hay.
     */
    public Inscripcion primerSolidario() {
        Inscripcion primero = null;
        for (Inscripcion i : inscripciones) {
            if (i.esSolidario()) {
                if (primero == null
                        || i.getMomentoInscripcion().isBefore(primero.getMomentoInscripcion())) {
                    primero = i;
                }
            }
        }
        return primero;
    }

    public boolean estaInscripto(Jugador jugador) {
        return buscarInscripcion(jugador) != null;
    }

    public Inscripcion buscarInscripcion(Jugador jugador) {
        for (Inscripcion i : inscripciones) {
            if (i.getJugador().equals(jugador)) return i;
        }
        return null;
    }

    public boolean jugadorParticipo(Jugador jugador) {
        Inscripcion i = buscarInscripcion(jugador);
        return i != null && !i.isAusente();
    }

    public boolean fueConfirmado() {
        return estado == EstadoPartido.CONFIRMADO;
    }

    public List<Calificacion> getCalificacionesDe(Jugador jugador) {
        List<Calificacion> resultado = new ArrayList<>();
        for (Calificacion c : calificaciones) {
            if (c.getCalificado().equals(jugador)) {
                resultado.add(c);
            }
        }
        return resultado;
    }

    /**
     * Verifica si un jugador con nueva infracción necesita pasar a forma SOLIDARIA
     * en su inscripción actual (si la tiene).
     */
    private void verificarFormaPorInfraccion(Jugador jugador, List<Partido> ultimos10Partidos) {
        if (jugador.estaPenalizado(ultimos10Partidos)) {
            Inscripcion ins = buscarInscripcion(jugador);
            if (ins != null && ins.esEstandar()) {
                ins.setForma(FormaParticipacion.SOLIDARIO);
            }
        }
    }

    private void validarNoConfirmado() {
        if (estado == EstadoPartido.CONFIRMADO) {
            throw new PartidoConfirmadoException(
                    "El partido ya fue confirmado: no se permiten modificaciones");
        }
    }

    // =====================================================================
    // GETTERS
    // =====================================================================

    public LocalDateTime getFecha() {
        return fecha;
    }

    public EstadoPartido getEstado() {
        return estado;
    }

    public List<Inscripcion> getInscripciones() {
        return new ArrayList<>(inscripciones);
    }

    public Equipo getEquipoA() {
        return equipoA;
    }

    public Equipo getEquipoB() {
        return equipoB;
    }

    public List<Calificacion> getCalificaciones() {
        return new ArrayList<>(calificaciones);
    }

    @Override
    public String toString() {
        return "Partido del " + fecha + " - Estado: " + estado
                + " - Inscriptos: " + inscripciones.size();
    }
}
