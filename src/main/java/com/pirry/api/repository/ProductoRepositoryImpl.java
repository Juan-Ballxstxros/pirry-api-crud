package com.pirry.api.repository;

import com.pirry.api.model.Producto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class ProductoRepositoryImpl implements ProductoRepository {

    private static final Logger logger = LoggerFactory.getLogger(ProductoRepositoryImpl.class);

    private static final String BASE_SELECT =
            "SELECT p.id, p.nombre, p.descripcion, p.precio, p.imagen, p.id_categoria, " +
            "c.nombre AS categoria_nombre, p.disponible, p.estado, p.fecha_eliminacion, p.eliminado_por " +
            "FROM productos p LEFT JOIN categorias c ON c.id = p.id_categoria";

    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<Producto> rowMapper = (rs, rowNum) -> {
        Producto p = new Producto();
        p.setId(rs.getInt("id"));
        p.setNombre(rs.getString("nombre"));
        p.setDescripcion(rs.getString("descripcion"));
        p.setPrecio(rs.getBigDecimal("precio"));
        p.setImagen(rs.getString("imagen"));
        p.setIdCategoria(rs.getInt("id_categoria"));
        p.setCategoriaNombre(rs.getString("categoria_nombre"));
        p.setDisponible(rs.getBoolean("disponible"));
        p.setEstado(rs.getString("estado"));
        Timestamp fecha = rs.getTimestamp("fecha_eliminacion");
        p.setFechaEliminacion(fecha != null ? fecha.toLocalDateTime() : null);
        int eliminadoPor = rs.getInt("eliminado_por");
        p.setEliminadoPor(rs.wasNull() ? null : eliminadoPor);
        return p;
    };

    public ProductoRepositoryImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<Producto> findAll(int page, int size, String estado) {
        StringBuilder sql = new StringBuilder(BASE_SELECT);
        List<Object> args = new ArrayList<>();
        if (estado != null) {
            sql.append(" WHERE p.estado = ?");
            args.add(estado);
        }
        sql.append(" ORDER BY p.id LIMIT ? OFFSET ?");
        args.add(size);
        args.add((long) page * size);
        logger.debug("SQL findAll productos: {} args={}", sql, args);
        return jdbcTemplate.query(sql.toString(), rowMapper, args.toArray());
    }

    @Override
    public long count(String estado) {
        Long total;
        if (estado != null) {
            total = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM productos WHERE estado = ?", Long.class, estado);
        } else {
            total = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM productos", Long.class);
        }
        return total != null ? total : 0L;
    }

    @Override
    public Optional<Producto> findById(int id) {
        try {
            return Optional.ofNullable(jdbcTemplate.queryForObject(BASE_SELECT + " WHERE p.id = ?", rowMapper, id));
        } catch (EmptyResultDataAccessException e) {
            return Optional.empty();
        }
    }

    @Override
    public boolean existsById(int id) {
        Integer n = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM productos WHERE id = ?", Integer.class, id);
        return n != null && n > 0;
    }

    @Override
    public Producto save(Producto p) {
        String sql = "INSERT INTO productos (nombre, descripcion, precio, imagen, id_categoria, disponible, estado) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, p.getNombre());
            ps.setString(2, p.getDescripcion());
            ps.setBigDecimal(3, p.getPrecio());
            if (p.getImagen() != null) {
                ps.setString(4, p.getImagen());
            } else {
                ps.setNull(4, Types.VARCHAR);
            }
            ps.setInt(5, p.getIdCategoria());
            ps.setBoolean(6, p.getDisponible());
            ps.setString(7, p.getEstado());
            return ps;
        }, keyHolder);
        if (keyHolder.getKey() != null) {
            p.setId(keyHolder.getKey().intValue());
        }
        return p;
    }

    @Override
    public int update(Producto p) {
        // Si el producto vuelve a 'activo' se limpian los datos del borrado lógico.
        String sql = "UPDATE productos SET nombre = ?, descripcion = ?, precio = ?, imagen = ?, id_categoria = ?, " +
                     "disponible = ?, estado = ?, " +
                     "fecha_eliminacion = CASE WHEN ? = 'activo' THEN NULL ELSE fecha_eliminacion END, " +
                     "eliminado_por = CASE WHEN ? = 'activo' THEN NULL ELSE eliminado_por END " +
                     "WHERE id = ?";
        return jdbcTemplate.update(sql,
                p.getNombre(), p.getDescripcion(), p.getPrecio(), p.getImagen(), p.getIdCategoria(),
                p.getDisponible(), p.getEstado(), p.getEstado(), p.getEstado(), p.getId());
    }

    @Override
    public int desactivar(int id) {
        return jdbcTemplate.update(
                "UPDATE productos SET estado = 'inactivo', fecha_eliminacion = NOW() WHERE id = ?", id);
    }
}
