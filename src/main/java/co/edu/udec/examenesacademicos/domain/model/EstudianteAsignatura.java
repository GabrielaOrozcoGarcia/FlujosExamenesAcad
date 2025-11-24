package co.edu.udec.examenesacademicos.domain.model;

public class EstudianteAsignatura {
    private Long id;
    private Long estudianteId;
    private Long asignaturaId;
    private String nombreEstudiante;
    private String codigoEstudiante;

    public EstudianteAsignatura() {}

    public EstudianteAsignatura(Long estudianteId, Long asignaturaId, String nombreEstudiante, String codigoEstudiante) {
        this.estudianteId = estudianteId;
        this.asignaturaId = asignaturaId;
        this.nombreEstudiante = nombreEstudiante;
        this.codigoEstudiante = codigoEstudiante;
    }

    // Getters y Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getEstudianteId() { return estudianteId; }
    public void setEstudianteId(Long estudianteId) { this.estudianteId = estudianteId; }

    public Long getAsignaturaId() { return asignaturaId; }
    public void setAsignaturaId(Long asignaturaId) { this.asignaturaId = asignaturaId; }

    public String getNombreEstudiante() { return nombreEstudiante; }
    public void setNombreEstudiante(String nombreEstudiante) { this.nombreEstudiante = nombreEstudiante; }

    public String getCodigoEstudiante() { return codigoEstudiante; }
    public void setCodigoEstudiante(String codigoEstudiante) { this.codigoEstudiante = codigoEstudiante; }
}