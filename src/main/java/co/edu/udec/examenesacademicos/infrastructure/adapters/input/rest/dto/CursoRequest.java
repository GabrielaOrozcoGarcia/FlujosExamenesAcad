package co.edu.udec.examenesacademicos.infrastructure.adapters.input.rest.dto;

public class CursoRequest {
    private String nombreCurso;
    private String descripcionCurso;
    private String anioAcademico;
    private String semestre;
    private Integer capacidadMaxima;

    // Constructores
    public CursoRequest() {}

    public CursoRequest(String nombreCurso, String descripcionCurso, String anioAcademico,
                        String semestre, Integer capacidadMaxima) {
        this.nombreCurso = nombreCurso;
        this.descripcionCurso = descripcionCurso;
        this.anioAcademico = anioAcademico;
        this.semestre = semestre;
        this.capacidadMaxima = capacidadMaxima;
    }

    // Getters y Setters
    public String getNombreCurso() { return nombreCurso; }
    public void setNombreCurso(String nombreCurso) { this.nombreCurso = nombreCurso; }

    public String getDescripcionCurso() { return descripcionCurso; }
    public void setDescripcionCurso(String descripcionCurso) { this.descripcionCurso = descripcionCurso; }

    public String getAnioAcademico() { return anioAcademico; }
    public void setAnioAcademico(String anioAcademico) { this.anioAcademico = anioAcademico; }

    public String getSemestre() { return semestre; }
    public void setSemestre(String semestre) { this.semestre = semestre; }

    public Integer getCapacidadMaxima() { return capacidadMaxima; }
    public void setCapacidadMaxima(Integer capacidadMaxima) { this.capacidadMaxima = capacidadMaxima; }
}