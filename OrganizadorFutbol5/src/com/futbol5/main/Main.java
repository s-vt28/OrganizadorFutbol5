package com.futbol5.main;

import com.futbol5.ui.MainFrame;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Punto de entrada de la aplicación.
 * Lanza la ventana principal Swing en el Event Dispatch Thread.
 */
public class Main {

    public static void main(String[] args) {
        // Configurar el sistema antes de instanciar componentes Swing
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // El L&F por defecto funciona igual
        }

        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }
}
