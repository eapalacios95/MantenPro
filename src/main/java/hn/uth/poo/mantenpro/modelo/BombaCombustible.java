package hn.uth.poo.mantenpro.modelo;

/**
 * Bomba de combustible.
 * Costo = (1,800 + 150 por cada manguera) × factor de desgaste.
 */
public class BombaCombustible extends Equipo {

    public static final double COSTO_POR_MANGUERA = 150.0;

    private int numeroMangueras;
    private String tipoCombustible;

    public BombaCombustible(String codigo, String nombre, String marca, boolean operativo, int horasUso,
                            int numeroMangueras, String tipoCombustible) {
        super(codigo, nombre, marca, operativo, horasUso);
        setNumeroMangueras(numeroMangueras);
        setTipoCombustible(tipoCombustible);
    }

    @Override
    public TipoEquipo getTipo() {
        return TipoEquipo.BOMBA_COMBUSTIBLE;
    }

    @Override
    public double calcularCostoMantenimiento() {
        double costo = getTipo().getCostoBase() + COSTO_POR_MANGUERA * numeroMangueras;
        return redondear(costo * factorDesgaste());
    }

    @Override
    public String detalleCosto() {
        return "(1,800 + 150 × " + numeroMangueras + " mangueras)" + textoDesgaste()
                + " = " + lps(calcularCostoMantenimiento());
    }

    @Override
    public String getDatosEspecificos() {
        return numeroMangueras + " mangueras, " + tipoCombustible;
    }

    public int getNumeroMangueras() {
        return numeroMangueras;
    }

    public final void setNumeroMangueras(int numeroMangueras) {
        this.numeroMangueras = Validaciones.rango(numeroMangueras, "Número de mangueras", 1, 8);
    }

    public String getTipoCombustible() {
        return tipoCombustible;
    }

    public final void setTipoCombustible(String tipoCombustible) {
        this.tipoCombustible = Validaciones.texto(tipoCombustible, "Tipo de combustible", 3, 20);
    }

    @Override
    public String toString() {
        return super.toString() + " [" + getDatosEspecificos() + "]";
    }
}
