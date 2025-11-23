package co.edu.udec.examenesacademicos.infrastructure.adapters.output.persistence.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "profesores_asignaturas")
public class ProfesorAsignaturaEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "id_profesor", nullable = false)
    private Long idProfesor;

    @Column(name = "id_asignatura", nullable = false)
    private Long idAsignatura;

    @Column(name = "fecha_asignacion")
    private LocalDateTime fechaAsignacion;

    @Column(name = "tipo_asignacion")
    private String tipoAsignacion;

    @Column(name = "horas_semanales")
    private Integer horasSemanales;

    @Column(name = "activo")
    private Boolean activo;

    @Column(name = "fecha_creacion", updatable = false)
    private LocalDateTime fechaCreacion;

    // Constructores
    public ProfesorAsignaturaEntity() {}

    public ProfesorAsignaturaEntity(Long id, Long idProfesor, Long idAsignatura,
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

    @PrePersist
    protected void onCreate() {
        fechaCreacion = LocalDateTime.now();
        if (fechaAsignacion == null) {
            fechaAsignacion = LocalDateTime.now();
        }
        if (activo == null) {
            activo = true;
        }
    }

    // Getters y Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getIdProfesor() { return idProfesor; }
    public void setIdProfesor(Long idProfesor) { this.idProfesor = idProfesor; }

    public Long getIdAsignatura() { return idAsignatura; }
    public void setIdAsignatura(Long idAsignatura) { this.idAsignatura = idAsignatura; }

    public LocalDateTime getFechaAsignacion() { return fechaAsignacion; }
    public void setFechaAsignacion(LocalDateTime fechaAsignacion) { this.fechaAsignacion = fechaAsignacion; }

    public String getTipoAsignacion() { return tipoAsignacion; }
    public void setTipoAsignacion(String tipoAsignacion) { this.tipoAsignacion = tipoAsignacion; }

    public Integer getHorasSemanales() { return horasSemanales; }
    public void setHorasSemanales(Integer horasSemanales) { this.horasSemanales = horasSemanales; }

    public Boolean getActivo() { return activo; }
    public void setActivo(Boolean activo) { this.activo = activo; }

    public LocalDateTime getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(LocalDateTime fechaCreacion) { this.fechaCreacion = fechaCreacion; }
}