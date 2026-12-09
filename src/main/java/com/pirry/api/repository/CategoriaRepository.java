package com.pirry.api.repository;

import com.pirry.api.model.Categoria;

import java.util.List;
import java.util.Optional;

public interface CategoriaRepository {
    List<Categoria> findAll(int page, int size);
    long count();
    Optional<Categoria> findById(int id);
    boolean existsById(int id);
    boolean existsByNombre(String nombre, int excluirId);
    long contarProductos(int idCategoria);
    Categoria save(Categoria categoria);
    int update(Categoria categoria);
    int deleteById(int id);
}
