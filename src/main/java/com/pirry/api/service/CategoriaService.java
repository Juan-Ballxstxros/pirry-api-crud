package com.pirry.api.service;

import com.pirry.api.dto.PageResponse;
import com.pirry.api.model.Categoria;

public interface CategoriaService {
    PageResponse<Categoria> consultarCategorias(int page, int size);
    Categoria consultarCategoriaPorId(int id);
    Categoria crearCategoria(Categoria categoria);
    Categoria actualizarCategoria(int id, Categoria categoria);
    void eliminarCategoria(int id);
}
