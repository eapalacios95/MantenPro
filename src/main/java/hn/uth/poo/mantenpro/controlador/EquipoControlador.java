package hn.uth.poo.mantenpro.controlador;

import hn.uth.poo.mantenpro.excepciones.ValidacionException;
import hn.uth.poo.mantenpro.modelo.BombaCombustible;
import hn.uth.poo.mantenpro.modelo.Compresor;
import hn.uth.poo.mantenpro.modelo.Equipo;
import hn.uth.poo.mantenpro.modelo.Estacion;
import hn.uth.poo.mantenpro.modelo.GeneradorElectrico;
import hn.uth.poo.mantenpro.modelo.TipoEquipo;
import hn.uth.poo.mantenpro.servicio.EquipoServicio;
import hn.uth.poo.mantenpro.servicio.EstacionServicio;
import java.util.List;

/** Intermediario entre la ventana de equipos y el servicio. */
public class EquipoControlador {

    private final EquipoServicio servicio = new EquipoServicio();
    private final EstacionServicio estacionServicio = new EstacionServicio();

    public List<Equipo> filtrar(TipoEquipo tipo, Boolean operativo, Estacion estacion) {
        return servicio.filtrar(tipo, operativo, estacion == null ? null : estacion.getCodigo());
    }

    public List<Estacion> estaciones() {
        return estacionServicio.listar();
    }

    public double costoTotal(List<Equipo> equipos) {
        return EquipoServicio.costoTotal(equipos);
    }

    /**
     * Crea el objeto de la subclase correcta según el tipo elegido en el JComboBox.
     * (Crear un objeto sí requiere saber su clase; el cálculo de costos ya no.)
     */
    public Equipo guardar(boolean esNuevo, String codigo, String nombre, String marca, TipoEquipo tipo,
                          String horasUso, boolean operativo, Estacion estacion,
                          String mangueras, String combustible, String presion, String potencia) {
        if (tipo == null) {
            throw new ValidacionException("Debe seleccionar el tipo de equipo.");
        }
        if (estacion == null) {
            throw new ValidacionException("Debe seleccionar la estación.");
        }
        int horas = Conversor.aEntero(horasUso, "Horas de uso");
        Equipo equipo;
        switch (tipo) {
            case BOMBA_COMBUSTIBLE:
                equipo = new BombaCombustible(codigo, nombre, marca, operativo, horas,
                        Conversor.aEntero(mangueras, "Mangueras"), combustible);
                break;
            case COMPRESOR:
                equipo = new Compresor(codigo, nombre, marca, operativo, horas,
                        Conversor.aEntero(presion, "Presión máxima (PSI)"));
                break;
            default:
                equipo = new GeneradorElectrico(codigo, nombre, marca, operativo, horas,
                        Conversor.aDouble(potencia, "Potencia (kW)"));
                break;
        }
        return esNuevo ? servicio.crear(equipo, estacion.getCodigo()) : servicio.actualizar(equipo, estacion.getCodigo());
    }

    public void eliminar(String codigo) {
        servicio.eliminar(codigo);
    }
}
