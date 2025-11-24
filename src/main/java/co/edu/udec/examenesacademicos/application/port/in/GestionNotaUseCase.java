package co.edu.udec.examenesacademicos.application.port.in;

import co.edu.udec.examenesacademicos.domain.model.Nota;
import co.edu.udec.examenesacademicos.domain.model.EstudianteAsignatura;
import co.edu.udec.examenesacademicos.domain.model.Evaluacion;

import java.util.List;

public interface GestionNotaUseCase {
    List<Evaluacion> obtenerEvaluacionesPorAsignatura(Long asignaturaId);
    List<EstudianteAsignatura> obtenerEstudiantesPorAsignatura(Long asignaturaId);
    Nota registrarNota(Nota nota);
    List<Nota> registrarNotasMasivamente(List<Nota> notas);
    List<Nota> consultarNotasPorEvaluacion(Long evaluacionId);
    Nota actualizarNota(Long id, Nota nota);
    void eliminarNota(Long id);
}