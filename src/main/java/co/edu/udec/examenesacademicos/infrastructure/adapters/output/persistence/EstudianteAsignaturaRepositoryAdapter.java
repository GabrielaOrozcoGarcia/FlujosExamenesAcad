package co.edu.udec.examenesacademicos.infrastructure.adapters.output.persistence;

import co.edu.udec.examenesacademicos.application.port.out.EstudianteAsignaturaRepositoryPort;
import co.edu.udec.examenesacademicos.domain.model.EstudianteAsignatura;
import co.edu.udec.examenesacademicos.infrastructure.adapters.output.mapper.EstudianteAsignaturaMapper;
import co.edu.udec.examenesacademicos.infrastructure.adapters.output.repository.EstudianteAsignaturaJpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class EstudianteAsignaturaRepositoryAdapter implements EstudianteAsignaturaRepositoryPort {

    private final EstudianteAsignaturaJpaRepository estudianteAsignaturaJpaRepository;
    private final EstudianteAsignaturaMapper estudianteAsignaturaMapper;

    public EstudianteAsignaturaRepositoryAdapter(EstudianteAsignaturaJpaRepository estudianteAsignaturaJpaRepository,
                                                 EstudianteAsignaturaMapper estudianteAsignaturaMapper) {
        this.estudianteAsignaturaJpaRepository = estudianteAsignaturaJpaRepository;
        this.estudianteAsignaturaMapper = estudianteAsignaturaMapper;
    }

    @Override
    public List<EstudianteAsignatura> findByAsignaturaId(Long asignaturaId) {
        return estudianteAsignaturaJpaRepository.findByAsignaturaId(asignaturaId).stream()
                .map(estudianteAsignaturaMapper::toDomain)
                .collect(Collectors.toList());
    }
}