package com.pirry.api.repository;

import com.pirry.api.model.Proveedor;

import java.util.List;
import java.util.Optional;

public interface ProveedorRepository {
    List<Proveedor> findAll(int page, int size, String estado);
    long count(String estado);
    Optional<Proveedor> findById(int id);
    boolean existsById(int id);
    boolean existsByIdentificacion(String identificacion, int excluirId);
    boolean existsByEmail(String email, int excluirId);
    Proveedor save(Proveedor proveedor);
    int update(Proveedor proveedor);
    int deleteById(int id);
}
