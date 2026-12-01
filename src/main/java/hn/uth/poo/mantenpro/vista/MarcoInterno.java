package hn.uth.poo.mantenpro.vista;

import hn.uth.poo.mantenpro.excepciones.MantenProException;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;
import java.util.function.Supplier;
import javax.swing.JInternalFrame;
import javax.swing.SwingWorker;
import javax.swing.event.InternalFrameAdapter;
import javax.swing.event.InternalFrameEvent;

/**
 * Base de todas las ventanas internas (JInternalFrame) del MDI.
 * - ejecutar(): corre una acción y muestra cualquier error sin cerrar la aplicación.
 * - refrescar(): cada ventana recarga sus datos cuando se activa.
 */
public abstract class MarcoInterno extends JInternalFrame {

    protected MarcoInterno(String titulo, int ancho, int alto) {
        super(titulo, true, true, true, true); // redimensionable, cerrable, maximizable, minimizable
        setSize(ancho, alto);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        addInternalFrameListener(new InternalFrameAdapter() {
            @Override
            public void internalFrameActivated(InternalFrameEvent e) {
                ejecutar(MarcoInterno.this::refrescar);
            }
        });
    }

    /** Recarga combos y tablas con los datos actuales de la base. */
    public abstract void refrescar();

    /**
     * Ejecuta una acción del usuario. Las excepciones propias se muestran como advertencia
     * con su mensaje; cualquier otra como error. La aplicación nunca se cierra.
     * @return true si la acción terminó sin errores
     */
    protected boolean ejecutar(Runnable accion) {
        try {
            accion.run();
            return true;
        } catch (MantenProException e) {
            Mensajes.advertencia(this, e.getMessage());
        } catch (RuntimeException e) {
            e.printStackTrace();
            Mensajes.error(this, "Ocurrió un error inesperado: " + e.getMessage());
        }
        return false;
    }

    /**
     * Ejecuta una tarea lenta (por ejemplo, una consulta REST) en un hilo aparte para no congelar
     * la ventana. Al terminar llama a exito() en el hilo de Swing, o muestra el error.
     */
    protected <T> void enSegundoPlano(Supplier<T> tarea, Consumer<T> exito, Runnable alFinal) {
        new SwingWorker<T, Void>() {
            @Override
            protected T doInBackground() {
                return tarea.get();
            }

            @Override
            protected void done() {
                try {
                    T resultado = get();
                    ejecutar(() -> exito.accept(resultado));
                } catch (ExecutionException e) {
                    Throwable causa = e.getCause();
                    if (causa instanceof MantenProException) {
                        Mensajes.advertencia(MarcoInterno.this, causa.getMessage());
                    } else {
                        Mensajes.error(MarcoInterno.this, "Ocurrió un error inesperado: " + causa);
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    alFinal.run();
                }
            }
        }.execute();
    }
}
