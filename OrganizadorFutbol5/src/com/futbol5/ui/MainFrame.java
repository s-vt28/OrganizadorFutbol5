package com.futbol5.ui;

import com.futbol5.algoritmos.AlgoritmoAlternado;
import com.futbol5.algoritmos.AlgoritmoParImpar;
import com.futbol5.criterios.CriterioPromedioHistorico;
import com.futbol5.criterios.CriterioUltimoPartido;
import com.futbol5.enums.EstadoPartido;
import com.futbol5.enums.FormaParticipacion;
import com.futbol5.enums.ModoSuscripcion;
import com.futbol5.exceptions.PartidoException;
import com.futbol5.interfaces.IAlgoritmoArmado;
import com.futbol5.interfaces.ICriterioOrdenamiento;
import com.futbol5.model.Calificacion;
import com.futbol5.model.Infraccion;
import com.futbol5.model.Inscripcion;
import com.futbol5.model.Jugador;
import com.futbol5.model.Partido;
import com.futbol5.servicios.OrdenadorJugadoresStandard;
import com.futbol5.servicios.OrganizadorPartidos;
import com.futbol5.ui.Componentes.BotonPrimario;
import com.futbol5.ui.Componentes.BotonSecundario;
import com.futbol5.ui.Componentes.Tarjeta;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListModel;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JSplitPane;
import javax.swing.JTabbedPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;
import javax.swing.UIManager;

/**
 * Ventana principal de la aplicación.
 *
 * Estructura:
 *  - Header: título + estado del partido (ciclo de vida visual)
 *  - Centro: SplitPane con
 *      - Izquierda: pestañas (Comunidad, Partido, Equipos, Calificaciones, Infracciones)
 *      - Derecha: feed de notificaciones
 *  - Footer: barra de acciones del ciclo de vida (Crear, Marcar jugado, Confirmar)
 */
public class MainFrame extends JFrame {

    private final OrganizadorPartidos sistema;
    private final PanelNotificaciones panelNotis;
    private final PanelEstadoCicloVida panelEstado;
    private final PanelCancha panelCancha;

    // Modelos
    private final DefaultListModel<Jugador> modeloJugadores = new DefaultListModel<>();
    private final DefaultListModel<Inscripcion> modeloInscripciones = new DefaultListModel<>();
    private final DefaultListModel<Calificacion> modeloCalifs = new DefaultListModel<>();

    private final JLabel lblPartidoInfo;
    private final JLabel lblCupo;
    private final BotonPrimario btnCrearPartido;
    private final BotonPrimario btnMarcarJugado;
    private final BotonPrimario btnConfirmar;

    private final DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd 'de' MMMM, HH:mm");

