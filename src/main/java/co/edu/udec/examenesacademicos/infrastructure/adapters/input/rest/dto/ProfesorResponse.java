package co.edu.udec.examenesacademicos.infrastructure.adapters.input.rest.dto;

public class ProfesorResponse {
    private Long idProfesor;
    private String codigoProfesor;
    private String nombres;
    private String apellidos;
    private String email;
    private String telefono;
    private String especialidad;
    private Integer añosExperiencia;
    private String tipoContrato;
    private Boolean activo;

    // Constructores
    public ProfesorResponse() {}

    public ProfesorResponse(Long idProfesor, String codigoProfesor, String nombres,
                            String apellidos, String email, String telefono,
                            String especialidad) {
        this.idProfesor = idProfesor;
        this.codigoProfesor = codigoProfesor;
        this.nombres = nombres;
        this.apellidos = apellidos;
        this.email = email;
        this.telefono = telefono;
        this.especialidad = especialidad;
        this.activo = true;
    }

    public ProfesorResponse(Long idProfesor, String codigoProfesor, String nombres,
                            String apellidos, String email, String telefono,
                            String especialidad, Integer añosExperiencia,
                            String tipoContrato, Boolean activo) {
        this.idProfesor = idProfesor;
        this.codigoProfesor = codigoProfesor;
        this.nombres = nombres;
        this.apellidos = apellidos;
        this.email = email;
        this.telefono = telefono;
        this.especialidad = especialidad;
        this.añosExperiencia = añosExperiencia;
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

    public Integer getAñosExperiencia() { return añosExperiencia; }
    public void setAñosExperiencia(Integer añosExperiencia) { this.añosExperiencia = añosExperiencia; }

    public String getTipoContrato() { return tipoContrato; }
    public void setTipoContrato(String tipoContrato) { this.tipoContrato = tipoContrato; }

    public Boolean getActivo() { return activo; }
    public void setActivo(Boolean activo) { this.activo = activo; }
}