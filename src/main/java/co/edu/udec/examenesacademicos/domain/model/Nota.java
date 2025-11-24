package co.edu.udec.examenesacademicos.domain.model;

import java.time.LocalDateTime;

public class Nota {
    private Long id;
    private Double valor;
    private LocalDateTime fechaRegistro;
    private String grupo;
    private Long evaluacionId;
    private Long estudianteId;

    public Nota() {}

    public Nota(Double valor, LocalDateTime fechaRegistro, String grupo, Long evaluacionId, Long estudianteId) {
        this.valor = valor;
        this.fechaRegistro = fechaRegistro;
        this.grupo = grupo;
        this.evaluacionId = evaluacionId;
        this.estudianteId = estudianteId;
    }

    // Getters y Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Double getValor() { return valor; }
    public void setValor(Double valor) {
        if (valor < 0.0 || valor > 5.0) {
            throw new IllegalArgumentException("La nota debe estar entre 0.0 y 5.0");
        }
        this.valor = valor;
    }

    public LocalDateTime getFechaRegistro() { return fechaRegistro; }
    public void setFechaRegistro(LocalDateTime fechaRegistro) { this.fechaRegistro = fechaRegistro; }

    public String getGrupo() { return grupo; }
    public void setGrupo(String grupo) { this.grupo = grupo; }

    public Long getEvaluacionId() { return evaluacionId; }
    public void setEvaluacionId(Long evaluacionId) { this.evaluacionId = evaluacionId; }

    public Long getEstudianteId() { return estudianteId; }
    public void setEstudianteId(Long estudianteId) { this.estudianteId = estudianteId; }
}