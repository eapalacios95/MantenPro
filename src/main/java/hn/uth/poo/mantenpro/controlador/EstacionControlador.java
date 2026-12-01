package hn.uth.poo.mantenpro.controlador;

import hn.uth.poo.mantenpro.excepciones.ValidacionException;
import hn.uth.poo.mantenpro.modelo.Estacion;
import hn.uth.poo.mantenpro.modelo.Tecnico;
import hn.uth.poo.mantenpro.servicio.EstacionServicio;
import hn.uth.poo.mantenpro.servicio.TecnicoServicio;
import java.util.List;

/** Intermediario entre la ventana de estaciones y el servicio. */
public class EstacionControlador {

    private final EstacionServicio servicio = new EstacionServicio();
    private final TecnicoServicio tecnicoServicio = new TecnicoServicio();

    public List<Estacion> listar() {
        return servicio.listar();
    }

    public List<Tecnico> tecnicos() {
        return tecnicoServicio.listar();
    }

    public Estacion guardar(boolean esNuevo, String codigo, String nombre, String latitud, String longitud,
                            String ciudad, String colonia, String referencia, Tecnico tecnico) {
        if (tecnico == null) {
            throw new ValidacionException("Debe seleccionar el técnico responsable.");
        }
        double lat = Conversor.aDouble(latitud, "Latitud");
        double lon = Conversor.aDouble(longitud, "Longitud");
        return esNuevo
                ? servicio.crear(codigo, nombre, lat, lon, ciudad, colonia, referencia, tecnico.getCodigo())
                : servicio.actualizar(codigo, nombre, lat, lon, ciudad, colonia, referencia, tecnico.getCodigo());
    }

    public void eliminar(String codigo) {
        servicio.eliminar(codigo);
    }
}
