package com.pirry.api.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Tabla: productos */
public class Producto {
    private Integer id;
    private String nombre;
    private String descripcion;
    private BigDecimal precio;
    private String imagen;
    private Integer idCategoria;
    private String categoriaNombre;      // solo lectura: viene del JOIN con categorias
    private Boolean disponible;
    private String estado;               // activo | inactivo
    private LocalDateTime fechaEliminacion;
    private Integer eliminadoPor;

    public Producto() {
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public BigDecimal getPrecio() { return precio; }
    public void setPrecio(BigDecimal precio) { this.precio = precio; }

    public String getImagen() { return imagen; }
    public void setImagen(String imagen) { this.imagen = imagen; }

    public Integer getIdCategoria() { return idCategoria; }
    public void setIdCategoria(Integer idCategoria) { this.idCategoria = idCategoria; }

    public String getCategoriaNombre() { return categoriaNombre; }
    public void setCategoriaNombre(String categoriaNombre) { this.categoriaNombre = categoriaNombre; }

    public Boolean getDisponible() { return disponible; }
    public void setDisponible(Boolean disponible) { this.disponible = disponible; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public LocalDateTime getFechaEliminacion() { return fechaEliminacion; }
    public void setFechaEliminacion(LocalDateTime fechaEliminacion) { this.fechaEliminacion = fechaEliminacion; }

    public Integer getEliminadoPor() { return eliminadoPor; }
    public void setEliminadoPor(Integer eliminadoPor) { this.eliminadoPor = eliminadoPor; }
}
