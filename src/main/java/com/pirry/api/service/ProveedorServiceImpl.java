package com.pirry.api.service;

import com.pirry.api.dto.PageResponse;
import com.pirry.api.exception.BadRequestException;
import com.pirry.api.exception.ConflictException;
import com.pirry.api.exception.ResourceNotFoundException;
import com.pirry.api.model.Proveedor;
import com.pirry.api.repository.ProveedorRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.regex.Pattern;

@Service
public class ProveedorServiceImpl implements ProveedorService {

    private static final Logger logger = LoggerFactory.getLogger(ProveedorServiceImpl.class);
    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    private final ProveedorRepository proveedorRepository;

    public ProveedorServiceImpl(ProveedorRepository proveedorRepository) {
        this.proveedorRepository = proveedorRepository;
    }

    @Override
    public PageResponse<Proveedor> consultarProveedores(int page, int size, String estado) {
        logger.info("Consulta paginada de proveedores - página {}, tamaño {}, estado {}", page, size, estado);
        Validador.paginacion(page, size);
        String filtro = Validador.estadoFiltro(estado);
        List<Proveedor> contenido = proveedorRepository.findAll(page, size, filtro);
        long total = proveedorRepository.count(filtro);
        return new PageResponse<>(contenido, page, size, total);
    }

    @Override
    public Proveedor consultarProveedorPorId(int id) {
        Validador.id(id, "el proveedor");
        return proveedorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("No existe ningún proveedor con el ID " + id + "."));
    }

    @Override
    public Proveedor crearProveedor(Proveedor proveedor) {
        validarYNormalizar(proveedor, 0);
        Proveedor creado = proveedorRepository.save(proveedor);
        logger.info("Proveedor creado con ID {}", creado.getId());
        return proveedorRepository.findById(creado.getId()).orElse(creado);
    }

    @Override
    public Proveedor actualizarProveedor(int id, Proveedor proveedor) {
        Validador.id(id, "el proveedor");
        if (!proveedorRepository.existsById(id)) {
            throw new ResourceNotFoundException("No se puede actualizar: no existe ningún proveedor con el ID " + id + ".");
        }
        validarYNormalizar(proveedor, id);
        proveedor.setId(id);
        proveedorRepository.update(proveedor);
        logger.info("Proveedor {} actualizado", id);
        return proveedorRepository.findById(id).orElse(proveedor);
    }

    @Override
    public void eliminarProveedor(int id) {
        Validador.id(id, "el proveedor");
        if (!proveedorRepository.existsById(id)) {
            throw new ResourceNotFoundException("No se puede eliminar: no existe ningún proveedor con el ID " + id + ".");
        }
        // Si el proveedor tiene compras registradas, MySQL lanzará un error de integridad -> HTTP 409
        proveedorRepository.deleteById(id);
        logger.info("Proveedor {} eliminado", id);
    }

    private void validarYNormalizar(Proveedor p, int excluirId) {
        if (p == null) {
            throw new BadRequestException("Los datos del proveedor son obligatorios.");
        }
        p.setNombre(Validador.textoObligatorio(p.getNombre(), "nombre", 150));
        p.setIdentificacion(Validador.textoObligatorio(p.getIdentificacion(), "identificacion", 30));
        p.setEmail(Validador.textoObligatorio(p.getEmail(), "email", 100));
        p.setTelefono(Validador.textoOpcional(p.getTelefono(), "telefono", 20));
        p.setDireccion(Validador.textoOpcional(p.getDireccion(), "direccion", 150));
        p.setEstado(Validador.estado(p.getEstado()));

        if (!EMAIL.matcher(p.getEmail()).matches()) {
            throw new BadRequestException("El email no tiene un formato válido.");
        }
        if (proveedorRepository.existsByIdentificacion(p.getIdentificacion(), excluirId)) {
            throw new ConflictException("Ya existe un proveedor con la identificación " + p.getIdentificacion() + ".");
        }
        if (proveedorRepository.existsByEmail(p.getEmail(), excluirId)) {
            throw new ConflictException("Ya existe un proveedor con el email " + p.getEmail() + ".");
        }
    }
}
