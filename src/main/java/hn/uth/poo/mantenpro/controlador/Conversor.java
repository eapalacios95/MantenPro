package hn.uth.poo.mantenpro.controlador;

import hn.uth.poo.mantenpro.excepciones.ValidacionException;

/** Convierte el texto de los campos del formulario a números con mensajes claros. */
public final class Conversor {

    private Conversor() {
    }

    public static double aDouble(String texto, String campo) {
        if (texto == null || texto.trim().isEmpty()) {
            throw new ValidacionException("El campo '" + campo + "' es obligatorio.");
        }
        try {
            return Double.parseDouble(texto.trim().replace(",", "."));
        } catch (NumberFormatException e) {
            throw new ValidacionException("El campo '" + campo + "' debe ser un número (ej. 15.50).");
        }
    }

    public static int aEntero(String texto, String campo) {
        if (texto == null || texto.trim().isEmpty()) {
            throw new ValidacionException("El campo '" + campo + "' es obligatorio.");
        }
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new ValidacionException("El campo '" + campo + "' debe ser un número entero.");
        }
    }
}
