package com.futbol5.ui;

import com.futbol5.model.Equipo;
import com.futbol5.model.Jugador;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.List;
import javax.swing.JPanel;

/**
 * Panel que renderiza una cancha de fútbol 5 vista desde arriba,
 * con los dos equipos enfrentados posicionados sobre ella.
 */
public class PanelCancha extends JPanel {

    private Equipo equipoA;
    private Equipo equipoB;

    public PanelCancha() {
        setPreferredSize(new Dimension(620, 400));
        setBackground(Tema.FONDO_PRINCIPAL);
    }

    public void mostrarEquipos(Equipo a, Equipo b) {
        this.equipoA = a;
        this.equipoB = b;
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
        int margenX = 30;
        int margenY = 30;
        int canchaW = w - margenX * 2;
        int canchaH = h - margenY * 2;

        // Fondo cancha
        g2.setColor(Tema.FONDO_CANCHA);
        g2.fillRoundRect(margenX, margenY, canchaW, canchaH, 18, 18);

        // Franjas de césped
        g2.setColor(new Color(255, 255, 255, 12));
        for (int i = 0; i < 6; i++) {
            int fx = margenX + (i * canchaW / 6);
            if (i % 2 == 0) {
                g2.fillRect(fx, margenY, canchaW / 6, canchaH);
            }
        }

        // Líneas blancas
        g2.setColor(Tema.LINEA_CANCHA);
        g2.setStroke(new BasicStroke(2f));
        g2.drawRoundRect(margenX, margenY, canchaW, canchaH, 18, 18);

        // Línea de medio campo
        int medioX = margenX + canchaW / 2;
        g2.drawLine(medioX, margenY, medioX, margenY + canchaH);

        // Círculo central
        int radio = 50;
        g2.drawOval(medioX - radio, margenY + canchaH / 2 - radio, radio * 2, radio * 2);
        g2.fillOval(medioX - 3, margenY + canchaH / 2 - 3, 6, 6);

        // Áreas (rectángulos pequeños cerca de cada arco)
        int areaW = 70, areaH = canchaH / 2;
        g2.drawRect(margenX, margenY + (canchaH - areaH) / 2, areaW, areaH);
        g2.drawRect(margenX + canchaW - areaW, margenY + (canchaH - areaH) / 2, areaW, areaH);

        // Arcos
        g2.setStroke(new BasicStroke(3f));
        int arcoH = 80;
        g2.drawLine(margenX, margenY + (canchaH - arcoH) / 2, margenX, margenY + (canchaH + arcoH) / 2);
        g2.drawLine(margenX + canchaW, margenY + (canchaH - arcoH) / 2,
                    margenX + canchaW, margenY + (canchaH + arcoH) / 2);

        // === Posicionar jugadores ===
        if (equipoA != null) {
            dibujarEquipo(g2, equipoA.getJugadores(), Tema.EQUIPO_A,
                    margenX, margenY, canchaW / 2, canchaH, true);
        }
        if (equipoB != null) {
            dibujarEquipo(g2, equipoB.getJugadores(), Tema.EQUIPO_B,
                    margenX + canchaW / 2, margenY, canchaW / 2, canchaH, false);
        }

        // Si no hay equipos, mensaje
        if (equipoA == null || equipoB == null) {
            g2.setColor(new Color(255, 255, 255, 100));
            g2.setFont(Tema.FUENTE_TITULO);
            String msg = "⚽ Genere los equipos para verlos aquí";
            int tw = g2.getFontMetrics().stringWidth(msg);
            g2.drawString(msg, (w - tw) / 2, h / 2 + 8);
        }

        g2.dispose();
    }

    private void dibujarEquipo(Graphics2D g2, List<Jugador> jugadores, Color color,
                               int x0, int y0, int w, int h, boolean izquierda) {
        if (jugadores.isEmpty()) return;

        // Posiciones tipo 1-2-2 (arquero + 2 defensores + 2 delanteros) o adaptativo
        int n = jugadores.size();
        double[][] posiciones = calcularPosiciones(n, izquierda);

        for (int i = 0; i < n; i++) {
            int cx = x0 + (int) (posiciones[i][0] * w);
            int cy = y0 + (int) (posiciones[i][1] * h);

            dibujarJugador(g2, cx, cy, color, jugadores.get(i).getNombre(), i + 1);
        }
    }

