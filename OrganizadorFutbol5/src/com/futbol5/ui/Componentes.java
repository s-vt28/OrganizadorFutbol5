package com.futbol5.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * Componentes Swing personalizados con el estilo visual del Tema.
 * Aquí están: BotonPrimario, BotonSecundario, BotonPeligro, Badge, Tarjeta.
 */
public final class Componentes {

    private Componentes() {}

    /**
     * Botón con fondo lleno (color de acento), bordes redondeados, hover.
     */
    public static class BotonPrimario extends JButton {
        private Color fondoBase = Tema.ACENTO_PRIMARIO;
        private Color fondoHover = Tema.ACENTO_HOVER;
        private boolean hover = false;

        public BotonPrimario(String texto) {
            super(texto);
            setFont(Tema.FUENTE_NEGRITA);
            setForeground(Color.WHITE);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setMargin(new Insets(10, 18, 10, 18));
            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
                @Override public void mouseExited(MouseEvent e)  { hover = false; repaint(); }
            });
        }

        public BotonPrimario(String texto, Color fondoBase, Color fondoHover) {
            this(texto);
            this.fondoBase = fondoBase;
            this.fondoHover = fondoHover;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color fondo = isEnabled() ? (hover ? fondoHover : fondoBase) : Tema.TEXTO_TENUE;
            g2.setColor(fondo);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /**
     * Botón secundario: contorno con color de texto, sin fondo.
     */
    public static class BotonSecundario extends JButton {
        private boolean hover = false;

        public BotonSecundario(String texto) {
            super(texto);
            setFont(Tema.FUENTE_NEGRITA);
            setForeground(Tema.TEXTO_PRIMARIO);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setMargin(new Insets(10, 18, 10, 18));
            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
                @Override public void mouseExited(MouseEvent e)  { hover = false; repaint(); }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(hover ? Tema.FONDO_PANEL_ALT : Tema.FONDO_PANEL);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
            g2.setColor(hover ? Tema.ACENTO_PRIMARIO : Tema.BORDE);
            g2.setStroke(new BasicStroke(1.2f));
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /**
     * Etiqueta pill estilo "badge" para mostrar estados.
     */
    public static class Badge extends JLabel {
        private final Color color;

        public Badge(String texto, Color color) {
            super(texto);
            this.color = color;
            setForeground(Color.WHITE);
            setFont(Tema.FUENTE_PEQUEÑA.deriveFont(Font.BOLD));
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(3, 10, 3, 10));
            setHorizontalAlignment(CENTER);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            FontMetrics fm = g2.getFontMetrics(getFont());
            int textW = fm.stringWidth(getText());
            int padding = 10;
            int w = textW + padding * 2;
            int h = fm.getHeight() + 4;
            int x = (getWidth() - w) / 2;
            int y = (getHeight() - h) / 2;
            g2.setColor(color);
            g2.fillRoundRect(x, y, w, h, h, h);
            g2.dispose();
            super.paintComponent(g);
        }

        @Override
        public Dimension getPreferredSize() {
            FontMetrics fm = getFontMetrics(getFont());
            int textW = fm.stringWidth(getText());
            return new Dimension(textW + 24, fm.getHeight() + 8);
        }
    }

    /**
     * Panel "tarjeta" con esquinas redondeadas, fondo del tema y borde sutil.
     */
    public static class Tarjeta extends JPanel {
        public Tarjeta() {
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(Tema.FONDO_PANEL);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
            g2.setColor(Tema.BORDE);
            g2.setStroke(new BasicStroke(1f));
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /**
     * Helper para constraints de GridBag más legible.
     */
    public static GridBagConstraints gbc(int x, int y) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = x;
        c.gridy = y;
        c.insets = new Insets(4, 4, 4, 4);
        c.fill = GridBagConstraints.HORIZONTAL;
        c.anchor = GridBagConstraints.WEST;
        return c;
    }
}
