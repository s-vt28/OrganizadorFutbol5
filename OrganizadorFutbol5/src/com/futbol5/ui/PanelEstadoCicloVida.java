package com.futbol5.ui;

import com.futbol5.enums.EstadoPartido;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JPanel;

/**
 * Indicador visual del ciclo de vida del partido:
 *   EN_ARMADO  →  JUGADO  →  CONFIRMADO
 *
 * El paso activo se muestra con color de acento, los pasos completados
 * con un tilde, y los pendientes en gris.
 */
public class PanelEstadoCicloVida extends JPanel {

    private EstadoPartido estado;
    private boolean hayPartido;

    private static final String[] PASOS = {"EN ARMADO", "JUGADO", "CONFIRMADO"};

    public PanelEstadoCicloVida() {
        setPreferredSize(new Dimension(0, 70));
        setOpaque(false);
    }

    public void actualizar(EstadoPartido estado) {
        this.estado = estado;
        this.hayPartido = (estado != null);
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();
        int paso = pasoActivo();

        int margen = 90;
        int anchoUtil = w - margen * 2;
        int separacion = anchoUtil / 2;
        int diametro = 32;
        int centroY = h / 2;

        for (int i = 0; i < PASOS.length; i++) {
            int cx = margen + i * separacion;

            // Línea hacia el siguiente paso
            if (i < PASOS.length - 1) {
                int x1 = cx + diametro / 2;
                int x2 = margen + (i + 1) * separacion - diametro / 2;
                boolean activa = i < paso;
                g2.setColor(activa ? Tema.ACENTO_PRIMARIO : Tema.BORDE);
                g2.setStroke(new BasicStroke(3f));
                g2.drawLine(x1, centroY, x2, centroY);
            }

            // Círculo
            Color color;
            String etiqueta;
            if (!hayPartido) {
                color = Tema.BORDE;
                etiqueta = String.valueOf(i + 1);
            } else if (i < paso) {
                color = Tema.ACENTO_PRIMARIO;
                etiqueta = "✓";
            } else if (i == paso) {
                color = Tema.ACENTO_PRIMARIO;
                etiqueta = String.valueOf(i + 1);
            } else {
                color = Tema.BORDE;
                etiqueta = String.valueOf(i + 1);
            }

            // Sombra
            g2.setColor(new Color(0, 0, 0, 80));
            g2.fillOval(cx - diametro / 2 + 1, centroY - diametro / 2 + 2, diametro, diametro);
            // Círculo
            g2.setColor(color);
            g2.fillOval(cx - diametro / 2, centroY - diametro / 2, diametro, diametro);
            // Borde
            g2.setColor(Tema.FONDO_PANEL);
            g2.setStroke(new BasicStroke(2f));
            g2.drawOval(cx - diametro / 2, centroY - diametro / 2, diametro, diametro);

            // Texto en círculo
            g2.setFont(new Font("Segoe UI", Font.BOLD, 16));
            g2.setColor(Color.WHITE);
            FontMetrics fm = g2.getFontMetrics();
            int tw = fm.stringWidth(etiqueta);
            g2.drawString(etiqueta, cx - tw / 2, centroY + fm.getAscent() / 2 - 2);

            // Etiqueta debajo
            g2.setFont(Tema.FUENTE_PEQUEÑA.deriveFont(Font.BOLD));
            g2.setColor(i == paso && hayPartido ? Tema.ACENTO_PRIMARIO : Tema.TEXTO_SECUNDARIO);
            FontMetrics fmL = g2.getFontMetrics();
            int lw = fmL.stringWidth(PASOS[i]);
            g2.drawString(PASOS[i], cx - lw / 2, centroY + diametro / 2 + 14);
        }

        g2.dispose();
    }

    private int pasoActivo() {
        if (!hayPartido || estado == null) return -1;
        switch (estado) {
            case EN_ARMADO:  return 0;
            case JUGADO:     return 1;
            case CONFIRMADO: return 2;
            default:         return -1;
        }
    }
}
