package co.edu.udec.examenesacademicos.infrastructure.adapters.output.persistence;

import co.edu.udec.examenesacademicos.application.port.out.ProfesorRepositoryPort;
import co.edu.udec.examenesacademicos.domain.model.Profesor;
import co.edu.udec.examenesacademicos.infrastructure.adapters.output.persistence.entity.ProfesorEntity;
import co.edu.udec.examenesacademicos.infrastructure.adapters.output.persistence.mapper.ProfesorMapper;
import co.edu.udec.examenesacademicos.infrastructure.adapters.output.persistence.repository.ProfesorJpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
public class ProfesorRepositoryAdapter implements ProfesorRepositoryPort {

    private final ProfesorJpaRepository profesorJpaRepository;
    private final ProfesorMapper profesorMapper;
    private final ProfesorAsignaturaRepositoryAdapter profesorAsignaturaRepositoryAdapter;

    public ProfesorRepositoryAdapter(ProfesorJpaRepository profesorJpaRepository,
                                     ProfesorMapper profesorMapper,
                                     ProfesorAsignaturaRepositoryAdapter profesorAsignaturaRepositoryAdapter) {
        this.profesorJpaRepository = profesorJpaRepository;
        this.profesorMapper = profesorMapper;
        this.profesorAsignaturaRepositoryAdapter = profesorAsignaturaRepositoryAdapter;
    }

    @Override
    public Profesor save(Profesor profesor) {
        ProfesorEntity entity = profesorMapper.toEntity(profesor);
        ProfesorEntity savedEntity = profesorJpaRepository.save(entity);
        return profesorMapper.toDomain(savedEntity);
    }

    @Override
    public Optional<Profesor> findById(Long id) {
        return profesorJpaRepository.findById(id)
                .map(profesorMapper::toDomain);
    }

    @Override
    public List<Profesor> findAll() {
        return profesorJpaRepository.findAll()
                .stream()
                .map(profesorMapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public void deleteById(Long id) {
        profesorJpaRepository.deleteById(id);
    }

    @Override
    public boolean existsById(Long id) {
        return profesorJpaRepository.existsById(id);
    }

    @Override
    public void asignarProfesor(Long idAsignatura, Long idProfesor) {
        // Verificar que el profesor existe
        if (!profesorJpaRepository.existsById(idProfesor)) {
            throw new RuntimeException("Profesor no encontrado con id: " + idProfesor);
        }

        // Delegar la asignación al adapter específico de ProfesorAsignatura
        profesorAsignaturaRepositoryAdapter.asignarProfesor(idAsignatura, idProfesor);
    }
}