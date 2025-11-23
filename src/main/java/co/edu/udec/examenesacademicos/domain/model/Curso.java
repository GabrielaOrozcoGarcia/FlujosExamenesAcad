package co.edu.udec.examenesacademicos.domain.model;

import java.util.List;

public class Curso {
    private Long idCurso;
    private String nombreCurso;
    private String descripcionCurso;
    private String anioAcademico;
    private String semestre;
    private Integer capacidadMaxima;
    private List<Asignatura> asignaturas;

    // Constructores
    public Curso() {}

    public Curso(Long idCurso, String nombreCurso, String descripcionCurso,
                 String anioAcademico, String semestre, Integer capacidadMaxima) {
        this.idCurso = idCurso;
        this.nombreCurso = nombreCurso;
        this.descripcionCurso = descripcionCurso;
        this.anioAcademico = anioAcademico;
        this.semestre = semestre;
        this.capacidadMaxima = capacidadMaxima;
    }

    public Curso(Long idCurso, String nombreCurso, String descripcionCurso,
                 String anioAcademico, String semestre, Integer capacidadMaxima,
                 List<Asignatura> asignaturas) {
        this.idCurso = idCurso;
        this.nombreCurso = nombreCurso;
        this.descripcionCurso = descripcionCurso;
        this.anioAcademico = anioAcademico;
        this.semestre = semestre;
        this.capacidadMaxima = capacidadMaxima;
        this.asignaturas = asignaturas;
    }

    // Getters y Setters
    public Long getIdCurso() {
        return idCurso;
    }

    public void setIdCurso(Long idCurso) {
        this.idCurso = idCurso;
    }

    public String getNombreCurso() {
        return nombreCurso;
    }

    public void setNombreCurso(String nombreCurso) {
        this.nombreCurso = nombreCurso;
    }

    public String getDescripcionCurso() {
        return descripcionCurso;
    }

    public void setDescripcionCurso(String descripcionCurso) {
        this.descripcionCurso = descripcionCurso;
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

    public Integer getCapacidadMaxima() {
        return capacidadMaxima;
    }

    public void setCapacidadMaxima(Integer capacidadMaxima) {
        this.capacidadMaxima = capacidadMaxima;
    }

    public List<Asignatura> getAsignaturas() {
        return asignaturas;
    }

    public void setAsignaturas(List<Asignatura> asignaturas) {
        this.asignaturas = asignaturas;
    }

    @Override
    public String toString() {
        return "Curso{" +
                "idCurso=" + idCurso +
                ", nombreCurso='" + nombreCurso + '\'' +
                ", descripcionCurso='" + descripcionCurso + '\'' +
                ", anioAcademico='" + anioAcademico + '\'' +
                ", semestre='" + semestre + '\'' +
                ", capacidadMaxima=" + capacidadMaxima +
                ", asignaturas=" + (asignaturas != null ? asignaturas.size() : 0) +
                '}';
    }
}