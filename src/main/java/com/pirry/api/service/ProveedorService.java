package com.pirry.api.service;

import com.pirry.api.dto.PageResponse;
import com.pirry.api.model.Proveedor;

public interface ProveedorService {
    PageResponse<Proveedor> consultarProveedores(int page, int size, String estado);
    Proveedor consultarProveedorPorId(int id);
    Proveedor crearProveedor(Proveedor proveedor);
    Proveedor actualizarProveedor(int id, Proveedor proveedor);
    void eliminarProveedor(int id);
}
