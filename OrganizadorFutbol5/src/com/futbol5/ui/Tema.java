package com.futbol5.ui;

import java.awt.Color;
import java.awt.Font;

/**
 * Paleta de colores y tipografía centralizada.
 * Tema: oscuro deportivo (inspirado en cancha de fútbol nocturna).
 */
public final class Tema {

    private Tema() {}

    // === Colores base ===
    public static final Color FONDO_PRINCIPAL   = new Color(0x0F1419); // verde-negro muy oscuro
    public static final Color FONDO_PANEL       = new Color(0x1A2026); // un nivel arriba
    public static final Color FONDO_PANEL_ALT   = new Color(0x232A31);
    public static final Color FONDO_CANCHA      = new Color(0x0D3B1F); // verde césped oscuro
    public static final Color LINEA_CANCHA      = new Color(0xFFFFFF);

    // === Texto ===
    public static final Color TEXTO_PRIMARIO    = new Color(0xE8ECEF);
    public static final Color TEXTO_SECUNDARIO  = new Color(0x8E9BA8);
    public static final Color TEXTO_TENUE       = new Color(0x4F5B66);

    // === Acentos ===
    public static final Color ACENTO_PRIMARIO   = new Color(0x00D26A); // verde brillante
    public static final Color ACENTO_HOVER      = new Color(0x00B85C);
    public static final Color ACENTO_SECUNDARIO = new Color(0xFFB02E); // ámbar
    public static final Color ACENTO_PELIGRO    = new Color(0xE5484D); // rojo
    public static final Color ACENTO_INFO       = new Color(0x4A9EFF); // azul

    // === Estados ===
    public static final Color ESTADO_ESTANDAR   = ACENTO_PRIMARIO;
    public static final Color ESTADO_SOLIDARIO  = ACENTO_SECUNDARIO;
    public static final Color ESTADO_AUSENTE    = ACENTO_PELIGRO;
    public static final Color ESTADO_PENALIZADO = new Color(0xC44569);

    // === Equipos ===
    public static final Color EQUIPO_A          = new Color(0x4A9EFF);
    public static final Color EQUIPO_B          = new Color(0xFF6B35);

    // === Bordes ===
    public static final Color BORDE             = new Color(0x2A3138);
    public static final Color BORDE_FOCO        = ACENTO_PRIMARIO;

    // === Tipografía ===
    public static final Font FUENTE_BASE     = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FUENTE_NEGRITA  = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FUENTE_TITULO   = new Font("Segoe UI", Font.BOLD, 18);
    public static final Font FUENTE_HEADER   = new Font("Segoe UI", Font.BOLD, 24);
    public static final Font FUENTE_PEQUEÑA  = new Font("Segoe UI", Font.PLAIN, 11);
    public static final Font FUENTE_MONO     = new Font("Consolas", Font.PLAIN, 12);
}
