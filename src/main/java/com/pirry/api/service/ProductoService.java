package com.pirry.api.service;

import com.pirry.api.dto.PageResponse;
import com.pirry.api.model.Producto;

public interface ProductoService {
    PageResponse<Producto> consultarProductos(int page, int size, String estado);
    Producto consultarProductoPorId(int id);
    Producto crearProducto(Producto producto);
    Producto actualizarProducto(int id, Producto producto);
    void eliminarProducto(int id);
}