    /**
     * Posiciones relativas (0-1, 0-1) para n jugadores dentro de su media cancha.
     * Si es izquierda, el arquero va más a la izquierda.
     */
    private double[][] calcularPosiciones(int n, boolean izquierda) {
        // Diseñado para 1-5 jugadores típicamente (fútbol 5)
        double[][] pos;
        if (izquierda) {
            switch (n) {
                case 1: pos = new double[][]{{0.15, 0.5}}; break;
                case 2: pos = new double[][]{{0.15, 0.5}, {0.55, 0.5}}; break;
                case 3: pos = new double[][]{{0.15, 0.5}, {0.55, 0.3}, {0.55, 0.7}}; break;
                case 4: pos = new double[][]{{0.15, 0.5}, {0.45, 0.3}, {0.45, 0.7}, {0.75, 0.5}}; break;
                case 5: pos = new double[][]{{0.10, 0.5}, {0.40, 0.25}, {0.40, 0.75}, {0.70, 0.35}, {0.70, 0.65}}; break;
                default: pos = distribuirEnGrilla(n, true);
            }
        } else {
            // Para el equipo de la derecha, invertimos X
            switch (n) {
                case 1: pos = new double[][]{{0.85, 0.5}}; break;
                case 2: pos = new double[][]{{0.85, 0.5}, {0.45, 0.5}}; break;
                case 3: pos = new double[][]{{0.85, 0.5}, {0.45, 0.3}, {0.45, 0.7}}; break;
                case 4: pos = new double[][]{{0.85, 0.5}, {0.55, 0.3}, {0.55, 0.7}, {0.25, 0.5}}; break;
                case 5: pos = new double[][]{{0.90, 0.5}, {0.60, 0.25}, {0.60, 0.75}, {0.30, 0.35}, {0.30, 0.65}}; break;
                default: pos = distribuirEnGrilla(n, false);
            }
        }
        return pos;
    }

    private double[][] distribuirEnGrilla(int n, boolean izquierda) {
        double[][] result = new double[n][2];
        int cols = (int) Math.ceil(Math.sqrt(n));
        int rows = (int) Math.ceil((double) n / cols);
        for (int i = 0; i < n; i++) {
            int row = i / cols;
            int col = i % cols;
            double xRel = (col + 0.5) / cols * 0.7 + (izquierda ? 0.1 : 0.2);
            double yRel = (row + 0.5) / rows * 0.8 + 0.1;
            result[i][0] = xRel;
            result[i][1] = yRel;
        }
        return result;
    }

    private void dibujarJugador(Graphics2D g2, int cx, int cy, Color color,
                                 String nombre, int numero) {
        int radio = 18;
        // Sombra
        g2.setColor(new Color(0, 0, 0, 80));
        g2.fillOval(cx - radio + 2, cy - radio + 3, radio * 2, radio * 2);
        // Cuerpo
        g2.setColor(color);
        g2.fillOval(cx - radio, cy - radio, radio * 2, radio * 2);
        // Borde
        g2.setColor(Color.WHITE);
        g2.setStroke(new BasicStroke(2f));
        g2.drawOval(cx - radio, cy - radio, radio * 2, radio * 2);
        // Número
        g2.setFont(new Font("Segoe UI", Font.BOLD, 14));
        String num = String.valueOf(numero);
        int tw = g2.getFontMetrics().stringWidth(num);
        int th = g2.getFontMetrics().getAscent();
        g2.drawString(num, cx - tw / 2, cy + th / 2 - 2);

        // Nombre debajo
        g2.setFont(new Font("Segoe UI", Font.BOLD, 11));
        int nw = g2.getFontMetrics().stringWidth(nombre);
        // Fondo del nombre para legibilidad
        g2.setColor(new Color(0, 0, 0, 160));
        g2.fillRoundRect(cx - nw / 2 - 4, cy + radio + 4, nw + 8, 16, 6, 6);
        g2.setColor(Color.WHITE);
        g2.drawString(nombre, cx - nw / 2, cy + radio + 16);
    }
}
