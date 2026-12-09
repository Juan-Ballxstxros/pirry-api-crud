package com.pirry.api.repository;

import com.pirry.api.model.Proveedor;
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
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class ProveedorRepositoryImpl implements ProveedorRepository {

    private static final Logger logger = LoggerFactory.getLogger(ProveedorRepositoryImpl.class);

    private static final String BASE_SELECT =
            "SELECT id, nombre, identificacion, telefono, direccion, email, estado, created_at, updated_at FROM proveedores";

    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<Proveedor> rowMapper = (rs, rowNum) -> {
        Proveedor p = new Proveedor();
        p.setId(rs.getInt("id"));
        p.setNombre(rs.getString("nombre"));
        p.setIdentificacion(rs.getString("identificacion"));
        p.setTelefono(rs.getString("telefono"));
        p.setDireccion(rs.getString("direccion"));
        p.setEmail(rs.getString("email"));
        p.setEstado(rs.getString("estado"));
        Timestamp creado = rs.getTimestamp("created_at");
        Timestamp actualizado = rs.getTimestamp("updated_at");
        p.setCreatedAt(creado != null ? creado.toLocalDateTime() : null);
        p.setUpdatedAt(actualizado != null ? actualizado.toLocalDateTime() : null);
        return p;
    };

    public ProveedorRepositoryImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<Proveedor> findAll(int page, int size, String estado) {
        StringBuilder sql = new StringBuilder(BASE_SELECT);
        List<Object> args = new ArrayList<>();
        if (estado != null) {
            sql.append(" WHERE estado = ?");
            args.add(estado);
        }
        sql.append(" ORDER BY id LIMIT ? OFFSET ?");
        args.add(size);
        args.add((long) page * size);
        logger.debug("SQL findAll proveedores: {} args={}", sql, args);
        return jdbcTemplate.query(sql.toString(), rowMapper, args.toArray());
    }

    @Override
    public long count(String estado) {
        Long total;
        if (estado != null) {
            total = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM proveedores WHERE estado = ?", Long.class, estado);
        } else {
            total = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM proveedores", Long.class);
        }
        return total != null ? total : 0L;
    }

    @Override
    public Optional<Proveedor> findById(int id) {
        try {
            return Optional.ofNullable(jdbcTemplate.queryForObject(BASE_SELECT + " WHERE id = ?", rowMapper, id));
        } catch (EmptyResultDataAccessException e) {
            return Optional.empty();
        }
    }

    @Override
    public boolean existsById(int id) {
        Integer n = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM proveedores WHERE id = ?", Integer.class, id);
        return n != null && n > 0;
    }

    @Override
    public boolean existsByIdentificacion(String identificacion, int excluirId) {
        Integer n = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM proveedores WHERE identificacion = ? AND id <> ?", Integer.class, identificacion, excluirId);
        return n != null && n > 0;
    }

    @Override
    public boolean existsByEmail(String email, int excluirId) {
        Integer n = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM proveedores WHERE LOWER(email) = LOWER(?) AND id <> ?", Integer.class, email, excluirId);
        return n != null && n > 0;
    }

    @Override
    public Proveedor save(Proveedor p) {
        String sql = "INSERT INTO proveedores (nombre, identificacion, telefono, direccion, email, estado, created_at, updated_at) " +
                     "VALUES (?, ?, ?, ?, ?, ?, NOW(), NOW())";
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, p.getNombre());
            ps.setString(2, p.getIdentificacion());
            ps.setString(3, p.getTelefono());
            ps.setString(4, p.getDireccion());
            ps.setString(5, p.getEmail());
            ps.setString(6, p.getEstado());
            return ps;
        }, keyHolder);
        if (keyHolder.getKey() != null) {
            p.setId(keyHolder.getKey().intValue());
        }
        return p;
    }

    @Override
    public int update(Proveedor p) {
        String sql = "UPDATE proveedores SET nombre = ?, identificacion = ?, telefono = ?, direccion = ?, " +
                     "email = ?, estado = ?, updated_at = NOW() WHERE id = ?";
        return jdbcTemplate.update(sql, p.getNombre(), p.getIdentificacion(), p.getTelefono(), p.getDireccion(),
                p.getEmail(), p.getEstado(), p.getId());
    }

    @Override
    public int deleteById(int id) {
        return jdbcTemplate.update("DELETE FROM proveedores WHERE id = ?", id);
    }
}
