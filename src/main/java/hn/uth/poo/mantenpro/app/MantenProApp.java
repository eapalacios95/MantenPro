package hn.uth.poo.mantenpro.app;

import hn.uth.poo.mantenpro.conexion.InicializadorBD;
import hn.uth.poo.mantenpro.excepciones.MantenProException;
import hn.uth.poo.mantenpro.vista.Mensajes;
import hn.uth.poo.mantenpro.vista.VentanaPrincipal;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/** Punto de entrada de MantenPro. */
public final class MantenProApp {

    private MantenProApp() {
    }

    public static void main(String[] args) {
        // Red de seguridad: ningún error inesperado cierra la aplicación sin aviso.
        Thread.setDefaultUncaughtExceptionHandler((hilo, error) -> {
            error.printStackTrace();
            SwingUtilities.invokeLater(() -> Mensajes.error(null, "Error inesperado: " + error.getMessage()));
        });

        SwingUtilities.invokeLater(() -> {
            try {
                for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                    if ("Nimbus".equals(info.getName())) {
                        UIManager.setLookAndFeel(info.getClassName());
                        break;
                    }
                }
            } catch (Exception e) {
                // si Nimbus no está disponible se usa el aspecto por defecto
            }
            try {
                InicializadorBD.inicializar(true); // crea tablas y carga datos de ejemplo la primera vez
            } catch (MantenProException e) {
                Mensajes.error(null, e.getMessage());
                System.exit(1);
            }
            new VentanaPrincipal().setVisible(true);
        });
    }
}
