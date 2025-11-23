package co.edu.udec.examenesacademicos.domain.model;

import java.time.LocalDateTime;

public class ProfesorAsignatura {
    private Long id;
    private Long idProfesor;
    private Long idAsignatura;
    private LocalDateTime fechaAsignacion;
    private String tipoAsignacion; // TITULAR, AUXILIAR, etc.
    private Integer horasSemanales;
    private Boolean activo;

    // Constructores
    public ProfesorAsignatura() {}

    public ProfesorAsignatura(Long id, Long idProfesor, Long idAsignatura, LocalDateTime fechaAsignacion) {
        this.id = id;
        this.idProfesor = idProfesor;
        this.idAsignatura = idAsignatura;
        this.fechaAsignacion = fechaAsignacion;
        this.activo = true;
    }

    public ProfesorAsignatura(Long id, Long idProfesor, Long idAsignatura,
                              LocalDateTime fechaAsignacion, String tipoAsignacion,
                              Integer horasSemanales, Boolean activo) {
        this.id = id;
        this.idProfesor = idProfesor;
        this.idAsignatura = idAsignatura;
        this.fechaAsignacion = fechaAsignacion;
        this.tipoAsignacion = tipoAsignacion;
        this.horasSemanales = horasSemanales;
        this.activo = activo;
    }

    // Getters y Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getIdProfesor() {
        return idProfesor;
    }

    public void setIdProfesor(Long idProfesor) {
        this.idProfesor = idProfesor;
    }

    public Long getIdAsignatura() {
        return idAsignatura;
    }

    public void setIdAsignatura(Long idAsignatura) {
        this.idAsignatura = idAsignatura;
    }

    public LocalDateTime getFechaAsignacion() {
        return fechaAsignacion;
    }

    public void setFechaAsignacion(LocalDateTime fechaAsignacion) {
        this.fechaAsignacion = fechaAsignacion;
    }

    public String getTipoAsignacion() {
        return tipoAsignacion;
    }

    public void setTipoAsignacion(String tipoAsignacion) {
        this.tipoAsignacion = tipoAsignacion;
    }

    public Integer getHorasSemanales() {
        return horasSemanales;
    }

    public void setHorasSemanales(Integer horasSemanales) {
        this.horasSemanales = horasSemanales;
    }

    public Boolean getActivo() {
        return activo;
    }

    public void setActivo(Boolean activo) {
        this.activo = activo;
    }

    @Override
    public String toString() {
        return "Profesor{" +
                "id=" + id +
                ", idProfesor=" + idProfesor +
                ", idAsignatura=" + idAsignatura +
                ", fechaAsignacion=" + fechaAsignacion +
                ", tipoAsignacion='" + tipoAsignacion + '\'' +
                ", horasSemanales=" + horasSemanales +
                ", activo=" + activo +
                '}';
    }
}