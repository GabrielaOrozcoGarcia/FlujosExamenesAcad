package co.edu.udec.examenesacademicos.application.port.out;

import co.edu.udec.examenesacademicos.domain.model.Nota;
import java.util.List;

public interface NotaRepositoryPort {
    Nota save(Nota nota);
    List<Nota> saveAll(List<Nota> notas);
    List<Nota> findByEvaluacionId(Long evaluacionId);
    List<Nota> findByEvaluacionIdAndEstudianteId(Long evaluacionId, Long estudianteId);
    void deleteById(Long id);
    Nota findById(Long id);
}