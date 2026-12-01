package hn.uth.poo.mantenpro.modelo;

import hn.uth.poo.mantenpro.excepciones.ValidacionException;

/**
 * Validaciones reutilizables por los setters del modelo y por la capa de servicio.
 * Cada método lanza ValidacionException con un mensaje claro para el usuario.
 */
public final class Validaciones {

    private Validaciones() {
    }

    public static String texto(String valor, String campo, int min, int max) {
        if (valor == null || valor.trim().isEmpty()) {
            throw new ValidacionException("El campo '" + campo + "' es obligatorio.");
        }
        String limpio = valor.trim();
        if (limpio.length() < min) {
            throw new ValidacionException("El campo '" + campo + "' debe tener al menos " + min + " caracteres.");
        }
        if (limpio.length() > max) {
            throw new ValidacionException("El campo '" + campo + "' admite como máximo " + max + " caracteres.");
        }
        return limpio;
    }

    /** Código con formato LETRAS-NÚMEROS, por ejemplo EST-01, TEC-003, EQ-0010. */
    public static String codigo(String valor, String campo) {
        String limpio = texto(valor, campo, 3, 15).toUpperCase();
        if (!limpio.matches("[A-Z]{2,4}-\\d{1,6}")) {
            throw new ValidacionException("El campo '" + campo + "' debe tener el formato LETRAS-NÚMEROS (ej. EST-01).");
        }
        return limpio;
    }

    public static String telefono(String valor) {
        String limpio = texto(valor, "Teléfono", 8, 9).replace("-", "");
        if (!limpio.matches("[2389]\\d{7}")) {
            throw new ValidacionException("El teléfono debe tener 8 dígitos y empezar con 2, 3, 8 o 9 (ej. 9876-5432).");
        }
        return limpio.substring(0, 4) + "-" + limpio.substring(4);
    }

    public static double rango(double valor, String campo, double min, double max) {
        if (Double.isNaN(valor) || valor < min || valor > max) {
            throw new ValidacionException("El campo '" + campo + "' debe estar entre " + min + " y " + max + ".");
        }
        return valor;
    }

    public static int rango(int valor, String campo, int min, int max) {
        if (valor < min || valor > max) {
            throw new ValidacionException("El campo '" + campo + "' debe estar entre " + min + " y " + max + ".");
        }
        return valor;
    }

    public static <T> T requerido(T valor, String campo) {
        if (valor == null) {
            throw new ValidacionException("Debe seleccionar un valor para '" + campo + "'.");
        }
        return valor;
    }
}
