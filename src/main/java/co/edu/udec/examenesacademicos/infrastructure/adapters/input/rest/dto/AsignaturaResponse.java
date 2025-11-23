package co.edu.udec.examenesacademicos.infrastructure.adapters.input.rest.dto;

import java.util.List;

public class AsignaturaResponse {
    private Long idAsignatura;
    private Long idCurso;
    private Long idProfesor;
    private String nombreAsignatura;
    private Integer creditos;
    private String descripcionAsignatura;
    private String anioAcademico;
    private String semestre;
    private String horario;
    private List<TemaResponse> temas;

    // Constructores
    public AsignaturaResponse() {}

    public AsignaturaResponse(Long idAsignatura, Long idCurso, Long idProfesor, String nombreAsignatura,
                              Integer creditos, String descripcionAsignatura,
                              String anioAcademico, String semestre, String horario) {
        this.idAsignatura = idAsignatura;
        this.idCurso = idCurso;
        this.idProfesor = idProfesor;
        this.nombreAsignatura = nombreAsignatura;
        this.creditos = creditos;
        this.descripcionAsignatura = descripcionAsignatura;
        this.anioAcademico = anioAcademico;
        this.semestre = semestre;
        this.horario = horario;
    }

    // Getters y Setters
    public Long getIdAsignatura() {
        return idAsignatura;
    }

    public void setIdAsignatura(Long idAsignatura) {
        this.idAsignatura = idAsignatura;
    }

    public Long getIdCurso() {
        return idCurso;
    }

    public void setIdCurso(Long idCurso) {
        this.idCurso = idCurso;
    }

    public Long getIdProfesor() {
        return idProfesor;
    }

    public void setIdProfesor(Long idProfesor) {
        this.idProfesor = idProfesor;
    }

    public String getNombreAsignatura() {
        return nombreAsignatura;
    }

    public void setNombreAsignatura(String nombreAsignatura) {
        this.nombreAsignatura = nombreAsignatura;
    }

    public Integer getCreditos() {
        return creditos;
    }

    public void setCreditos(Integer creditos) {
        this.creditos = creditos;
    }

    public String getDescripcionAsignatura() {
        return descripcionAsignatura;
    }

    public void setDescripcionAsignatura(String descripcionAsignatura) {
        this.descripcionAsignatura = descripcionAsignatura;
    }

    public String getAnioAcademico() {
        return anioAcademico;
    }

    public void setAnioAcademico(String anioAcademico) {
        this.anioAcademico = anioAcademico;
    }

    public String getSemestre() {
        return semestre;
    }

    public void setSemestre(String semestre) {
        this.semestre = semestre;
    }

    public String getHorario() {
        return horario;
    }

    public void setHorario(String horario) {
        this.horario = horario;
    }

    public List<TemaResponse> getTemas() {
        return temas;
    }

    public void setTemas(List<TemaResponse> temas) {
        this.temas = temas;
    }
}