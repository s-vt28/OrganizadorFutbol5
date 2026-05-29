package com.futbol5.interfaces;

import com.futbol5.model.Jugador;
import java.util.List;

/**
 * Interfaz del componente notificador.
 * Permite desacoplar el envío de notificaciones (mail u otro medio) del dominio.
 * La implementación concreta NO se desarrolla en este parcial (consigna explícita).
 */
public interface INotificador {

    /**
     * Notifica a una lista de destinatarios un mensaje dado.
     *
     * @param destinatarios jugadores que recibirán la notificación
     * @param asunto asunto del mensaje
     * @param cuerpo cuerpo del mensaje
     */
    void notificar(List<Jugador> destinatarios, String asunto, String cuerpo);
}
