package co.edu.udec.examenesacademicos.infrastructure.adapters.output.persistence.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "asignaturas")
public class AsignaturaEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_asignatura")
    private Long idAsignatura;

    @Column(name = "id_curso", nullable = false)
    private Long idCurso;

    @Column(name = "id_profesor")
    private Long idProfesor;

    @Column(name = "nombre_asignatura", nullable = false)
    private String nombreAsignatura;

    @Column(name = "creditos", nullable = false)
    private Integer creditos;

    @Column(name = "descripcion_asignatura")
    private String descripcionAsignatura;

    @Column(name = "anio_academico", nullable = false)
    private String anioAcademico;

    @Column(name = "semestre", nullable = false)
    private String semestre;

    @Column(name = "horario")
    private String horario;

    @Column(name = "fecha_creacion", updatable = false)
    private LocalDateTime fechaCreacion;

    // Constructores
    public AsignaturaEntity() {}

    public AsignaturaEntity(Long idAsignatura, Long idCurso, Long idProfesor, String nombreAsignatura,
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

    @PrePersist
    protected void onCreate() {
        fechaCreacion = LocalDateTime.now();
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

    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }

    public void setFechaCreacion(LocalDateTime fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }
}