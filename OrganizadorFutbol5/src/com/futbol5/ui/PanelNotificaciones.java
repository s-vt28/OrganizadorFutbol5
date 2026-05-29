package com.futbol5.ui;

import com.futbol5.interfaces.INotificador;
import com.futbol5.model.Jugador;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;

/**
 * Panel que muestra las notificaciones del sistema como un feed con
 * timestamp. También implementa INotificador, así puede ser inyectado
 * directamente en el OrganizadorPartidos.
 */
public class PanelNotificaciones extends JPanel implements INotificador {

    private final JPanel contenedorNotis;
    private final JScrollPane scroll;
    private final SimpleDateFormat hora = new SimpleDateFormat("HH:mm:ss");

    public PanelNotificaciones() {
        setLayout(new BorderLayout());
        setOpaque(false);

        JLabel titulo = new JLabel("📬 Notificaciones del sistema");
        titulo.setFont(Tema.FUENTE_NEGRITA);
        titulo.setForeground(Tema.TEXTO_PRIMARIO);
        titulo.setBorder(BorderFactory.createEmptyBorder(0, 4, 8, 4));
        add(titulo, BorderLayout.NORTH);

        contenedorNotis = new JPanel();
        contenedorNotis.setLayout(new BoxLayout(contenedorNotis, BoxLayout.Y_AXIS));
        contenedorNotis.setOpaque(false);

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.add(contenedorNotis, BorderLayout.NORTH);

        scroll = new JScrollPane(wrapper,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getVerticalScrollBar().setUnitIncrement(12);

        add(scroll, BorderLayout.CENTER);

        // Mensaje inicial
        agregarMensajeInformativo("Sistema iniciado. Esperando acciones...");
    }

    @Override
    public void notificar(List<Jugador> destinatarios, String asunto, String cuerpo) {
        SwingUtilities.invokeLater(() -> {
            int n = destinatarios == null ? 0 : destinatarios.size();
            agregarToast(asunto, cuerpo, "📧 enviado a " + n + " jugador(es)", Tema.ACENTO_INFO);
        });
    }

    public void agregarMensajeExito(String mensaje) {
        agregarToast("Éxito", mensaje, null, Tema.ACENTO_PRIMARIO);
    }

    public void agregarMensajeError(String mensaje) {
        agregarToast("Error", mensaje, null, Tema.ACENTO_PELIGRO);
    }

    public void agregarMensajeInformativo(String mensaje) {
        agregarToast("Info", mensaje, null, Tema.TEXTO_SECUNDARIO);
    }

    private void agregarToast(String titulo, String cuerpo, String pie, Color color) {
        JPanel toast = new JPanel();
        toast.setLayout(new BorderLayout());
        toast.setOpaque(false);
        toast.setBorder(BorderFactory.createEmptyBorder(6, 4, 6, 4));
        toast.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel cuerpoPanel = new JPanel();
        cuerpoPanel.setLayout(new GridBagLayout());
        cuerpoPanel.setBackground(Tema.FONDO_PANEL_ALT);
        cuerpoPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 4, 0, 0, color),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0; c.gridy = 0;
        c.anchor = GridBagConstraints.WEST;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1.0;

        // Header con título y hora
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel lblTitulo = new JLabel(titulo);
        lblTitulo.setFont(Tema.FUENTE_NEGRITA);
        lblTitulo.setForeground(color);
        JLabel lblHora = new JLabel(hora.format(new Date()));
        lblHora.setFont(Tema.FUENTE_PEQUEÑA);
        lblHora.setForeground(Tema.TEXTO_TENUE);
        header.add(lblTitulo, BorderLayout.WEST);
        header.add(lblHora, BorderLayout.EAST);
        cuerpoPanel.add(header, c);

        // Cuerpo
        c.gridy++;
        c.insets = new java.awt.Insets(3, 0, 0, 0);
        JLabel lblCuerpo = new JLabel("<html><div style='width:240px'>" + escapar(cuerpo) + "</div></html>");
        lblCuerpo.setFont(Tema.FUENTE_BASE);
        lblCuerpo.setForeground(Tema.TEXTO_PRIMARIO);
        cuerpoPanel.add(lblCuerpo, c);

        if (pie != null) {
            c.gridy++;
            JLabel lblPie = new JLabel(pie);
            lblPie.setFont(Tema.FUENTE_PEQUEÑA);
            lblPie.setForeground(Tema.TEXTO_SECUNDARIO);
            cuerpoPanel.add(lblPie, c);
        }

        toast.add(cuerpoPanel, BorderLayout.CENTER);

        // Insertar arriba
        contenedorNotis.add(toast, 0);
        contenedorNotis.revalidate();
        contenedorNotis.repaint();

        // Scroll al tope
        SwingUtilities.invokeLater(() ->
                scroll.getVerticalScrollBar().setValue(0));
    }

    private String escapar(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
