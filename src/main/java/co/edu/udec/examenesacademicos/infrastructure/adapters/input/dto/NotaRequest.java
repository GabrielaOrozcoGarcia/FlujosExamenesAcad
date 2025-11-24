package co.edu.udec.examenesacademicos.infrastructure.adapters.input.dto;

public class NotaRequest {
    private Double valor;
    private String grupo;
    private Long evaluacionId;
    private Long estudianteId;

    public NotaRequest() {}

    public NotaRequest(Double valor, String grupo, Long evaluacionId, Long estudianteId) {
        this.valor = valor;
        this.grupo = grupo;
        this.evaluacionId = evaluacionId;
        this.estudianteId = estudianteId;
    }

    // Getters y Setters
    public Double getValor() { return valor; }
    public void setValor(Double valor) { this.valor = valor; }

    public String getGrupo() { return grupo; }
    public void setGrupo(String grupo) { this.grupo = grupo; }

    public Long getEvaluacionId() { return evaluacionId; }
    public void setEvaluacionId(Long evaluacionId) { this.evaluacionId = evaluacionId; }

    public Long getEstudianteId() { return estudianteId; }
    public void setEstudianteId(Long estudianteId) { this.estudianteId = estudianteId; }
}