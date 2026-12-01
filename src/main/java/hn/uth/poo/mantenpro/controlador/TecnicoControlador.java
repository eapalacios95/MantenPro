package hn.uth.poo.mantenpro.controlador;

import hn.uth.poo.mantenpro.modelo.Tecnico;
import hn.uth.poo.mantenpro.servicio.TecnicoServicio;
import java.util.List;

/** Intermediario entre la ventana de técnicos y el servicio. */
public class TecnicoControlador {

    private final TecnicoServicio servicio = new TecnicoServicio();

    public List<Tecnico> listar() {
        return servicio.listar();
    }

    public Tecnico guardar(boolean esNuevo, String codigo, String nombre, String telefono) {
        return esNuevo ? servicio.crear(codigo, nombre, telefono) : servicio.actualizar(codigo, nombre, telefono);
    }

    public void eliminar(String codigo) {
        servicio.eliminar(codigo);
    }
}
