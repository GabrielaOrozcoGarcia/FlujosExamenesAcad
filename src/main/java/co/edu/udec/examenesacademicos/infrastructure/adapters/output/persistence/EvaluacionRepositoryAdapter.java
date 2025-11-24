package co.edu.udec.examenesacademicos.infrastructure.adapters.output.persistence;

import co.edu.udec.examenesacademicos.application.port.out.EvaluacionRepositoryPort;
import co.edu.udec.examenesacademicos.domain.model.Evaluacion;
import co.edu.udec.examenesacademicos.infrastructure.adapters.output.mapper.EvaluacionMapper;
import co.edu.udec.examenesacademicos.infrastructure.adapters.output.repository.EvaluacionJpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
public class EvaluacionRepositoryAdapter implements EvaluacionRepositoryPort {

    private final EvaluacionJpaRepository evaluacionJpaRepository;
    private final EvaluacionMapper evaluacionMapper;

    public EvaluacionRepositoryAdapter(EvaluacionJpaRepository evaluacionJpaRepository, EvaluacionMapper evaluacionMapper) {
        this.evaluacionJpaRepository = evaluacionJpaRepository;
        this.evaluacionMapper = evaluacionMapper;
    }

    @Override
    public List<Evaluacion> findByAsignaturaId(Long asignaturaId) {
        return evaluacionJpaRepository.findByAsignaturaId(asignaturaId).stream()
                .map(evaluacionMapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public Optional<Evaluacion> findById(Long id) {
        return evaluacionJpaRepository.findById(id)
                .map(evaluacionMapper::toDomain);
    }
}