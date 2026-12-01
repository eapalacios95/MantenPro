package hn.uth.poo.mantenpro.modelo;

/**
 * Generador eléctrico.
 * Costo = (3,200 + 20 por cada kW de potencia) × factor de desgaste.
 */
public class GeneradorElectrico extends Equipo {

    public static final double COSTO_POR_KW = 20.0;

    private double potenciaKw;

    public GeneradorElectrico(String codigo, String nombre, String marca, boolean operativo, int horasUso,
                              double potenciaKw) {
        super(codigo, nombre, marca, operativo, horasUso);
        setPotenciaKw(potenciaKw);
    }

    @Override
    public TipoEquipo getTipo() {
        return TipoEquipo.GENERADOR_ELECTRICO;
    }

    @Override
    public double calcularCostoMantenimiento() {
        double costo = getTipo().getCostoBase() + COSTO_POR_KW * potenciaKw;
        return redondear(costo * factorDesgaste());
    }

    @Override
    public String detalleCosto() {
        return "(3,200 + 20 × " + potenciaKw + " kW)" + textoDesgaste() + " = " + lps(calcularCostoMantenimiento());
    }

    @Override
    public String getDatosEspecificos() {
        return potenciaKw + " kW";
    }

    public double getPotenciaKw() {
        return potenciaKw;
    }

    public final void setPotenciaKw(double potenciaKw) {
        this.potenciaKw = Validaciones.rango(potenciaKw, "Potencia (kW)", 5, 500);
    }

    @Override
    public String toString() {
        return super.toString() + " [" + getDatosEspecificos() + "]";
    }
}
