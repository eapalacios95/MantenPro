package hn.uth.poo.mantenpro.modelo;

/**
 * Compresor de aire.
 * Costo = (2,500 + 500 si la presión máxima supera 150 PSI) × factor de desgaste.
 */
public class Compresor extends Equipo {

    public static final int PSI_ALTA_PRESION = 150;
    public static final double RECARGO_ALTA_PRESION = 500.0;

    private int presionMaximaPsi;

    public Compresor(String codigo, String nombre, String marca, boolean operativo, int horasUso,
                     int presionMaximaPsi) {
        super(codigo, nombre, marca, operativo, horasUso);
        setPresionMaximaPsi(presionMaximaPsi);
    }

    @Override
    public TipoEquipo getTipo() {
        return TipoEquipo.COMPRESOR;
    }

    @Override
    public double calcularCostoMantenimiento() {
        double costo = getTipo().getCostoBase() + (presionMaximaPsi > PSI_ALTA_PRESION ? RECARGO_ALTA_PRESION : 0);
        return redondear(costo * factorDesgaste());
    }

    @Override
    public String detalleCosto() {
        String recargo = presionMaximaPsi > PSI_ALTA_PRESION ? "(2,500 + 500 alta presión)" : "2,500";
        return recargo + textoDesgaste() + " = " + lps(calcularCostoMantenimiento());
    }

    @Override
    public String getDatosEspecificos() {
        return presionMaximaPsi + " PSI";
    }

    public int getPresionMaximaPsi() {
        return presionMaximaPsi;
    }

    public final void setPresionMaximaPsi(int presionMaximaPsi) {
        this.presionMaximaPsi = Validaciones.rango(presionMaximaPsi, "Presión máxima (PSI)", 50, 300);
    }

    @Override
    public String toString() {
        return super.toString() + " [" + getDatosEspecificos() + "]";
    }
}
