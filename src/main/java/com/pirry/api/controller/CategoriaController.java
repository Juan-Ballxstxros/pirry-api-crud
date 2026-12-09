package com.pirry.api.controller;

import com.pirry.api.dto.ApiResponse;
import com.pirry.api.dto.PageResponse;
import com.pirry.api.model.Categoria;
import com.pirry.api.service.CategoriaService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/categorias")
public class CategoriaController {

    private static final Logger logger = LoggerFactory.getLogger(CategoriaController.class);

    private final CategoriaService categoriaService;

    public CategoriaController(CategoriaService categoriaService) {
        this.categoriaService = categoriaService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<Categoria>>> consultarCategorias(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        logger.info("GET /api/categorias?page={}&size={}", page, size);
        return ResponseEntity.ok(ApiResponse.success("Consulta de categorías realizada exitosamente",
                categoriaService.consultarCategorias(page, size)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Categoria>> consultarCategoriaPorId(@PathVariable int id) {
        logger.info("GET /api/categorias/{}", id);
        return ResponseEntity.ok(ApiResponse.success("Categoría encontrada exitosamente",
                categoriaService.consultarCategoriaPorId(id)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Categoria>> crearCategoria(@RequestBody Categoria categoria) {
        logger.info("POST /api/categorias");
        Categoria creada = categoriaService.crearCategoria(categoria);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<>(HttpStatus.CREATED.value(), "Categoría creada exitosamente", creada));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Categoria>> actualizarCategoria(@PathVariable int id, @RequestBody Categoria categoria) {
        logger.info("PUT /api/categorias/{}", id);
        return ResponseEntity.ok(ApiResponse.success("Categoría con ID " + id + " actualizada exitosamente",
                categoriaService.actualizarCategoria(id, categoria)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> eliminarCategoria(@PathVariable int id) {
        logger.info("DELETE /api/categorias/{}", id);
        categoriaService.eliminarCategoria(id);
        return ResponseEntity.ok(ApiResponse.success("Categoría con ID " + id + " eliminada exitosamente", null));
    }
}
