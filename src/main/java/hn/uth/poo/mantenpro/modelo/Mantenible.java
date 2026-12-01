package hn.uth.poo.mantenpro.modelo;

/**
 * Contrato de todo lo que puede recibir mantenimiento.
 * El sistema calcula costos llamando a este método sobre una lista de Mantenible,
 * sin preguntar con if o instanceof de qué tipo es cada objeto (polimorfismo).
 */
public interface Mantenible {

    /** Costo de una revisión de mantenimiento en lempiras. */
    double calcularCostoMantenimiento();

    /** Descripción corta de cómo se calculó el costo (se muestra en la interfaz). */
    String detalleCosto();
}
