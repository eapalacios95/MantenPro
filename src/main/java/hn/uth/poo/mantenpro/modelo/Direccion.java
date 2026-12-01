package hn.uth.poo.mantenpro.modelo;

/**
 * Dirección de una estación. Relación de COMPOSICIÓN: solo la crea la clase Estacion
 * (el constructor es de paquete) y no existe sin ella. Es inmutable: para cambiarla
 * la estación crea una nueva.
 */
public final class Direccion {

    private final String ciudad;
    private final String colonia;
    private final String referencia;

    Direccion(String ciudad, String colonia, String referencia) {
        this.ciudad = Validaciones.texto(ciudad, "Ciudad", 3, 60);
        this.colonia = Validaciones.texto(colonia, "Colonia", 3, 80);
        this.referencia = referencia == null ? "" : referencia.trim();
    }

    public String getCiudad() {
        return ciudad;
    }

    public String getColonia() {
        return colonia;
    }

    public String getReferencia() {
        return referencia;
    }

    @Override
    public String toString() {
        return colonia + ", " + ciudad + (referencia.isEmpty() ? "" : " (" + referencia + ")");
    }
}