    public MainFrame() {
        super("Organizador de Partidos · Fútbol 5");

        // Notificador inyectado en el sistema
        panelNotis = new PanelNotificaciones();
        sistema = new OrganizadorPartidos(panelNotis, new OrdenadorJugadoresStandard());

        // Componentes que se referencian entre sí (se crean ya)
        panelEstado = new PanelEstadoCicloVida();
        panelCancha = new PanelCancha();
        lblPartidoInfo = new JLabel("Sin partido activo");
        lblCupo = new JLabel("0 / 10");
        btnCrearPartido  = new BotonPrimario("⚽  Crear partido");
        btnMarcarJugado  = new BotonPrimario("🏁  Marcar como jugado", Tema.ACENTO_SECUNDARIO,
                                              Tema.ACENTO_SECUNDARIO.darker());
        btnConfirmar     = new BotonPrimario("✓  Confirmar partido", Tema.ACENTO_INFO,
                                              Tema.ACENTO_INFO.darker());

        configurarLookAndFeel();
        construirInterfaz();
        cargarDatosDeEjemplo();
        actualizarTodaLaUI();

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1280, 800);
        setMinimumSize(new Dimension(1100, 700));
        setLocationRelativeTo(null);
    }

    // =====================================================================
    // CONSTRUCCIÓN DE LA INTERFAZ
    // =====================================================================

    private void configurarLookAndFeel() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            UIManager.put("Panel.background",      Tema.FONDO_PRINCIPAL);
            UIManager.put("OptionPane.background", Tema.FONDO_PANEL);
            UIManager.put("OptionPane.messageForeground", Tema.TEXTO_PRIMARIO);
            UIManager.put("TabbedPane.background", Tema.FONDO_PRINCIPAL);
            UIManager.put("TabbedPane.foreground", Tema.TEXTO_PRIMARIO);
            UIManager.put("TabbedPane.selected",   Tema.FONDO_PANEL);
            UIManager.put("TabbedPane.contentAreaColor", Tema.FONDO_PANEL);
        } catch (Exception e) {
            // si falla, queda el L&F por defecto
        }
    }

    private void construirInterfaz() {
        getContentPane().setBackground(Tema.FONDO_PRINCIPAL);
        setLayout(new BorderLayout());

        add(crearHeader(), BorderLayout.NORTH);
        add(crearCentro(), BorderLayout.CENTER);
        add(crearFooter(), BorderLayout.SOUTH);
    }

    private JComponent crearHeader() {
        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBackground(Tema.FONDO_PRINCIPAL);
        header.setBorder(BorderFactory.createEmptyBorder(20, 24, 12, 24));

        // Fila 1: título a la izquierda + info del partido a la derecha
        JPanel filaSuperior = new JPanel(new BorderLayout());
        filaSuperior.setOpaque(false);
        filaSuperior.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Lado izquierdo: título
        JPanel titulo = new JPanel();
        titulo.setLayout(new BoxLayout(titulo, BoxLayout.Y_AXIS));
        titulo.setOpaque(false);
        JLabel lbl1 = new JLabel("⚽  Organizador de Partidos");
        lbl1.setFont(Tema.FUENTE_HEADER);
        lbl1.setForeground(Tema.TEXTO_PRIMARIO);
        JLabel lbl2 = new JLabel("Comunidad de Fútbol 5 · Jueves 21:00");
        lbl2.setFont(Tema.FUENTE_BASE);
        lbl2.setForeground(Tema.TEXTO_SECUNDARIO);
        titulo.add(lbl1);
        titulo.add(Box.createVerticalStrut(2));
        titulo.add(lbl2);

        // Derecha: info del partido actual
        JPanel infoPartido = new JPanel();
        infoPartido.setLayout(new BoxLayout(infoPartido, BoxLayout.Y_AXIS));
        infoPartido.setOpaque(false);
        lblPartidoInfo.setFont(Tema.FUENTE_NEGRITA);
        lblPartidoInfo.setForeground(Tema.TEXTO_PRIMARIO);
        lblPartidoInfo.setAlignmentX(Component.RIGHT_ALIGNMENT);
        JLabel lblCupoTitulo = new JLabel("Cupo");
        lblCupoTitulo.setFont(Tema.FUENTE_PEQUEÑA);
        lblCupoTitulo.setForeground(Tema.TEXTO_TENUE);
        lblCupoTitulo.setAlignmentX(Component.RIGHT_ALIGNMENT);
        lblCupo.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblCupo.setForeground(Tema.ACENTO_PRIMARIO);
        lblCupo.setAlignmentX(Component.RIGHT_ALIGNMENT);
        infoPartido.add(lblPartidoInfo);
        infoPartido.add(Box.createVerticalStrut(6));
        infoPartido.add(lblCupoTitulo);
        infoPartido.add(lblCupo);

        filaSuperior.add(titulo, BorderLayout.WEST);
        filaSuperior.add(infoPartido, BorderLayout.EAST);

        // Fila 2: stepper a todo ancho
        JPanel filaStepper = new JPanel(new BorderLayout());
        filaStepper.setOpaque(false);
        filaStepper.setAlignmentX(Component.LEFT_ALIGNMENT);
        filaStepper.setBorder(BorderFactory.createEmptyBorder(14, 0, 0, 0));
        filaStepper.add(panelEstado, BorderLayout.CENTER);
        panelEstado.setPreferredSize(new Dimension(0, 80));

        header.add(filaSuperior);
        header.add(filaStepper);

        return header;
    }

    private JComponent crearCentro() {
        JTabbedPane tabs = new JTabbedPane();
        tabs.setBackground(Tema.FONDO_PRINCIPAL);
        tabs.setForeground(Tema.TEXTO_PRIMARIO);
        tabs.setFont(Tema.FUENTE_NEGRITA);
        tabs.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 8));

        tabs.addTab("  👥 Comunidad  ",      crearPestañaComunidad());
        tabs.addTab("  📋 Partido  ",        crearPestañaPartido());
        tabs.addTab("  ⚔ Equipos  ",        crearPestañaEquipos());
        tabs.addTab("  ⭐ Calificaciones  ", crearPestañaCalificaciones());
        tabs.addTab("  ⚠ Infracciones  ",    crearPestañaInfracciones());

        // Panel derecho: notificaciones (con tarjeta)
        Tarjeta notisCard = new Tarjeta();
        notisCard.setLayout(new BorderLayout());
        notisCard.add(panelNotis, BorderLayout.CENTER);
        notisCard.setPreferredSize(new Dimension(340, 0));
        notisCard.setMinimumSize(new Dimension(340, 0));

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, tabs, notisCard);
        split.setBackground(Tema.FONDO_PRINCIPAL);
        split.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 16));
        split.setResizeWeight(0.7);
        split.setDividerSize(8);
        split.setOneTouchExpandable(false);

        return split;
    }

    private JComponent crearFooter() {
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 12));
        footer.setBackground(Tema.FONDO_PANEL);
        footer.setBorder(BorderFactory.createEmptyBorder(8, 24, 8, 24));

        BotonSecundario btnAyuda = new BotonSecundario("?  Ayuda");
        btnAyuda.addActionListener(e -> mostrarAyuda());

        btnCrearPartido.addActionListener(e -> accionCrearPartido());
        btnMarcarJugado.addActionListener(e -> accionMarcarJugado());
        btnConfirmar.addActionListener(e -> accionConfirmarPartido());

        footer.add(btnAyuda);
        footer.add(Box.createHorizontalStrut(20));
        footer.add(btnCrearPartido);
        footer.add(btnMarcarJugado);
        footer.add(btnConfirmar);

        return footer;
    }

    // =====================================================================
    // PESTAÑA 1: COMUNIDAD
    // =====================================================================

    private JComponent crearPestañaComunidad() {
        Tarjeta card = new Tarjeta();
        card.setLayout(new BorderLayout(0, 12));

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel lblTit = new JLabel("Jugadores de la comunidad");
        lblTit.setFont(Tema.FUENTE_TITULO);
        lblTit.setForeground(Tema.TEXTO_PRIMARIO);
        JLabel lblSub = new JLabel("Registre nuevos miembros o gestione los existentes.");
        lblSub.setFont(Tema.FUENTE_BASE);
        lblSub.setForeground(Tema.TEXTO_SECUNDARIO);
        JPanel titBlock = new JPanel();
        titBlock.setLayout(new BoxLayout(titBlock, BoxLayout.Y_AXIS));
        titBlock.setOpaque(false);
        titBlock.add(lblTit);
        titBlock.add(lblSub);

        BotonPrimario btnAgregar = new BotonPrimario("+  Registrar jugador");
        btnAgregar.addActionListener(e -> accionRegistrarJugador());

        header.add(titBlock, BorderLayout.WEST);
        header.add(btnAgregar, BorderLayout.EAST);

        // Lista
        JList<Jugador> lista = new JList<>(modeloJugadores);
        lista.setBackground(Tema.FONDO_PANEL_ALT);
        lista.setForeground(Tema.TEXTO_PRIMARIO);
        lista.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        lista.setFont(Tema.FUENTE_BASE);
        lista.setFixedCellHeight(56);
        lista.setCellRenderer(new RendererJugadorComunidad());

        JScrollPane scroll = new JScrollPane(lista);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(Tema.FONDO_PANEL_ALT);

        card.add(header, BorderLayout.NORTH);
        card.add(scroll, BorderLayout.CENTER);

        return wrapEnPanel(card);
    }

    private void accionRegistrarJugador() {
        JTextField txtNombre = textField();
        JTextField txtEmail  = textField();
        JComboBox<ModoSuscripcion> cmbModo =
                comboBox(ModoSuscripcion.values(), ModoSuscripcion.FRECUENTE);
        JComboBox<FormaParticipacion> cmbForma =
                comboBox(FormaParticipacion.values(), FormaParticipacion.ESTANDAR);

        JPanel form = formGrid(
                "Nombre",            txtNombre,
                "Email",             txtEmail,
                "Modo suscripción",  cmbModo,
                "Forma preferida",   cmbForma
        );

        int res = JOptionPane.showConfirmDialog(this, form, "Registrar nuevo jugador",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (res == JOptionPane.OK_OPTION) {
            try {
                String n = txtNombre.getText().trim();
                String e = txtEmail.getText().trim();
                if (n.isEmpty() || e.isEmpty()) {
                    panelNotis.agregarMensajeError("Nombre y email son obligatorios.");
                    return;
                }
                Jugador j = new Jugador(n, e,
                        (ModoSuscripcion) cmbModo.getSelectedItem(),
                        (FormaParticipacion) cmbForma.getSelectedItem());
                sistema.registrarJugador(j);
                panelNotis.agregarMensajeExito("Jugador " + n + " registrado.");
                actualizarTodaLaUI();
            } catch (Exception ex) {
                panelNotis.agregarMensajeError(ex.getMessage());
            }
        }
    }

    // =====================================================================
    // PESTAÑA 2: PARTIDO ACTUAL
    // =====================================================================

    private JComponent crearPestañaPartido() {
        Tarjeta card = new Tarjeta();
        card.setLayout(new BorderLayout(0, 12));

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel lblTit = new JLabel("Inscriptos al partido");
        lblTit.setFont(Tema.FUENTE_TITULO);
        lblTit.setForeground(Tema.TEXTO_PRIMARIO);
        JLabel lblSub = new JLabel("Verde = ESTÁNDAR (plaza asegurada)  ·  Ámbar = SOLIDARIO (puede ser desplazado)");
        lblSub.setFont(Tema.FUENTE_PEQUEÑA);
        lblSub.setForeground(Tema.TEXTO_SECUNDARIO);
        JPanel titBlock = new JPanel();
        titBlock.setLayout(new BoxLayout(titBlock, BoxLayout.Y_AXIS));
        titBlock.setOpaque(false);
        titBlock.add(lblTit);
        titBlock.add(lblSub);

        header.add(titBlock, BorderLayout.WEST);

        // Acciones
        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        acciones.setOpaque(false);
        BotonPrimario btnAdd = new BotonPrimario("+  Inscribir");
        BotonSecundario btnBaja = new BotonSecundario("—  Bajar");
        BotonSecundario btnAusencia = new BotonSecundario("Ausencia");
        btnAdd.addActionListener(e -> accionAgregarJugadorAPartido());
        btnBaja.addActionListener(e -> accionBajarJugador());
        btnAusencia.addActionListener(e -> accionRegistrarAusencia());
        acciones.add(btnAusencia);
        acciones.add(btnBaja);
        acciones.add(btnAdd);
        header.add(acciones, BorderLayout.EAST);

        // Lista
        JList<Inscripcion> lista = new JList<>(modeloInscripciones);
        lista.setBackground(Tema.FONDO_PANEL_ALT);
        lista.setFont(Tema.FUENTE_BASE);
        lista.setFixedCellHeight(48);
        lista.setCellRenderer(new RendererInscripcion());

        JScrollPane scroll = new JScrollPane(lista);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(Tema.FONDO_PANEL_ALT);

        card.add(header, BorderLayout.NORTH);
        card.add(scroll, BorderLayout.CENTER);

        return wrapEnPanel(card);
    }

    private void accionAgregarJugadorAPartido() {
        if (sistema.getPartidoActual() == null) {
            panelNotis.agregarMensajeError("Primero debe crear un partido.");
            return;
        }
        // Sólo jugadores no inscriptos
        List<Jugador> disponibles = new ArrayList<>();
        for (Jugador j : sistema.getJugadores()) {
            if (!sistema.getPartidoActual().estaInscripto(j)) disponibles.add(j);
        }
        if (disponibles.isEmpty()) {
            panelNotis.agregarMensajeError("No hay jugadores disponibles para inscribir.");
            return;
        }
        JComboBox<Jugador> cmbJugador = comboBox(disponibles.toArray(new Jugador[0]),
                disponibles.get(0));
        JComboBox<FormaParticipacion> cmbForma = comboBox(FormaParticipacion.values(),
                FormaParticipacion.ESTANDAR);

        JPanel form = formGrid(
                "Jugador",  cmbJugador,
                "Forma",    cmbForma
        );

        int res = JOptionPane.showConfirmDialog(this, form, "Inscribir jugador",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (res == JOptionPane.OK_OPTION) {
            try {
                sistema.agregarJugadorAPartidoActual(
                        (Jugador) cmbJugador.getSelectedItem(),
                        (FormaParticipacion) cmbForma.getSelectedItem());
                panelNotis.agregarMensajeExito("Inscripción exitosa.");
                actualizarTodaLaUI();
            } catch (PartidoException ex) {
                panelNotis.agregarMensajeError(ex.getMessage());
            }
        }
    }

    private void accionBajarJugador() {
        Partido p = sistema.getPartidoActual();
        if (p == null || p.getInscripciones().isEmpty()) {
            panelNotis.agregarMensajeError("No hay inscriptos para dar de baja.");
            return;
        }
        List<Jugador> inscriptos = new ArrayList<>();
        for (Inscripcion i : p.getInscripciones()) inscriptos.add(i.getJugador());
        JComboBox<Jugador> cmbJugador = comboBox(inscriptos.toArray(new Jugador[0]),
                inscriptos.get(0));

        List<Jugador> disponibles = new ArrayList<>();
        disponibles.add(null); // null = sin suplente
        for (Jugador j : sistema.getJugadores()) {
            if (!p.estaInscripto(j)) disponibles.add(j);
        }
        JComboBox<Jugador> cmbSuplente = new JComboBox<>(disponibles.toArray(new Jugador[0]));
        estiloComboBox(cmbSuplente);
        cmbSuplente.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                    int index, boolean isSelected, boolean cellHasFocus) {
                Component c = super.getListCellRendererComponent(list,
                        value == null ? "(sin suplente · genera infracción)" : value,
                        index, isSelected, cellHasFocus);
                c.setForeground(value == null ? Tema.ACENTO_PELIGRO : Tema.TEXTO_PRIMARIO);
                return c;
            }
        });

        JPanel form = formGrid(
                "Jugador",   cmbJugador,
                "Suplente",  cmbSuplente
        );

        int res = JOptionPane.showConfirmDialog(this, form, "Dar de baja",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (res == JOptionPane.OK_OPTION) {
            try {
                sistema.bajarJugadorDePartidoActual(
                        (Jugador) cmbJugador.getSelectedItem(),
                        (Jugador) cmbSuplente.getSelectedItem());
                panelNotis.agregarMensajeExito("Baja registrada.");
                actualizarTodaLaUI();
            } catch (PartidoException ex) {
                panelNotis.agregarMensajeError(ex.getMessage());
            }
        }
    }

    private void accionRegistrarAusencia() {
        Partido p = sistema.getPartidoActual();
        if (p == null || p.getInscripciones().isEmpty()) {
            panelNotis.agregarMensajeError("No hay inscriptos.");
            return;
        }
        List<Jugador> inscriptos = new ArrayList<>();
        for (Inscripcion i : p.getInscripciones()) inscriptos.add(i.getJugador());
        JComboBox<Jugador> cmb = comboBox(inscriptos.toArray(new Jugador[0]), inscriptos.get(0));

        JPanel form = formGrid("Jugador ausente", cmb);
        int res = JOptionPane.showConfirmDialog(this, form, "Registrar ausencia",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res == JOptionPane.OK_OPTION) {
            try {
                sistema.registrarAusencia((Jugador) cmb.getSelectedItem());
                panelNotis.agregarMensajeExito("Ausencia registrada. Se generó infracción.");
                actualizarTodaLaUI();
            } catch (PartidoException ex) {
                panelNotis.agregarMensajeError(ex.getMessage());
            }
        }
    }

    // =====================================================================
    // PESTAÑA 3: EQUIPOS
    // =====================================================================

    private JComponent crearPestañaEquipos() {
        JPanel root = new JPanel(new BorderLayout(0, 12));
        root.setBackground(Tema.FONDO_PRINCIPAL);
        root.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        // Toolbar superior con selectores
        Tarjeta toolbar = new Tarjeta();
        toolbar.setLayout(new BoxLayout(toolbar, BoxLayout.X_AXIS));
        toolbar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));
        toolbar.setPreferredSize(new Dimension(0, 64));

        JLabel lblAlg = new JLabel("Algoritmo:");
        lblAlg.setForeground(Tema.TEXTO_SECUNDARIO);
        lblAlg.setFont(Tema.FUENTE_NEGRITA);
        JComboBox<String> cmbAlg = comboBox(
                new String[]{"Par / Impar", "Alternado (1,4,5,8,9 vs 2,3,6,7,10)"},
                "Par / Impar");

        JLabel lblCrit = new JLabel("Criterio:");
        lblCrit.setForeground(Tema.TEXTO_SECUNDARIO);
        lblCrit.setFont(Tema.FUENTE_NEGRITA);
        JComboBox<String> cmbCrit = comboBox(
                new String[]{"Promedio histórico", "Promedio del último partido"},
                "Promedio histórico");

        BotonPrimario btnGenerar = new BotonPrimario("Generar");
        btnGenerar.setPreferredSize(new Dimension(120, 36));
        btnGenerar.setMinimumSize(new Dimension(120, 36));
        btnGenerar.setMaximumSize(new Dimension(120, 36));
        btnGenerar.addActionListener(e -> {
            try {
                IAlgoritmoArmado alg = cmbAlg.getSelectedIndex() == 0
                        ? new AlgoritmoParImpar() : new AlgoritmoAlternado();
                ICriterioOrdenamiento crit = cmbCrit.getSelectedIndex() == 0
                        ? new CriterioPromedioHistorico(sistema.getPartidos())
                        : new CriterioUltimoPartido(sistema.getPartidos());
                sistema.generarEquipos(alg, crit);
                panelNotis.agregarMensajeExito("Equipos generados con " +
                        cmbAlg.getSelectedItem() + " / " + cmbCrit.getSelectedItem());
                actualizarTodaLaUI();
            } catch (PartidoException ex) {
                panelNotis.agregarMensajeError(ex.getMessage());
            }
        });

        BotonSecundario btnMover = new BotonSecundario("Mover");
        btnMover.setPreferredSize(new Dimension(110, 36));
        btnMover.setMinimumSize(new Dimension(110, 36));
        btnMover.setMaximumSize(new Dimension(110, 36));
        btnMover.setToolTipText("Mover jugador de un equipo a otro");
        btnMover.addActionListener(e -> accionMoverJugador());

        cmbAlg.setMaximumSize(new Dimension(150, 30));
        cmbCrit.setMaximumSize(new Dimension(150, 30));

        toolbar.add(lblAlg);
        toolbar.add(Box.createHorizontalStrut(6));
        toolbar.add(cmbAlg);
        toolbar.add(Box.createHorizontalStrut(14));
        toolbar.add(lblCrit);
        toolbar.add(Box.createHorizontalStrut(6));
        toolbar.add(cmbCrit);
        toolbar.add(Box.createHorizontalGlue());
        toolbar.add(btnMover);
        toolbar.add(Box.createHorizontalStrut(8));
        toolbar.add(btnGenerar);

        root.add(toolbar, BorderLayout.NORTH);

        // Cancha
        Tarjeta canchaCard = new Tarjeta();
        canchaCard.setLayout(new BorderLayout());

        JPanel canchaHeader = new JPanel(new GridLayout(1, 2));
        canchaHeader.setOpaque(false);
        JLabel lblA = new JLabel("● EQUIPO A", SwingConstants.LEFT);
        lblA.setForeground(Tema.EQUIPO_A);
        lblA.setFont(new Font("Segoe UI", Font.BOLD, 16));
        JLabel lblB = new JLabel("EQUIPO B ●", SwingConstants.RIGHT);
        lblB.setForeground(Tema.EQUIPO_B);
        lblB.setFont(new Font("Segoe UI", Font.BOLD, 16));
        canchaHeader.add(lblA);
        canchaHeader.add(lblB);
        canchaHeader.setBorder(BorderFactory.createEmptyBorder(4, 12, 8, 12));

        canchaCard.add(canchaHeader, BorderLayout.NORTH);
        canchaCard.add(panelCancha, BorderLayout.CENTER);

        root.add(canchaCard, BorderLayout.CENTER);
        return root;
    }

    private void accionMoverJugador() {
        Partido p = sistema.getPartidoActual();
        if (p == null || p.getEquipoA() == null) {
            panelNotis.agregarMensajeError("Primero genere los equipos.");
            return;
        }
        List<Jugador> todos = new ArrayList<>();
        todos.addAll(p.getEquipoA().getJugadores());
        todos.addAll(p.getEquipoB().getJugadores());
        if (todos.isEmpty()) return;

        JComboBox<Jugador> cmb = comboBox(todos.toArray(new Jugador[0]), todos.get(0));
        int res = JOptionPane.showConfirmDialog(this,
                formGrid("Jugador a mover", cmb),
                "Mover jugador de equipo",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res == JOptionPane.OK_OPTION) {
            try {
                sistema.moverJugadorDeEquipo((Jugador) cmb.getSelectedItem());
                panelNotis.agregarMensajeExito("Jugador movido.");
                actualizarTodaLaUI();
            } catch (PartidoException ex) {
                panelNotis.agregarMensajeError(ex.getMessage());
            }
        }
    }

    // =====================================================================
    // PESTAÑA 4: CALIFICACIONES
    // =====================================================================

    private JComponent crearPestañaCalificaciones() {
        Tarjeta card = new Tarjeta();
        card.setLayout(new BorderLayout(0, 12));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel lblTit = new JLabel("Calificaciones del partido");
        lblTit.setFont(Tema.FUENTE_TITULO);
        lblTit.setForeground(Tema.TEXTO_PRIMARIO);
        JLabel lblSub = new JLabel("Disponible sólo cuando el partido está CONFIRMADO.");
        lblSub.setFont(Tema.FUENTE_PEQUEÑA);
        lblSub.setForeground(Tema.TEXTO_SECUNDARIO);
        JPanel titBlock = new JPanel();
        titBlock.setLayout(new BoxLayout(titBlock, BoxLayout.Y_AXIS));
        titBlock.setOpaque(false);
        titBlock.add(lblTit);
        titBlock.add(lblSub);

        BotonPrimario btnCalif = new BotonPrimario("⭐  Calificar");
        btnCalif.addActionListener(e -> accionCalificar());

        header.add(titBlock, BorderLayout.WEST);
        header.add(btnCalif, BorderLayout.EAST);

        JList<Calificacion> lista = new JList<>(modeloCalifs);
        lista.setBackground(Tema.FONDO_PANEL_ALT);
        lista.setFont(Tema.FUENTE_BASE);
        lista.setFixedCellHeight(50);
        lista.setCellRenderer(new RendererCalificacion());
        JScrollPane scroll = new JScrollPane(lista);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(Tema.FONDO_PANEL_ALT);

        card.add(header, BorderLayout.NORTH);
        card.add(scroll, BorderLayout.CENTER);

        return wrapEnPanel(card);
    }

    private void accionCalificar() {
        Partido p = sistema.getPartidoActual();
        if (p == null || !p.fueConfirmado()) {
            panelNotis.agregarMensajeError("El partido debe estar CONFIRMADO para calificar.");
            return;
        }
        List<Jugador> participantes = new ArrayList<>();
        for (Inscripcion i : p.getInscripciones()) {
            if (!i.isAusente()) participantes.add(i.getJugador());
        }
        if (participantes.size() < 2) {
            panelNotis.agregarMensajeError("Se necesitan al menos 2 participantes.");
            return;
        }
        JComboBox<Jugador> cmbCalifica = comboBox(participantes.toArray(new Jugador[0]),
                participantes.get(0));
        JComboBox<Jugador> cmbCalificado = comboBox(participantes.toArray(new Jugador[0]),
                participantes.get(1));
        JSpinner spNota = new JSpinner(new SpinnerNumberModel(8, 1, 10, 1));
        spNota.getEditor().getComponent(0).setBackground(Tema.FONDO_PANEL_ALT);
        ((JSpinner.DefaultEditor) spNota.getEditor()).getTextField()
                .setForeground(Tema.TEXTO_PRIMARIO);
        JTextArea txtCritica = new JTextArea(3, 20);
        txtCritica.setBackground(Tema.FONDO_PANEL_ALT);
        txtCritica.setForeground(Tema.TEXTO_PRIMARIO);
        txtCritica.setCaretColor(Tema.TEXTO_PRIMARIO);
        txtCritica.setLineWrap(true);
        txtCritica.setWrapStyleWord(true);
        JScrollPane scrollCritica = new JScrollPane(txtCritica);
        scrollCritica.setPreferredSize(new Dimension(280, 80));

        JPanel form = formGrid(
                "Calificador",  cmbCalifica,
                "Calificado",   cmbCalificado,
                "Nota (1-10)",  spNota,
                "Crítica",      scrollCritica
        );

        int res = JOptionPane.showConfirmDialog(this, form, "Calificar jugador",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res == JOptionPane.OK_OPTION) {
            try {
                Jugador cf = (Jugador) cmbCalifica.getSelectedItem();
                Jugador cd = (Jugador) cmbCalificado.getSelectedItem();
                if (cf == cd) {
                    panelNotis.agregarMensajeError("No puede calificarse a sí mismo.");
                    return;
                }
                sistema.calificarJugador(cf, cd, (int) spNota.getValue(), txtCritica.getText().trim());
                panelNotis.agregarMensajeExito("Calificación registrada.");
                actualizarTodaLaUI();
            } catch (PartidoException ex) {
                panelNotis.agregarMensajeError(ex.getMessage());
            }
        }
    }

    // =====================================================================
    // PESTAÑA 5: INFRACCIONES
    // =====================================================================

    private final DefaultListModel<Jugador> modeloJugadoresInfraccion = new DefaultListModel<>();

    private JComponent crearPestañaInfracciones() {
        Tarjeta card = new Tarjeta();
        card.setLayout(new BorderLayout(0, 12));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel lblTit = new JLabel("Infracciones y penalizaciones");
        lblTit.setFont(Tema.FUENTE_TITULO);
        lblTit.setForeground(Tema.TEXTO_PRIMARIO);
        JLabel lblSub = new JLabel("Penalizado = 2 o más infracciones en los últimos 10 partidos.");
        lblSub.setFont(Tema.FUENTE_PEQUEÑA);
        lblSub.setForeground(Tema.TEXTO_SECUNDARIO);
        JPanel titBlock = new JPanel();
        titBlock.setLayout(new BoxLayout(titBlock, BoxLayout.Y_AXIS));
        titBlock.setOpaque(false);
        titBlock.add(lblTit);
        titBlock.add(lblSub);

        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        acciones.setOpaque(false);
        BotonPrimario btnSanc = new BotonPrimario("!  Sancionar",
                Tema.ACENTO_PELIGRO, Tema.ACENTO_PELIGRO.darker());
        BotonSecundario btnQuitar = new BotonSecundario("Quitar infracción");
        btnSanc.addActionListener(e -> accionSancionar());
        btnQuitar.addActionListener(e -> accionQuitarInfraccion());
        acciones.add(btnQuitar);
        acciones.add(btnSanc);

        header.add(titBlock, BorderLayout.WEST);
        header.add(acciones, BorderLayout.EAST);

        JList<Jugador> lista = new JList<>(modeloJugadoresInfraccion);
        lista.setBackground(Tema.FONDO_PANEL_ALT);
        lista.setFont(Tema.FUENTE_BASE);
        lista.setFixedCellHeight(60);
        lista.setCellRenderer(new RendererInfraccion());

        JScrollPane scroll = new JScrollPane(lista);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(Tema.FONDO_PANEL_ALT);

        card.add(header, BorderLayout.NORTH);
        card.add(scroll, BorderLayout.CENTER);
        return wrapEnPanel(card);
    }

    private void accionSancionar() {
        if (sistema.getJugadores().isEmpty()) {
            panelNotis.agregarMensajeError("No hay jugadores.");
            return;
        }
        JComboBox<Jugador> cmb = comboBox(sistema.getJugadores().toArray(new Jugador[0]),
                sistema.getJugadores().get(0));
        int res = JOptionPane.showConfirmDialog(this,
                formGrid("Jugador a sancionar", cmb),
                "Aplicar sanción",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res == JOptionPane.OK_OPTION) {
            sistema.sancionarJugador((Jugador) cmb.getSelectedItem());
            panelNotis.agregarMensajeExito("Sanción aplicada a " + cmb.getSelectedItem());
            actualizarTodaLaUI();
        }
    }

    private void accionQuitarInfraccion() {
        if (sistema.getJugadores().isEmpty()) return;
        JComboBox<Jugador> cmb = comboBox(sistema.getJugadores().toArray(new Jugador[0]),
                sistema.getJugadores().get(0));
        int r1 = JOptionPane.showConfirmDialog(this,
                formGrid("Jugador", cmb), "Quitar infracción",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (r1 != JOptionPane.OK_OPTION) return;
        Jugador j = (Jugador) cmb.getSelectedItem();
        List<Infraccion> infs = j.getInfracciones();
        if (infs.isEmpty()) {
            panelNotis.agregarMensajeError(j.getNombre() + " no tiene infracciones.");
            return;
        }
        JComboBox<Infraccion> cmbI = comboBox(infs.toArray(new Infraccion[0]), infs.get(0));
        int r2 = JOptionPane.showConfirmDialog(this,
                formGrid("Infracción", cmbI), "Quitar infracción",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (r2 == JOptionPane.OK_OPTION) {
            sistema.quitarInfraccion(j, (Infraccion) cmbI.getSelectedItem());
            panelNotis.agregarMensajeExito("Infracción removida.");
            actualizarTodaLaUI();
        }
    }

    // =====================================================================
    // ACCIONES DE CICLO DE VIDA
    // =====================================================================

    private void accionCrearPartido() {
        if (sistema.getPartidoActual() != null && !sistema.getPartidoActual().fueConfirmado()) {
            int res = JOptionPane.showConfirmDialog(this,
                    "Ya hay un partido en construcción. ¿Continuar de todos modos?",
                    "Confirmar", JOptionPane.YES_NO_OPTION);
            if (res != JOptionPane.YES_OPTION) return;
        }
        JSpinner sp = new JSpinner(new SpinnerNumberModel(7, 0, 365, 1));
        int res = JOptionPane.showConfirmDialog(this,
                formGrid("Días hasta el partido", sp),
                "Crear nuevo partido",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res == JOptionPane.OK_OPTION) {
            try {
                LocalDateTime fecha = LocalDateTime.now().plusDays((int) sp.getValue());
                sistema.crearPartido(fecha);
                panelNotis.agregarMensajeExito("Partido creado para el " + fecha.format(fmt));
                actualizarTodaLaUI();
            } catch (PartidoException ex) {
                panelNotis.agregarMensajeError(ex.getMessage());
            }
        }
    }

    private void accionMarcarJugado() {
        try {
            sistema.marcarPartidoActualComoJugado();
            panelNotis.agregarMensajeExito("Partido marcado como JUGADO.");
            actualizarTodaLaUI();
        } catch (PartidoException ex) {
            panelNotis.agregarMensajeError(ex.getMessage());
        }
    }

    private void accionConfirmarPartido() {
        try {
            sistema.confirmarPartidoActual();
            panelNotis.agregarMensajeExito("Partido CONFIRMADO. Ya pueden calificar.");
            actualizarTodaLaUI();
        } catch (PartidoException ex) {
            panelNotis.agregarMensajeError(ex.getMessage());
        }
    }

    // =====================================================================
    // ACTUALIZACIÓN DE LA UI
    // =====================================================================

    private void actualizarTodaLaUI() {
        // Modelos de listas
        modeloJugadores.clear();
        for (Jugador j : sistema.getJugadores()) modeloJugadores.addElement(j);

        modeloJugadoresInfraccion.clear();
        for (Jugador j : sistema.getJugadores()) modeloJugadoresInfraccion.addElement(j);

        Partido p = sistema.getPartidoActual();
        modeloInscripciones.clear();
        modeloCalifs.clear();

        if (p != null) {
            for (Inscripcion i : p.getInscripciones()) modeloInscripciones.addElement(i);
            for (Calificacion c : p.getCalificaciones()) modeloCalifs.addElement(c);
            panelCancha.mostrarEquipos(p.getEquipoA(), p.getEquipoB());
            panelEstado.actualizar(p.getEstado());

            lblPartidoInfo.setText("Partido del " + p.getFecha().format(fmt));
            int inscriptos = p.getInscripciones().size();
            lblCupo.setText(inscriptos + " / 10");
            if (inscriptos >= 10) lblCupo.setForeground(Tema.ACENTO_SECUNDARIO);
            else if (inscriptos >= 8) lblCupo.setForeground(Tema.ACENTO_PRIMARIO);
            else lblCupo.setForeground(Tema.TEXTO_SECUNDARIO);
        } else {
            panelCancha.mostrarEquipos(null, null);
            panelEstado.actualizar(null);
            lblPartidoInfo.setText("Sin partido activo");
            lblCupo.setText("0 / 10");
            lblCupo.setForeground(Tema.TEXTO_SECUNDARIO);
        }

        // Estado de botones del ciclo de vida
        btnCrearPartido.setEnabled(p == null || p.fueConfirmado());
        btnMarcarJugado.setEnabled(p != null && p.getEstado() == EstadoPartido.EN_ARMADO);
        btnConfirmar.setEnabled(p != null && p.getEstado() == EstadoPartido.JUGADO
                && p.getEquipoA() != null && p.getEquipoB() != null);
    }

    // =====================================================================
    // DATOS DE EJEMPLO
    // =====================================================================

    private void cargarDatosDeEjemplo() {
        Jugador[] iniciales = {
                new Jugador("Lionel",    "lio@mail.com",  ModoSuscripcion.FRECUENTE),
                new Jugador("Sergio",    "ser@mail.com",  ModoSuscripcion.FRECUENTE),
                new Jugador("Angel",     "ang@mail.com",  ModoSuscripcion.FRECUENTE),
                new Jugador("Rodrigo",   "rod@mail.com",  ModoSuscripcion.FRECUENTE),
                new Jugador("Enzo",      "enz@mail.com",  ModoSuscripcion.FRECUENTE),
                new Jugador("Julian",    "jul@mail.com",  ModoSuscripcion.FRECUENTE),
                new Jugador("Cristian",  "cri@mail.com",  ModoSuscripcion.FRECUENTE),
                new Jugador("Alexis",    "ale@mail.com",  ModoSuscripcion.FRECUENTE),
                new Jugador("Emiliano",  "emi@mail.com",  ModoSuscripcion.FRECUENTE,
                                                          FormaParticipacion.SOLIDARIO),
                new Jugador("Paulo",     "pau@mail.com",  ModoSuscripcion.OCASIONAL),
                new Jugador("Lautaro",   "lau@mail.com",  ModoSuscripcion.OCASIONAL),
                new Jugador("Nicolas",   "nic@mail.com",  ModoSuscripcion.OCASIONAL),
        };
        for (Jugador j : iniciales) sistema.registrarJugador(j);
    }

    // =====================================================================
    // AYUDA
    // =====================================================================

    private void mostrarAyuda() {
        String html = "<html><body style='width:380px; font-family:Segoe UI;'>"
                + "<h2 style='color:#00D26A;'>Cómo usar el sistema</h2>"
                + "<ol>"
                + "<li><b>Comunidad</b> · Registre jugadores. Vienen 12 precargados.</li>"
                + "<li><b>Crear partido</b> · Botón en la barra inferior. Los frecuentes se inscriben solos.</li>"
                + "<li><b>Partido</b> · Inscriba ocasionales, dé bajas, registre ausencias.</li>"
                + "<li><b>Equipos</b> · Elija algoritmo y criterio, genere y mueva jugadores manualmente si lo desea.</li>"
                + "<li><b>Marcar jugado</b> y luego <b>Confirmar</b>.</li>"
                + "<li><b>Calificaciones</b> · Disponibles tras confirmar.</li>"
                + "<li><b>Infracciones</b> · Sancione o quite infracciones. 2 en 10 partidos = penalizado.</li>"
                + "</ol>"
                + "<p style='color:#8E9BA8;'><b>Tip:</b> agregue jugadores hasta superar los 10 — verá cómo se desplaza al solidario más antiguo.</p>"
                + "</body></html>";
        JOptionPane.showMessageDialog(this, html, "Ayuda",
                JOptionPane.INFORMATION_MESSAGE);
    }

    // =====================================================================
    // UTILIDADES UI
    // =====================================================================

    private JPanel wrapEnPanel(JComponent comp) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(Tema.FONDO_PRINCIPAL);
        p.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        p.add(comp, BorderLayout.CENTER);
        return p;
    }

    private JTextField textField() {
        JTextField t = new JTextField();
        t.setBackground(Tema.FONDO_PANEL_ALT);
        t.setForeground(Tema.TEXTO_PRIMARIO);
        t.setCaretColor(Tema.TEXTO_PRIMARIO);
        t.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Tema.BORDE),
                BorderFactory.createEmptyBorder(6, 8, 6, 8)));
        t.setFont(Tema.FUENTE_BASE);
        return t;
    }

    private <T> JComboBox<T> comboBox(T[] valores, T seleccionado) {
        JComboBox<T> cmb = new JComboBox<>(valores);
        if (seleccionado != null) cmb.setSelectedItem(seleccionado);
        estiloComboBox(cmb);
        return cmb;
    }

    private void estiloComboBox(JComboBox<?> cmb) {
        cmb.setBackground(Tema.FONDO_PANEL_ALT);
        cmb.setForeground(Tema.TEXTO_PRIMARIO);
        cmb.setFont(Tema.FUENTE_BASE);
    }

    private JPanel formGrid(Object... pares) {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(Tema.FONDO_PANEL);
        p.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 6, 6, 6);
        c.anchor = GridBagConstraints.WEST;
        for (int i = 0; i < pares.length; i += 2) {
            c.gridx = 0; c.gridy = i / 2;
            c.fill = GridBagConstraints.NONE;
            c.weightx = 0;
            JLabel l = new JLabel((String) pares[i]);
            l.setForeground(Tema.TEXTO_SECUNDARIO);
            l.setFont(Tema.FUENTE_NEGRITA);
            p.add(l, c);
            c.gridx = 1;
            c.fill = GridBagConstraints.HORIZONTAL;
            c.weightx = 1;
            p.add((Component) pares[i + 1], c);
        }
        return p;
    }

    // =====================================================================
    // RENDERERS
    // =====================================================================

    private class RendererJugadorComunidad extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value,
                int index, boolean isSelected, boolean cellHasFocus) {
            Jugador j = (Jugador) value;
            JPanel p = new JPanel(new BorderLayout(12, 0));
            p.setBackground(isSelected ? Tema.FONDO_PANEL : Tema.FONDO_PANEL_ALT);
            p.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));

            JLabel avatar = new JLabel(String.valueOf(j.getNombre().charAt(0)));
            avatar.setOpaque(true);
            avatar.setBackground(colorParaJugador(j));
            avatar.setForeground(Color.WHITE);
            avatar.setFont(new Font("Segoe UI", Font.BOLD, 16));
            avatar.setHorizontalAlignment(SwingConstants.CENTER);
            avatar.setPreferredSize(new Dimension(36, 36));
            avatar.setBorder(BorderFactory.createEmptyBorder());

            JPanel info = new JPanel();
            info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
            info.setOpaque(false);
            JLabel ln = new JLabel(j.getNombre());
            ln.setForeground(Tema.TEXTO_PRIMARIO);
            ln.setFont(Tema.FUENTE_NEGRITA);
            JLabel le = new JLabel(j.getEmail());
            le.setForeground(Tema.TEXTO_SECUNDARIO);
            le.setFont(Tema.FUENTE_PEQUEÑA);
            info.add(ln);
            info.add(le);

            JPanel badges = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
            badges.setOpaque(false);
            badges.add(new Componentes.Badge(j.getModoSuscripcion().name(),
                    j.getModoSuscripcion() == ModoSuscripcion.FRECUENTE
                            ? Tema.ACENTO_INFO : Tema.TEXTO_TENUE));
            if (j.estaPenalizado(sistema.obtenerUltimos10Partidos())) {
                badges.add(new Componentes.Badge("PENALIZADO", Tema.ESTADO_PENALIZADO));
            }

            p.add(avatar, BorderLayout.WEST);
            p.add(info, BorderLayout.CENTER);
            p.add(badges, BorderLayout.EAST);
            return p;
        }
    }

    private class RendererInscripcion extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value,
                int index, boolean isSelected, boolean cellHasFocus) {
            Inscripcion i = (Inscripcion) value;
            JPanel p = new JPanel(new BorderLayout(12, 0));
            Color colorForma = i.esEstandar() ? Tema.ESTADO_ESTANDAR : Tema.ESTADO_SOLIDARIO;
            p.setBackground(isSelected ? Tema.FONDO_PANEL : Tema.FONDO_PANEL_ALT);
            p.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 4, 0, 0, colorForma),
                    BorderFactory.createEmptyBorder(8, 16, 8, 16)));

            JLabel num = new JLabel("#" + (index + 1));
            num.setForeground(Tema.TEXTO_TENUE);
            num.setFont(Tema.FUENTE_MONO);

            JLabel nombre = new JLabel("  " + i.getJugador().getNombre());
            nombre.setForeground(Tema.TEXTO_PRIMARIO);
            nombre.setFont(Tema.FUENTE_NEGRITA);

            JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
            left.setOpaque(false);
            left.add(num);
            left.add(nombre);

            JPanel badges = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
            badges.setOpaque(false);
            badges.add(new Componentes.Badge(i.getForma().name(), colorForma));
            if (i.isAusente()) {
                badges.add(new Componentes.Badge("AUSENTE", Tema.ESTADO_AUSENTE));
            }

            p.add(left, BorderLayout.WEST);
            p.add(badges, BorderLayout.EAST);
            return p;
        }
    }

    private class RendererCalificacion extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value,
                int index, boolean isSelected, boolean cellHasFocus) {
            Calificacion c = (Calificacion) value;
            JPanel p = new JPanel(new BorderLayout(12, 0));
            p.setBackground(isSelected ? Tema.FONDO_PANEL : Tema.FONDO_PANEL_ALT);
            p.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));

            JLabel nota = new JLabel(String.valueOf(c.getNota()));
            nota.setForeground(notaColor(c.getNota()));
            nota.setFont(new Font("Segoe UI", Font.BOLD, 24));
            nota.setHorizontalAlignment(SwingConstants.CENTER);
            nota.setPreferredSize(new Dimension(48, 28));

            JPanel texto = new JPanel();
            texto.setLayout(new BoxLayout(texto, BoxLayout.Y_AXIS));
            texto.setOpaque(false);
            JLabel l1 = new JLabel(c.getCalificador().getNombre() + " → " + c.getCalificado().getNombre());
            l1.setForeground(Tema.TEXTO_PRIMARIO);
            l1.setFont(Tema.FUENTE_NEGRITA);
            JLabel l2 = new JLabel("\"" + c.getCritica() + "\"");
            l2.setForeground(Tema.TEXTO_SECUNDARIO);
            l2.setFont(Tema.FUENTE_PEQUEÑA);
            texto.add(l1);
            texto.add(l2);

            p.add(nota, BorderLayout.WEST);
            p.add(texto, BorderLayout.CENTER);
            return p;
        }
        private Color notaColor(int n) {
            if (n >= 8) return Tema.ACENTO_PRIMARIO;
            if (n >= 5) return Tema.ACENTO_SECUNDARIO;
            return Tema.ACENTO_PELIGRO;
        }
    }

    private class RendererInfraccion extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value,
                int index, boolean isSelected, boolean cellHasFocus) {
            Jugador j = (Jugador) value;
            JPanel p = new JPanel(new BorderLayout(12, 0));
            p.setBackground(isSelected ? Tema.FONDO_PANEL : Tema.FONDO_PANEL_ALT);
            p.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));

            int cant = j.getInfracciones().size();
            boolean pen = j.estaPenalizado(sistema.obtenerUltimos10Partidos());

            JLabel num = new JLabel(String.valueOf(cant));
            num.setForeground(pen ? Tema.ESTADO_PENALIZADO
                                  : (cant > 0 ? Tema.ACENTO_SECUNDARIO : Tema.TEXTO_TENUE));
            num.setFont(new Font("Segoe UI", Font.BOLD, 28));
            num.setHorizontalAlignment(SwingConstants.CENTER);
            num.setPreferredSize(new Dimension(60, 30));

            JPanel info = new JPanel();
            info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
            info.setOpaque(false);
            JLabel ln = new JLabel(j.getNombre());
            ln.setForeground(Tema.TEXTO_PRIMARIO);
            ln.setFont(Tema.FUENTE_NEGRITA);
            String desc = cant == 0 ? "Sin infracciones" : cant + " infracción(es) registradas";
            JLabel ld = new JLabel(desc);
            ld.setForeground(Tema.TEXTO_SECUNDARIO);
            ld.setFont(Tema.FUENTE_PEQUEÑA);
            info.add(ln);
            info.add(ld);

            JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            right.setOpaque(false);
            if (pen) {
                right.add(new Componentes.Badge("PENALIZADO", Tema.ESTADO_PENALIZADO));
            } else if (cant >= 1) {
                right.add(new Componentes.Badge("CON INFRACCIONES", Tema.ACENTO_SECUNDARIO));
            }

            p.add(num, BorderLayout.WEST);
            p.add(info, BorderLayout.CENTER);
            p.add(right, BorderLayout.EAST);
            return p;
        }
    }

    // Genera un color determinístico para el avatar según el nombre
    private Color colorParaJugador(Jugador j) {
        Color[] paleta = {
                Tema.ACENTO_PRIMARIO, Tema.ACENTO_INFO, Tema.ACENTO_SECUNDARIO,
                new Color(0xB66DFF), new Color(0xFF6B9D), new Color(0x4FD1C5),
                new Color(0xFF9F43), new Color(0x6C5CE7), new Color(0xFD79A8)
        };
        return paleta[Math.abs(j.getNombre().hashCode()) % paleta.length];
    }
}
