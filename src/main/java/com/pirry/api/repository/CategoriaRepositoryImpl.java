package com.pirry.api.repository;

import com.pirry.api.model.Categoria;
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
import java.util.List;
import java.util.Optional;

@Repository
public class CategoriaRepositoryImpl implements CategoriaRepository {

    private static final Logger logger = LoggerFactory.getLogger(CategoriaRepositoryImpl.class);

    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<Categoria> rowMapper = (rs, rowNum) ->
            new Categoria(rs.getInt("id"), rs.getString("nombre"));

    public CategoriaRepositoryImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<Categoria> findAll(int page, int size) {
        String sql = "SELECT id, nombre FROM categorias ORDER BY id LIMIT ? OFFSET ?";
        long offset = (long) page * size;
        logger.debug("SQL findAll categorias: LIMIT={} OFFSET={}", size, offset);
        return jdbcTemplate.query(sql, rowMapper, size, offset);
    }

    @Override
    public long count() {
        Long total = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM categorias", Long.class);
        return total != null ? total : 0L;
    }

    @Override
    public Optional<Categoria> findById(int id) {
        try {
            return Optional.ofNullable(
                    jdbcTemplate.queryForObject("SELECT id, nombre FROM categorias WHERE id = ?", rowMapper, id));
        } catch (EmptyResultDataAccessException e) {
            return Optional.empty();
        }
    }

    @Override
    public boolean existsById(int id) {
        Integer n = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM categorias WHERE id = ?", Integer.class, id);
        return n != null && n > 0;
    }

    @Override
    public boolean existsByNombre(String nombre, int excluirId) {
        Integer n = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM categorias WHERE LOWER(nombre) = LOWER(?) AND id <> ?",
                Integer.class, nombre, excluirId);
        return n != null && n > 0;
    }

    @Override
    public long contarProductos(int idCategoria) {
        Long n = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM productos WHERE id_categoria = ?", Long.class, idCategoria);
        return n != null ? n : 0L;
    }

    @Override
    public Categoria save(Categoria categoria) {
        String sql = "INSERT INTO categorias (nombre) VALUES (?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, categoria.getNombre());
            return ps;
        }, keyHolder);
        if (keyHolder.getKey() != null) {
            categoria.setId(keyHolder.getKey().intValue());
        }
        return categoria;
    }

    @Override
    public int update(Categoria categoria) {
        return jdbcTemplate.update("UPDATE categorias SET nombre = ? WHERE id = ?", categoria.getNombre(), categoria.getId());
    }

    @Override
    public int deleteById(int id) {
        return jdbcTemplate.update("DELETE FROM categorias WHERE id = ?", id);
    }
}
