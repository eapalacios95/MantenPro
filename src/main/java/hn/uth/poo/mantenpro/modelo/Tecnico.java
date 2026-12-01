package hn.uth.poo.mantenpro.modelo;

import java.util.Objects;

/** Técnico que atiende tickets. Se asocia con Estacion (responsable) y con Ticket. */
public class Tecnico {

    private final String codigo;
    private String nombre;
    private String telefono;

    public Tecnico(String codigo, String nombre, String telefono) {
        this.codigo = Validaciones.codigo(codigo, "Código del técnico");
        setNombre(nombre);
        setTelefono(telefono);
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public final void setNombre(String nombre) {
        this.nombre = Validaciones.texto(nombre, "Nombre del técnico", 3, 80);
    }

    public String getTelefono() {
        return telefono;
    }

    public final void setTelefono(String telefono) {
        this.telefono = Validaciones.telefono(telefono);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Tecnico)) return false;
        return codigo.equals(((Tecnico) o).codigo);
    }

    @Override
    public int hashCode() {
        return Objects.hash(codigo);
    }

    @Override
    public String toString() {
        return codigo + " - " + nombre;
    }
}
