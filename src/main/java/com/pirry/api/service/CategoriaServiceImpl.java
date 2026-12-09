package com.pirry.api.service;

import com.pirry.api.dto.PageResponse;
import com.pirry.api.exception.BadRequestException;
import com.pirry.api.exception.ConflictException;
import com.pirry.api.exception.ResourceNotFoundException;
import com.pirry.api.model.Categoria;
import com.pirry.api.repository.CategoriaRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CategoriaServiceImpl implements CategoriaService {

    private static final Logger logger = LoggerFactory.getLogger(CategoriaServiceImpl.class);

    private final CategoriaRepository categoriaRepository;

    public CategoriaServiceImpl(CategoriaRepository categoriaRepository) {
        this.categoriaRepository = categoriaRepository;
    }

    @Override
    public PageResponse<Categoria> consultarCategorias(int page, int size) {
        logger.info("Consulta paginada de categorías - página {}, tamaño {}", page, size);
        Validador.paginacion(page, size);
        List<Categoria> contenido = categoriaRepository.findAll(page, size);
        long total = categoriaRepository.count();
        return new PageResponse<>(contenido, page, size, total);
    }

    @Override
    public Categoria consultarCategoriaPorId(int id) {
        Validador.id(id, "la categoría");
        return categoriaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("No existe ninguna categoría con el ID " + id + "."));
    }

    @Override
    public Categoria crearCategoria(Categoria categoria) {
        if (categoria == null) {
            throw new BadRequestException("Los datos de la categoría son obligatorios.");
        }
        String nombre = Validador.textoObligatorio(categoria.getNombre(), "nombre", 100);
        if (categoriaRepository.existsByNombre(nombre, 0)) {
            throw new ConflictException("Ya existe una categoría llamada \"" + nombre + "\".");
        }
        categoria.setNombre(nombre);
        Categoria creada = categoriaRepository.save(categoria);
        logger.info("Categoría creada con ID {}", creada.getId());
        return creada;
    }

    @Override
    public Categoria actualizarCategoria(int id, Categoria categoria) {
        Validador.id(id, "la categoría");
        if (categoria == null) {
            throw new BadRequestException("Los datos de la categoría son obligatorios.");
        }
        String nombre = Validador.textoObligatorio(categoria.getNombre(), "nombre", 100);
        if (!categoriaRepository.existsById(id)) {
            throw new ResourceNotFoundException("No se puede actualizar: no existe ninguna categoría con el ID " + id + ".");
        }
        if (categoriaRepository.existsByNombre(nombre, id)) {
            throw new ConflictException("Ya existe otra categoría llamada \"" + nombre + "\".");
        }
        categoria.setId(id);
        categoria.setNombre(nombre);
        categoriaRepository.update(categoria);
        logger.info("Categoría {} actualizada", id);
        return categoria;
    }

    @Override
    public void eliminarCategoria(int id) {
        Validador.id(id, "la categoría");
        if (!categoriaRepository.existsById(id)) {
            throw new ResourceNotFoundException("No se puede eliminar: no existe ninguna categoría con el ID " + id + ".");
        }
        long productos = categoriaRepository.contarProductos(id);
        if (productos > 0) {
            throw new ConflictException("No se puede eliminar la categoría: tiene " + productos
                    + " producto(s) asociado(s). Reasígnalos o elimínalos primero.");
        }
        categoriaRepository.deleteById(id);
        logger.info("Categoría {} eliminada", id);
    }
}
