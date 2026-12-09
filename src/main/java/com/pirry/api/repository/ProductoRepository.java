package com.pirry.api.repository;

import com.pirry.api.model.Producto;

import java.util.List;
import java.util.Optional;

public interface ProductoRepository {
    List<Producto> findAll(int page, int size, String estado);
    long count(String estado);
    Optional<Producto> findById(int id);
    boolean existsById(int id);
    Producto save(Producto producto);
    int update(Producto producto);
    /** Borrado lógico: estado = 'inactivo' y fecha_eliminacion = ahora. */
    int desactivar(int id);
}
