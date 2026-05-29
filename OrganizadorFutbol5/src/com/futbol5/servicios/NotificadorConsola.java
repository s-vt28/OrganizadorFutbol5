package com.futbol5.servicios;

import com.futbol5.interfaces.INotificador;
import com.futbol5.model.Jugador;
import java.util.List;

/**
 * Implementación de prueba del notificador. Imprime por consola.
 *
 * NOTA: la consigna del parcial pide NO desarrollar la implementación real
 * (sería un componente de envío de mails). Esta clase existe sólo para que
 * la demo corra y permita verificar el comportamiento del sistema.
 */
public class NotificadorConsola implements INotificador {

    @Override
    public void notificar(List<Jugador> destinatarios, String asunto, String cuerpo) {
        StringBuilder destinos = new StringBuilder();
        for (int i = 0; i < destinatarios.size(); i++) {
            destinos.append(destinatarios.get(i).getNombre());
            if (i < destinatarios.size() - 1) destinos.append(", ");
        }
        System.out.println("  📧 [NOTIF] Para: " + destinos);
        System.out.println("           Asunto: " + asunto);
        System.out.println("           Cuerpo: " + cuerpo);
    }
}
