package com.pirry.api.controller;

import com.pirry.api.dto.ApiResponse;
import com.pirry.api.dto.PageResponse;
import com.pirry.api.model.Proveedor;
import com.pirry.api.service.ProveedorService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/proveedores")
public class ProveedorController {

    private static final Logger logger = LoggerFactory.getLogger(ProveedorController.class);

    private final ProveedorService proveedorService;

    public ProveedorController(ProveedorService proveedorService) {
        this.proveedorService = proveedorService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<Proveedor>>> consultarProveedores(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String estado) {
        logger.info("GET /api/proveedores?page={}&size={}&estado={}", page, size, estado);
        return ResponseEntity.ok(ApiResponse.success("Consulta de proveedores realizada exitosamente",
                proveedorService.consultarProveedores(page, size, estado)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Proveedor>> consultarProveedorPorId(@PathVariable int id) {
        logger.info("GET /api/proveedores/{}", id);
        return ResponseEntity.ok(ApiResponse.success("Proveedor encontrado exitosamente",
                proveedorService.consultarProveedorPorId(id)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Proveedor>> crearProveedor(@RequestBody Proveedor proveedor) {
        logger.info("POST /api/proveedores");
        Proveedor creado = proveedorService.crearProveedor(proveedor);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<>(HttpStatus.CREATED.value(), "Proveedor creado exitosamente", creado));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Proveedor>> actualizarProveedor(@PathVariable int id, @RequestBody Proveedor proveedor) {
        logger.info("PUT /api/proveedores/{}", id);
        return ResponseEntity.ok(ApiResponse.success("Proveedor con ID " + id + " actualizado exitosamente",
                proveedorService.actualizarProveedor(id, proveedor)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> eliminarProveedor(@PathVariable int id) {
        logger.info("DELETE /api/proveedores/{}", id);
        proveedorService.eliminarProveedor(id);
        return ResponseEntity.ok(ApiResponse.success("Proveedor con ID " + id + " eliminado exitosamente", null));
    }
}
