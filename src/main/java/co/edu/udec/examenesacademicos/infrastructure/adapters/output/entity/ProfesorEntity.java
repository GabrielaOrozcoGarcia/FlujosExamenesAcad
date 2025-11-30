package co.edu.udec.examenesacademicos.infrastructure.adapters.output.entity;

import java.time.LocalDateTime;

public class ProfesorEntity {
    private Long idProfesor;
    private String codigoProfesor;
    private String nombres;
    private String apellidos;
    private String email;
    private String telefono;
    private String especialidad;
    private Integer aniosExperiencia;
    private String tipoContrato;
    private Boolean activo;
    private LocalDateTime fechaCreacion;

    // Constructores
    public ProfesorEntity() {}

    public ProfesorEntity(Long idProfesor, String codigoProfesor, String nombres, String apellidos,
                          String email, String telefono, String especialidad, Integer aniosExperiencia,
                          String tipoContrato, Boolean activo) {
        this.idProfesor = idProfesor;
        this.codigoProfesor = codigoProfesor;
        this.nombres = nombres;
        this.apellidos = apellidos;
        this.email = email;
        this.telefono = telefono;
        this.especialidad = especialidad;
        this.aniosExperiencia = aniosExperiencia;
        this.tipoContrato = tipoContrato;
        this.activo = activo;
    }

    // Getters y Setters
    public Long getIdProfesor() { return idProfesor; }
    public void setIdProfesor(Long idProfesor) { this.idProfesor = idProfesor; }

    public String getCodigoProfesor() { return codigoProfesor; }
    public void setCodigoProfesor(String codigoProfesor) { this.codigoProfesor = codigoProfesor; }

    public String getNombres() { return nombres; }
    public void setNombres(String nombres) { this.nombres = nombres; }

    public String getApellidos() { return apellidos; }
    public void setApellidos(String apellidos) { this.apellidos = apellidos; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }

    public String getEspecialidad() { return especialidad; }
    public void setEspecialidad(String especialidad) { this.especialidad = especialidad; }

    public Integer getAniosExperiencia() { return aniosExperiencia; }
    public void setAniosExperiencia(Integer aniosExperiencia) { this.aniosExperiencia = aniosExperiencia; }

    public String getTipoContrato() { return tipoContrato; }
    public void setTipoContrato(String tipoContrato) { this.tipoContrato = tipoContrato; }

    public Boolean getActivo() { return activo; }
    public void setActivo(Boolean activo) { this.activo = activo; }

    public LocalDateTime getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(LocalDateTime fechaCreacion) { this.fechaCreacion = fechaCreacion; }
}