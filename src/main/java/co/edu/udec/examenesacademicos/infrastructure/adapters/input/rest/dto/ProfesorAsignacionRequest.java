package co.edu.udec.examenesacademicos.infrastructure.adapters.input.rest.dto;

public class ProfesorAsignacionRequest {
    private Long idProfesor;

    // Constructores
    public ProfesorAsignacionRequest() {}

    public ProfesorAsignacionRequest(Long idProfesor) {
        this.idProfesor = idProfesor;
    }

    // Getters y Setters
    public Long getIdProfesor() {
        return idProfesor;
    }

    public void setIdProfesor(Long idProfesor) {
        this.idProfesor = idProfesor;
    }
}