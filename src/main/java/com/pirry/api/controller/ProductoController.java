package com.pirry.api.controller;

import com.pirry.api.dto.ApiResponse;
import com.pirry.api.dto.PageResponse;
import com.pirry.api.model.Producto;
import com.pirry.api.service.ProductoService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/productos")
public class ProductoController {

    private static final Logger logger = LoggerFactory.getLogger(ProductoController.class);

    private final ProductoService productoService;

    public ProductoController(ProductoService productoService) {
        this.productoService = productoService;
    }

    /** estado es opcional: ?estado=activo o ?estado=inactivo */
    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<Producto>>> consultarProductos(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String estado) {
        logger.info("GET /api/productos?page={}&size={}&estado={}", page, size, estado);
        return ResponseEntity.ok(ApiResponse.success("Consulta de productos realizada exitosamente",
                productoService.consultarProductos(page, size, estado)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Producto>> consultarProductoPorId(@PathVariable int id) {
        logger.info("GET /api/productos/{}", id);
        return ResponseEntity.ok(ApiResponse.success("Producto encontrado exitosamente",
                productoService.consultarProductoPorId(id)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Producto>> crearProducto(@RequestBody Producto producto) {
        logger.info("POST /api/productos");
        Producto creado = productoService.crearProducto(producto);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<>(HttpStatus.CREATED.value(), "Producto creado exitosamente", creado));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Producto>> actualizarProducto(@PathVariable int id, @RequestBody Producto producto) {
        logger.info("PUT /api/productos/{}", id);
        return ResponseEntity.ok(ApiResponse.success("Producto con ID " + id + " actualizado exitosamente",
                productoService.actualizarProducto(id, producto)));
    }

    /** Borrado lógico: el producto pasa a estado 'inactivo'. */
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> eliminarProducto(@PathVariable int id) {
        logger.info("DELETE /api/productos/{}", id);
        productoService.eliminarProducto(id);
        return ResponseEntity.ok(ApiResponse.success("Producto con ID " + id + " desactivado exitosamente", null));
    }
}
