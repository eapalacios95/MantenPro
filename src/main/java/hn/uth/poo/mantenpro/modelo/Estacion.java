package hn.uth.poo.mantenpro.modelo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Estación de servicio.
 * - COMPOSICIÓN con Direccion: la dirección se crea aquí adentro y muere con la estación.
 * - AGREGACIÓN de Equipo: la estación agrupa equipos, pero un equipo es un objeto propio.
 * - ASOCIACIÓN con Tecnico: técnico responsable de la estación.
 */
public class Estacion {

    private final String codigo;
    private String nombre;
    private double latitud;
    private double longitud;
    private Direccion direccion;
    private Tecnico tecnico;
    private final List<Equipo> equipos = new ArrayList<>();

    public Estacion(String codigo, String nombre, double latitud, double longitud,
                    String ciudad, String colonia, String referencia, Tecnico tecnico) {
        this.codigo = Validaciones.codigo(codigo, "Código de la estación");
        setNombre(nombre);
        setLatitud(latitud);
        setLongitud(longitud);
        cambiarDireccion(ciudad, colonia, referencia);
        setTecnico(tecnico);
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public final void setNombre(String nombre) {
        this.nombre = Validaciones.texto(nombre, "Nombre de la estación", 3, 80);
    }

    public double getLatitud() {
        return latitud;
    }

    /** Honduras está aproximadamente entre las latitudes 12.9 y 17.5. */
    public final void setLatitud(double latitud) {
        this.latitud = Validaciones.rango(latitud, "Latitud", 12.9, 17.5);
    }

    public double getLongitud() {
        return longitud;
    }

    /** Honduras está aproximadamente entre las longitudes -89.4 y -83.1. */
    public final void setLongitud(double longitud) {
        this.longitud = Validaciones.rango(longitud, "Longitud", -89.4, -83.1);
    }

    public Direccion getDireccion() {
        return direccion;
    }

    /** La dirección se reemplaza completa; nadie de afuera puede crear una Direccion. */
    public final void cambiarDireccion(String ciudad, String colonia, String referencia) {
        this.direccion = new Direccion(ciudad, colonia, referencia);
    }

    public Tecnico getTecnico() {
        return tecnico;
    }

    public final void setTecnico(Tecnico tecnico) {
        this.tecnico = Validaciones.requerido(tecnico, "Técnico responsable");
    }

    /** Agrega un equipo a la estación y le indica al equipo a qué estación pertenece. */
    public void agregarEquipo(Equipo equipo) {
        Validaciones.requerido(equipo, "Equipo");
        if (!equipos.contains(equipo)) {
            equipos.add(equipo);
        }
        equipo.asignarEstacion(this);
    }

    public void quitarEquipo(Equipo equipo) {
        equipos.remove(equipo);
    }

    /** Vista de solo lectura: la lista se modifica únicamente con agregar/quitar. */
    public List<Equipo> getEquipos() {
        return Collections.unmodifiableList(equipos);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Estacion)) return false;
        return codigo.equals(((Estacion) o).codigo);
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
