package co.edu.udec.examenesacademicos.infrastructure.adapters.output.entity;

import java.time.LocalDateTime;

public class TemaEntity {
    private Long idTema;
    private Long idAsignatura;
    private String nombreTema;
    private String descripcionTema;
    private String recursos;
    private String nivelDificultadTema;
    private LocalDateTime fechaCreacion;

    // Constructores
    public TemaEntity() {}

    public TemaEntity(Long idTema, Long idAsignatura, String nombreTema,
                      String descripcionTema, String recursos, String nivelDificultadTema) {
        this.idTema = idTema;
        this.idAsignatura = idAsignatura;
        this.nombreTema = nombreTema;
        this.descripcionTema = descripcionTema;
        this.recursos = recursos;
        this.nivelDificultadTema = nivelDificultadTema;
    }

    // Getters y Setters
    public Long getIdTema() {
        return idTema;
    }

    public void setIdTema(Long idTema) {
        this.idTema = idTema;
    }

    public Long getIdAsignatura() {
        return idAsignatura;
    }

    public void setIdAsignatura(Long idAsignatura) {
        this.idAsignatura = idAsignatura;
    }

    public String getNombreTema() {
        return nombreTema;
    }

    public void setNombreTema(String nombreTema) {
        this.nombreTema = nombreTema;
    }

    public String getDescripcionTema() {
        return descripcionTema;
    }

    public void setDescripcionTema(String descripcionTema) {
        this.descripcionTema = descripcionTema;
    }

    public String getRecursos() {
        return recursos;
    }

    public void setRecursos(String recursos) {
        this.recursos = recursos;
    }

    public String getNivelDificultadTema() {
        return nivelDificultadTema;
    }

    public void setNivelDificultadTema(String nivelDificultadTema) {
        this.nivelDificultadTema = nivelDificultadTema;
    }

    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }

    public void setFechaCreacion(LocalDateTime fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }
}