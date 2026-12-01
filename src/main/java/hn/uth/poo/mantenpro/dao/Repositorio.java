package hn.uth.poo.mantenpro.dao;

import java.util.List;
import java.util.Optional;

/**
 * Interfaz genérica de persistencia. T es la entidad y ID el tipo de su llave primaria.
 * Cada DAO la implementa para su tabla.
 */
public interface Repositorio<T, ID> {

    void insertar(T entidad);

    void actualizar(T entidad);

    void eliminar(ID id);

    Optional<T> buscarPorId(ID id);

    List<T> listar();

    default boolean existe(ID id) {
        return buscarPorId(id).isPresent();
    }
}
