package hn.uth.poo.mantenpro.modelo;

import java.util.Locale;
import java.util.Objects;

/**
 * Superclase abstracta de todos los equipos. Implementa Mantenible, pero deja
 * calcularCostoMantenimiento() abstracto para que cada subclase lo sobrescriba.
 */
public abstract class Equipo implements Mantenible {

    /** A partir de estas horas de uso se aplica un recargo del 10 % por desgaste. */
    public static final int HORAS_DESGASTE = 5000;
    public static final double RECARGO_DESGASTE = 0.10;

    private final String codigo;
    private String nombre;
    private String marca;
    private boolean operativo;
    private int horasUso;
    private Estacion estacion;

    protected Equipo(String codigo, String nombre, String marca, boolean operativo, int horasUso) {
        this.codigo = Validaciones.codigo(codigo, "Código del equipo");
        setNombre(nombre);
        setMarca(marca);
        this.operativo = operativo;
        setHorasUso(horasUso);
    }

    /** Tipo concreto del equipo (cada subclase devuelve el suyo). */
    public abstract TipoEquipo getTipo();

    /** Datos propios de la subclase en texto, para mostrarlos en tablas. */
    public abstract String getDatosEspecificos();

    /** Factor común a todos los equipos: 1.10 si supera las horas de desgaste, 1.00 si no. */
    protected double factorDesgaste() {
        return horasUso > HORAS_DESGASTE ? 1 + RECARGO_DESGASTE : 1.0;
    }

    /** Redondea a 2 decimales (centavos) para que el costo coincida con la calculadora. */
    protected static double redondear(double valor) {
        return Math.round(valor * 100.0) / 100.0;
    }

    protected String textoDesgaste() {
        return horasUso > HORAS_DESGASTE ? " × 1.10 (más de " + HORAS_DESGASTE + " h)" : "";
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public final void setNombre(String nombre) {
        this.nombre = Validaciones.texto(nombre, "Nombre del equipo", 3, 80);
    }

    public String getMarca() {
        return marca;
    }

    public final void setMarca(String marca) {
        this.marca = Validaciones.texto(marca, "Marca", 2, 40);
    }

    public boolean isOperativo() {
        return operativo;
    }

    public void marcarFueraDeServicio() {
        this.operativo = false;
    }

    public void marcarOperativo() {
        this.operativo = true;
    }

    public int getHorasUso() {
        return horasUso;
    }

    public final void setHorasUso(int horasUso) {
        this.horasUso = Validaciones.rango(horasUso, "Horas de uso", 0, 200_000);
    }

    public Estacion getEstacion() {
        return estacion;
    }

    /** Solo la estación llama a este método (desde agregarEquipo). */
    void asignarEstacion(Estacion estacion) {
        this.estacion = estacion;
    }

    protected static String lps(double valor) {
        return String.format(Locale.US, "Lps. %,.2f", valor);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Equipo)) return false;
        return codigo.equals(((Equipo) o).codigo);
    }

    @Override
    public int hashCode() {
        return Objects.hash(codigo);
    }

    @Override
    public String toString() {
        return codigo + " - " + nombre + " (" + getTipo() + ")";
    }
}
