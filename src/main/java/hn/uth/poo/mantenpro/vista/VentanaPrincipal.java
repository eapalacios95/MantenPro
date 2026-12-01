package hn.uth.poo.mantenpro.vista;

import hn.uth.poo.mantenpro.conexion.ConexionSQLite;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.event.KeyEvent;
import java.beans.PropertyVetoException;
import java.io.File;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;
import javax.swing.BorderFactory;
import javax.swing.JDesktopPane;
import javax.swing.JFrame;
import javax.swing.JInternalFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.KeyStroke;
import java.awt.event.InputEvent;

/**
 * Ventana principal MDI: JFrame con JDesktopPane y JMenuBar.
 * Cada módulo se abre en su propio JInternalFrame; si ya está abierto solo se trae al frente.
 */
public class VentanaPrincipal extends JFrame {

    private final JDesktopPane escritorio = new JDesktopPane() {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            g.setColor(new Color(255, 255, 255, 60));
            g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 54));
            g.drawString("MantenPro", getWidth() - 360, getHeight() - 60);
        }
    };
    /** Una sola instancia abierta por tipo de ventana (Map por clase). */
    private final Map<Class<?>, JInternalFrame> abiertas = new HashMap<>();

    public VentanaPrincipal() {
        super("MantenPro - Combustibles del Atlántico");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1200, 760);
        setLocationRelativeTo(null);
        escritorio.setBackground(UtilVista.AZUL);

        setJMenuBar(crearMenu());
        add(escritorio, BorderLayout.CENTER);

        JLabel barraEstado = new JLabel("Base de datos: " + new File(ConexionSQLite.getRutaArchivo()).getAbsolutePath());
        barraEstado.setBorder(BorderFactory.createEmptyBorder(3, 8, 3, 8));
        add(barraEstado, BorderLayout.SOUTH);
    }

    private JMenuBar crearMenu() {
        JMenuBar barra = new JMenuBar();

        JMenu archivo = new JMenu("Archivo");
        archivo.add(item("Salir", KeyEvent.VK_Q, () -> System.exit(0)));

        JMenu catalogos = new JMenu("Catálogos");
        catalogos.add(item("Técnicos", KeyEvent.VK_1, () -> abrir(TecnicosFrame.class, TecnicosFrame::new)));
        catalogos.add(item("Estaciones", KeyEvent.VK_2, () -> abrir(EstacionesFrame.class, EstacionesFrame::new)));
        catalogos.add(item("Equipos", KeyEvent.VK_3, () -> abrir(EquiposFrame.class, EquiposFrame::new)));

        JMenu tickets = new JMenu("Tickets");
        tickets.add(item("Gestión de tickets", KeyEvent.VK_4, () -> abrir(TicketsFrame.class, TicketsFrame::new)));

        JMenu integracion = new JMenu("Integración REST");
        integracion.add(item("Clima de la estación", KeyEvent.VK_5, () -> abrir(ClimaFrame.class, ClimaFrame::new)));
        integracion.add(item("Publicar informe de cierre", KeyEvent.VK_6,
                () -> abrir(PublicacionFrame.class, PublicacionFrame::new)));

        JMenu ventana = new JMenu("Ventana");
        ventana.add(item("Cascada", 0, this::cascada));
        ventana.add(item("Cerrar todas", 0, () -> {
            for (JInternalFrame f : escritorio.getAllFrames()) f.dispose();
        }));

        JMenu ayuda = new JMenu("Ayuda");
        ayuda.add(item("Acerca de MantenPro", 0, () -> Mensajes.info(this,
                "MantenPro 1.0\nGestión de tickets de mantenimiento\nCombustibles del Atlántico\n\n"
                        + "UTH - Programación Orientada a Objetos\nJava SE · Swing · SQLite · Jackson · HttpClient")));

        barra.add(archivo);
        barra.add(catalogos);
        barra.add(tickets);
        barra.add(integracion);
        barra.add(ventana);
        barra.add(ayuda);
        return barra;
    }

    private JMenuItem item(String texto, int tecla, Runnable accion) {
        JMenuItem mi = new JMenuItem(texto);
        if (tecla != 0) {
            mi.setAccelerator(KeyStroke.getKeyStroke(tecla, InputEvent.CTRL_DOWN_MASK));
        }
        mi.addActionListener(e -> accion.run());
        return mi;
    }

    /** Abre la ventana interna o, si ya existe, la trae al frente. */
    private void abrir(Class<? extends MarcoInterno> tipo, Supplier<MarcoInterno> fabrica) {
        JInternalFrame existente = abiertas.get(tipo);
        if (existente == null || existente.isClosed()) {
            MarcoInterno nueva = fabrica.get();
            int n = escritorio.getAllFrames().length;
            nueva.setLocation(20 + 30 * n, 20 + 30 * n);
            escritorio.add(nueva);
            abiertas.put(tipo, nueva);
            nueva.setVisible(true);
            existente = nueva;
        }
        try {
            existente.setIcon(false);
            existente.setSelected(true); // dispara refrescar()
        } catch (PropertyVetoException ignorada) {
            // la ventana no permitió el cambio; no afecta al resto
        }
        existente.toFront();
    }

    private void cascada() {
        int i = 0;
        for (JInternalFrame f : escritorio.getAllFrames()) {
            f.setLocation(20 + 30 * i, 20 + 30 * i);
            f.toFront();
            i++;
        }
    }
}
