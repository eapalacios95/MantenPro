package hn.uth.poo.mantenpro.modelo;

/** Tipos de equipo que maneja la empresa, con su costo base de revisión. */
public enum TipoEquipo {
    BOMBA_COMBUSTIBLE("Bomba de combustible", 1800.0),
    COMPRESOR("Compresor", 2500.0),
    GENERADOR_ELECTRICO("Generador eléctrico", 3200.0);

    private final String descripcion;
    private final double costoBase;

    TipoEquipo(String descripcion, double costoBase) {
        this.descripcion = descripcion;
        this.costoBase = costoBase;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public double getCostoBase() {
        return costoBase;
    }

    @Override
    public String toString() {
        return descripcion;
    }
}
