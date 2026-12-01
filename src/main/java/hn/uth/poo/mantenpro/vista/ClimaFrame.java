package hn.uth.poo.mantenpro.vista;

import hn.uth.poo.mantenpro.controlador.IntegracionControlador;
import hn.uth.poo.mantenpro.integracion.ClienteClima;
import hn.uth.poo.mantenpro.integracion.ClimaActual;
import hn.uth.poo.mantenpro.modelo.Estacion;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;

/** Consulta el clima actual de una estación (GET a Open-Meteo) y avisa si hay lluvia. */
public class ClimaFrame extends MarcoInterno {

    private final IntegracionControlador controlador = new IntegracionControlador();
    private final JComboBox<Estacion> cboEstacion = new JComboBox<>();
    private final JButton btnConsultar = new JButton("Consultar clima");
    private final JLabel lblTemperatura = new JLabel("-- °C");
    private final JLabel lblPrecipitacion = new JLabel("-- mm");
    private final JLabel lblHora = new JLabel(" ");
    private final JLabel lblAlerta = new JLabel(" ");
    private final JLabel lblUrl = new JLabel(" ");
    private final ModeloTabla<ClimaActual> modeloHistorial = new ModeloTabla<ClimaActual>()
            .columna("Hora (API)", ClimaActual::getHora)
            .columna("Temperatura °C", ClimaActual::getTemperatura)
            .columna("Precipitación mm", ClimaActual::getPrecipitacion)
            .columna("Lluvia", c -> c.hayLluvia() ? "Sí" : "No");

    public ClimaFrame() {
        super("Clima de la estación (Open-Meteo)", 620, 460);

        JPanel norte = new JPanel(new FlowLayout(FlowLayout.LEFT));
        norte.add(new JLabel("Estación:"));
        norte.add(cboEstacion);
        norte.add(btnConsultar);
        btnConsultar.addActionListener(e -> consultar());
        cboEstacion.addActionListener(e -> ejecutar(this::cargarHistorial));

        Font grande = lblTemperatura.getFont().deriveFont(Font.BOLD, 28f);
        lblTemperatura.setFont(grande);
        lblPrecipitacion.setFont(grande);
        lblAlerta.setFont(lblAlerta.getFont().deriveFont(Font.BOLD, 15f));
        lblUrl.setFont(lblUrl.getFont().deriveFont(Font.PLAIN, 10f));

        JPanel datos = new JPanel(new GridLayout(2, 2, 10, 4));
        datos.add(new JLabel("Temperatura actual"));
        datos.add(new JLabel("Precipitación actual"));
        datos.add(lblTemperatura);
        datos.add(lblPrecipitacion);

        JPanel resultado = new JPanel(new BorderLayout(4, 4));
        resultado.setBorder(BorderFactory.createTitledBorder("Resultado"));
        resultado.add(datos, BorderLayout.NORTH);
        resultado.add(lblAlerta, BorderLayout.CENTER);
        JPanel pie = new JPanel(new GridLayout(2, 1));
        pie.add(lblHora);
        pie.add(lblUrl);
        resultado.add(pie, BorderLayout.SOUTH);

        JTable tabla = new JTable(modeloHistorial);
        UtilVista.configurarTabla(tabla);
        JScrollPane historial = new JScrollPane(tabla);
        historial.setBorder(BorderFactory.createTitledBorder("Últimas consultas guardadas en SQLite"));

        JPanel centro = new JPanel(new BorderLayout());
        centro.add(resultado, BorderLayout.NORTH);
        centro.add(historial, BorderLayout.CENTER);

        add(norte, BorderLayout.NORTH);
        add(centro, BorderLayout.CENTER);
    }

    @Override
    public void refrescar() {
        UtilVista.llenarCombo(cboEstacion, controlador.estaciones());
        cargarHistorial();
    }

    private void cargarHistorial() {
        Estacion e = (Estacion) cboEstacion.getSelectedItem();
        if (e != null) {
            modeloHistorial.setFilas(controlador.historialClima(e));
        }
    }

    private void consultar() {
        Estacion estacion = (Estacion) cboEstacion.getSelectedItem();
        if (estacion == null) {
            Mensajes.advertencia(this, "Seleccione una estación.");
            return;
        }
        btnConsultar.setEnabled(false);
        btnConsultar.setText("Consultando...");
        lblUrl.setText("GET " + ClienteClima.construirUrl(ClienteClima.URL_BASE, estacion.getLatitud(), estacion.getLongitud()));
        enSegundoPlano(() -> controlador.consultarClima(estacion), clima -> {
            lblTemperatura.setText(String.format("%.1f °C", clima.getTemperatura()));
            lblPrecipitacion.setText(String.format("%.1f mm", clima.getPrecipitacion()));
            lblHora.setText("Hora reportada por la API: " + clima.getHora() + "  |  " + estacion.getNombre());
            if (clima.hayLluvia()) {
                lblAlerta.setForeground(UtilVista.ROJO);
                lblAlerta.setText("⚠ HAY LLUVIA en la estación. Precaución para trabajos a la intemperie.");
            } else {
                lblAlerta.setForeground(UtilVista.VERDE);
                lblAlerta.setText("✔ Sin lluvia en este momento. Condiciones aptas para trabajar.");
            }
            cargarHistorial();
        }, () -> {
            btnConsultar.setEnabled(true);
            btnConsultar.setText("Consultar clima");
        });
    }
}
