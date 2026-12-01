package hn.uth.poo.mantenpro.vista;

import hn.uth.poo.mantenpro.controlador.IntegracionControlador;
import hn.uth.poo.mantenpro.integracion.ClientePublicacion;
import hn.uth.poo.mantenpro.integracion.RespuestaPublicacion;
import hn.uth.poo.mantenpro.modelo.Ticket;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.function.Supplier;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

/** Publica el informe de cierre de un ticket en JSON (POST) y demuestra PUT y DELETE. */
public class PublicacionFrame extends MarcoInterno {

    private final IntegracionControlador controlador = new IntegracionControlador();
    private final JComboBox<Ticket> cboTicket = new JComboBox<>();
    private final JTextArea txtJson = new JTextArea();
    private final JTextArea txtRespuesta = new JTextArea();
    private final JLabel lblCodigo = new JLabel("Sin enviar");
    private final JTextField txtIdRemoto = new JTextField("1", 4);
    private final JButton btnPost = new JButton("Publicar (POST)");
    private final JButton btnPut = new JButton("Actualizar (PUT)");
    private final JButton btnDelete = new JButton("Eliminar (DELETE)");

    public PublicacionFrame() {
        super("Publicar informe de cierre (JSONPlaceholder)", 900, 520);

        JPanel fila1 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        fila1.add(new JLabel("Ticket cerrado:"));
        fila1.add(cboTicket);
        fila1.add(btnPost);
        JPanel fila2 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        fila2.add(new JLabel("ID remoto:"));
        fila2.add(txtIdRemoto);
        fila2.add(btnPut);
        fila2.add(btnDelete);
        fila2.add(new JLabel("<html><i>JSONPlaceholder no guarda datos: PUT/DELETE se prueban sobre los posts 1 a 100.</i></html>"));
        JPanel norte = new JPanel(new BorderLayout());
        norte.add(fila1, BorderLayout.NORTH);
        norte.add(fila2, BorderLayout.SOUTH);

        Font mono = new Font(Font.MONOSPACED, Font.PLAIN, 12);
        txtJson.setFont(mono);
        txtJson.setEditable(false);
        txtRespuesta.setFont(mono);
        txtRespuesta.setEditable(false);
        JScrollPane izq = new JScrollPane(txtJson);
        izq.setBorder(BorderFactory.createTitledBorder("JSON a enviar  →  " + ClientePublicacion.URL_BASE));
        JScrollPane der = new JScrollPane(txtRespuesta);
        der.setBorder(BorderFactory.createTitledBorder("Respuesta del servidor"));
        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, izq, der);
        split.setResizeWeight(0.5);

        lblCodigo.setFont(lblCodigo.getFont().deriveFont(Font.BOLD, 20f));
        lblCodigo.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));

        add(norte, BorderLayout.NORTH);
        add(split, BorderLayout.CENTER);
        add(lblCodigo, BorderLayout.SOUTH);

        cboTicket.addActionListener(e -> ejecutar(this::vistaPrevia));
        // Los datos de la pantalla se leen aquí (hilo de Swing); el envío corre en segundo plano.
        btnPost.addActionListener(e -> {
            Ticket t = (Ticket) cboTicket.getSelectedItem();
            enviar(() -> controlador.publicar(t));
        });
        btnPut.addActionListener(e -> {
            Ticket t = (Ticket) cboTicket.getSelectedItem();
            String id = txtIdRemoto.getText();
            enviar(() -> controlador.actualizar(t, id));
        });
        btnDelete.addActionListener(e -> {
            Ticket t = (Ticket) cboTicket.getSelectedItem();
            String id = txtIdRemoto.getText();
            enviar(() -> controlador.eliminar(t, id));
        });
    }

    @Override
    public void refrescar() {
        UtilVista.llenarCombo(cboTicket, controlador.ticketsCerrados());
        vistaPrevia();
    }

    private void vistaPrevia() {
        Ticket t = (Ticket) cboTicket.getSelectedItem();
        txtJson.setText(t == null ? "No hay tickets CERRADOS. Cierre un ticket primero." : controlador.vistaPrevia(t));
        txtJson.setCaretPosition(0);
    }

    private void enviar(Supplier<RespuestaPublicacion> peticion) {
        if (cboTicket.getSelectedItem() == null) {
            Mensajes.advertencia(this, "No hay tickets cerrados para publicar.");
            return;
        }
        habilitar(false);
        lblCodigo.setForeground(java.awt.Color.DARK_GRAY);
        lblCodigo.setText("Enviando...");
        enSegundoPlano(peticion, r -> {
            lblCodigo.setForeground(UtilVista.VERDE);
            lblCodigo.setText(r.getMetodo() + "  →  HTTP " + r.getCodigoHttp() + " " + textoCodigo(r.getCodigoHttp())
                    + (r.getIdRemoto() != null ? "   (id devuelto: " + r.getIdRemoto() + ")" : ""));
            txtRespuesta.setText(r.getCuerpo().isEmpty() ? "(sin cuerpo)" : r.getCuerpo());
            txtRespuesta.setCaretPosition(0);
        }, () -> {
            habilitar(true);
            if ("Enviando...".equals(lblCodigo.getText())) {
                lblCodigo.setForeground(UtilVista.ROJO);
                lblCodigo.setText("Error: no se completó la solicitud");
            }
        });
    }

    private static String textoCodigo(int codigo) {
        switch (codigo) {
            case 200: return "OK";
            case 201: return "Created";
            case 204: return "No Content";
            default: return "";
        }
    }

    private void habilitar(boolean valor) {
        btnPost.setEnabled(valor);
        btnPut.setEnabled(valor);
        btnDelete.setEnabled(valor);
    }
}
