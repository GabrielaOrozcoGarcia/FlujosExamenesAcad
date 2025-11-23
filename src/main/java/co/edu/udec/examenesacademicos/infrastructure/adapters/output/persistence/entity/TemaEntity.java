package co.edu.udec.examenesacademicos.infrastructure.adapters.output.persistence.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "temas")
public class TemaEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_tema")
    private Long idTema;

    @Column(name = "id_asignatura", nullable = false)
    private Long idAsignatura;

    @Column(name = "nombre_tema", nullable = false)
    private String nombreTema;

    @Column(name = "descripcion_tema")
    private String descripcionTema;

    @Column(name = "recursos")
    private String recursos;

    @Column(name = "nivel_dificultad_tema")
    private String nivelDificultadTema;

    @Column(name = "fecha_creacion", updatable = false)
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

    @PrePersist
    protected void onCreate() {
        fechaCreacion = LocalDateTime.now();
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