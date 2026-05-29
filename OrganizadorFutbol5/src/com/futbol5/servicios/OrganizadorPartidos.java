package com.futbol5.servicios;

import com.futbol5.enums.FormaParticipacion;
import com.futbol5.enums.MotivoInfraccion;
import com.futbol5.exceptions.PartidoException;
import com.futbol5.interfaces.IAlgoritmoArmado;
import com.futbol5.interfaces.ICriterioOrdenamiento;
import com.futbol5.interfaces.INotificador;
import com.futbol5.interfaces.IOrdenadorJugadores;
import com.futbol5.model.Infraccion;
import com.futbol5.model.Inscripcion;
import com.futbol5.model.Jugador;
import com.futbol5.model.Partido;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Servicio principal del sistema. Es el "facade" por el que entran la mayoría
 * de los casos de uso. Mantiene:
 *  - el universo de jugadores conocidos por la comunidad,
 *  - el historial de partidos,
 *  - la referencia al partido que se está construyendo (a lo sumo uno).
 *
 * Punto de entrada de casos de uso:
 *  - crearPartido  ............ Caso de uso "Crear partido"
 *  - agregarJugadorAPartidoActual  ..  "Agregar jugadores"
 *  - bajarJugadorDePartidoActual    ..  "Bajarse de un partido"
 *  - registrarAusencia             ..  "Registrar ausencia"
 *  - moverJugadorDeEquipo          ..  "Mover jugador de un equipo"
 *  - generarEquipos                ..  "Generar equipos"
 *  - confirmarPartido              ..  "Confirmar partido"
 *  - calificarJugador              ..  "Agregar crítica y puntaje"
 *  - sancionarJugador              ..  "Sanción del administrador"
 *  - quitarInfraccion              ..  "Quitar infracción"
 */
public class OrganizadorPartidos {

    private final List<Jugador> jugadores;
    private final List<Partido> partidos;
    private final INotificador notificador;
    private final IOrdenadorJugadores ordenador;

    private Partido partidoActual;

    public OrganizadorPartidos(INotificador notificador, IOrdenadorJugadores ordenador) {
        this.jugadores = new ArrayList<>();
        this.partidos = new ArrayList<>();
        this.notificador = notificador;
        this.ordenador = ordenador;
    }

    // =====================================================================
    // GESTIÓN DE JUGADORES (comunidad)
    // =====================================================================

    public void registrarJugador(Jugador jugador) {
        if (!jugadores.contains(jugador)) {
            jugadores.add(jugador);
        }
    }

    // =====================================================================
    // CASO DE USO: CREAR PARTIDO
    // =====================================================================

    /**
     * Crea un nuevo partido. Inscribe automáticamente a los jugadores frecuentes
     * con su forma preferida. Sólo puede haber un partido construyéndose a la vez.
     */
    public Partido crearPartido(LocalDateTime fecha) {
        if (partidoActual != null && !partidoActual.fueConfirmado()) {
            throw new PartidoException(
                    "Ya hay un partido en construcción. Debe confirmarse antes de crear otro.");
        }

        Partido nuevo = new Partido(fecha, notificador);
        List<Partido> ultimos10 = obtenerUltimos10Partidos();

        for (Jugador j : jugadores) {
            if (j.getModoSuscripcion() == com.futbol5.enums.ModoSuscripcion.FRECUENTE) {
                FormaParticipacion forma = j.estaPenalizado(ultimos10)
                        ? FormaParticipacion.SOLIDARIO
                        : j.getFormaPreferida();
                try {
                    nuevo.agregarJugador(j, forma, ultimos10, jugadores);
                } catch (PartidoException ignored) {
                    // Si por algún motivo no se puede (p.ej. ya hay 10 estandar),
                    // se ignora silenciosamente. La consigna dice que la validación
                    // "no más de 10 frecuentes" no es necesaria.
                }
            }
        }

        partidos.add(nuevo);
        this.partidoActual = nuevo;
        notificador.notificar(jugadores,
                "Nuevo partido creado",
                "Se creó un nuevo partido para el " + fecha);
        return nuevo;
    }

    // =====================================================================
    // CASOS DE USO SOBRE EL PARTIDO ACTUAL
    // =====================================================================

    public void agregarJugadorAPartidoActual(Jugador jugador, FormaParticipacion forma) {
        validarHayPartidoActual();
        partidoActual.agregarJugador(jugador, forma, obtenerUltimos10Partidos(), jugadores);
    }

    public void bajarJugadorDePartidoActual(Jugador jugador, Jugador suplente) {
        validarHayPartidoActual();
        partidoActual.bajarJugador(jugador, suplente, obtenerUltimos10Partidos(), jugadores);
    }

    public void registrarAusencia(Jugador jugador) {
        validarHayPartidoActual();
        partidoActual.registrarAusencia(jugador, obtenerUltimos10Partidos());
    }

    public void moverJugadorDeEquipo(Jugador jugador) {
        validarHayPartidoActual();
        partidoActual.moverJugadorDeEquipo(jugador);
    }

    public void generarEquipos(IAlgoritmoArmado algoritmo, ICriterioOrdenamiento criterio) {
        validarHayPartidoActual();
        partidoActual.generarEquipos(algoritmo, criterio, ordenador, partidos);
    }

    public void marcarPartidoActualComoJugado() {
        validarHayPartidoActual();
        partidoActual.marcarComoJugado();
    }

    public void confirmarPartidoActual() {
        validarHayPartidoActual();
        partidoActual.confirmar();
    }

    public void calificarJugador(Jugador calificador, Jugador calificado,
                                  int nota, String critica) {
        validarHayPartidoActual();
        com.futbol5.model.Calificacion c =
                new com.futbol5.model.Calificacion(calificador, calificado, nota, critica);
        partidoActual.agregarCalificacion(c);
    }

    // =====================================================================
    // ADMINISTRACIÓN DE INFRACCIONES
    // =====================================================================

    public void sancionarJugador(Jugador jugador) {
        Infraccion inf = new Infraccion(jugador, partidoActual, MotivoInfraccion.SANCION_ADMIN);
        jugador.agregarInfraccion(inf);
        if (partidoActual != null && !partidoActual.fueConfirmado()) {
            Inscripcion ins = partidoActual.buscarInscripcion(jugador);
            if (ins != null && jugador.estaPenalizado(obtenerUltimos10Partidos())
                    && ins.esEstandar()) {
                ins.setForma(FormaParticipacion.SOLIDARIO);
            }
        }
    }

    public void quitarInfraccion(Jugador jugador, Infraccion infraccion) {
        jugador.quitarInfraccion(infraccion);
    }

    // =====================================================================
    // HELPERS
    // =====================================================================

    public List<Partido> obtenerUltimos10Partidos() {
        List<Partido> orden = new ArrayList<>(partidos);
        orden.sort((p1, p2) -> p2.getFecha().compareTo(p1.getFecha()));
        if (orden.size() > 10) {
            return orden.subList(0, 10);
        }
        return orden;
    }

    private void validarHayPartidoActual() {
        if (partidoActual == null) {
            throw new PartidoException("No hay partido en construcción");
        }
    }

    public Partido getPartidoActual() {
        return partidoActual;
    }

    public List<Jugador> getJugadores() {
        return new ArrayList<>(jugadores);
    }

    public List<Partido> getPartidos() {
        return new ArrayList<>(partidos);
    }
}
