package com.pirry.api.service;

import com.pirry.api.dto.PageResponse;
import com.pirry.api.exception.BadRequestException;
import com.pirry.api.exception.ResourceNotFoundException;
import com.pirry.api.model.Producto;
import com.pirry.api.repository.CategoriaRepository;
import com.pirry.api.repository.ProductoRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class ProductoServiceImpl implements ProductoService {

    private static final Logger logger = LoggerFactory.getLogger(ProductoServiceImpl.class);

    private final ProductoRepository productoRepository;
    private final CategoriaRepository categoriaRepository;

    public ProductoServiceImpl(ProductoRepository productoRepository, CategoriaRepository categoriaRepository) {
        this.productoRepository = productoRepository;
        this.categoriaRepository = categoriaRepository;
    }

    @Override
    public PageResponse<Producto> consultarProductos(int page, int size, String estado) {
        logger.info("Consulta paginada de productos - página {}, tamaño {}, estado {}", page, size, estado);
        Validador.paginacion(page, size);
        String filtro = Validador.estadoFiltro(estado);
        List<Producto> contenido = productoRepository.findAll(page, size, filtro);
        long total = productoRepository.count(filtro);
        return new PageResponse<>(contenido, page, size, total);
    }

    @Override
    public Producto consultarProductoPorId(int id) {
        Validador.id(id, "el producto");
        return productoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("No existe ningún producto con el ID " + id + "."));
    }

    @Override
    public Producto crearProducto(Producto producto) {
        validarYNormalizar(producto);
        Producto creado = productoRepository.save(producto);
        logger.info("Producto creado con ID {}", creado.getId());
        // Se vuelve a leer para devolver también el nombre de la categoría (JOIN)
        return productoRepository.findById(creado.getId()).orElse(creado);
    }

    @Override
    public Producto actualizarProducto(int id, Producto producto) {
        Validador.id(id, "el producto");
        validarYNormalizar(producto);
        if (!productoRepository.existsById(id)) {
            throw new ResourceNotFoundException("No se puede actualizar: no existe ningún producto con el ID " + id + ".");
        }
        producto.setId(id);
        productoRepository.update(producto);
        logger.info("Producto {} actualizado", id);
        return productoRepository.findById(id).orElse(producto);
    }

    @Override
    public void eliminarProducto(int id) {
        Validador.id(id, "el producto");
        if (!productoRepository.existsById(id)) {
            throw new ResourceNotFoundException("No se puede eliminar: no existe ningún producto con el ID " + id + ".");
        }
        // Borrado lógico: el producto sigue existiendo para no romper pedidos antiguos (detalle_pedido)
        productoRepository.desactivar(id);
        logger.info("Producto {} desactivado (borrado lógico)", id);
    }

    private void validarYNormalizar(Producto p) {
        if (p == null) {
            throw new BadRequestException("Los datos del producto son obligatorios.");
        }
        p.setNombre(Validador.textoObligatorio(p.getNombre(), "nombre", 150));
        p.setDescripcion(Validador.textoOpcional(p.getDescripcion(), "descripcion", 5000));
        p.setImagen(Validador.textoOpcional(p.getImagen(), "imagen", 500));

        if (p.getPrecio() == null) {
            throw new BadRequestException("El campo 'precio' es obligatorio.");
        }
        if (p.getPrecio().compareTo(BigDecimal.ZERO) < 0) {
            throw new BadRequestException("El precio del producto no puede ser negativo.");
        }

        if (p.getIdCategoria() == null || p.getIdCategoria() <= 0) {
            throw new BadRequestException("El campo 'idCategoria' es obligatorio y debe ser mayor a 0.");
        }
        if (!categoriaRepository.existsById(p.getIdCategoria())) {
            throw new BadRequestException("No existe ninguna categoría con el ID " + p.getIdCategoria() + ".");
        }

        if (p.getDisponible() == null) {
            p.setDisponible(true);
        }
        p.setEstado(Validador.estado(p.getEstado()));
    }
}
