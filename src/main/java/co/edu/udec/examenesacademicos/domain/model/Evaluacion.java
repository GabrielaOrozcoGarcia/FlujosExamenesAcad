package co.edu.udec.examenesacademicos.domain.model;

import java.time.LocalDateTime;

public class Evaluacion {
    private Long id;
    private String nombre;
    private String tipo; // CONTROL_ESCRITO, PRACTICA
    private String descripcion;
    private Double porcentaje;
    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaActualizacion;
    private Long asignaturaId;

    public Evaluacion() {}

    public Evaluacion(String nombre, String tipo, String descripcion, Double porcentaje, Long asignaturaId) {
        this.nombre = nombre;
        this.tipo = tipo;
        this.descripcion = descripcion;
        this.porcentaje = porcentaje;
        this.asignaturaId = asignaturaId;
        this.fechaCreacion = LocalDateTime.now();
        this.fechaActualizacion = LocalDateTime.now();
    }

    // Getters y Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public Double getPorcentaje() { return porcentaje; }
    public void setPorcentaje(Double porcentaje) { this.porcentaje = porcentaje; }

    public LocalDateTime getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(LocalDateTime fechaCreacion) { this.fechaCreacion = fechaCreacion; }

    public LocalDateTime getFechaActualizacion() { return fechaActualizacion; }
    public void setFechaActualizacion(LocalDateTime fechaActualizacion) { this.fechaActualizacion = fechaActualizacion; }

    public Long getAsignaturaId() { return asignaturaId; }
    public void setAsignaturaId(Long asignaturaId) { this.asignaturaId = asignaturaId; }
}