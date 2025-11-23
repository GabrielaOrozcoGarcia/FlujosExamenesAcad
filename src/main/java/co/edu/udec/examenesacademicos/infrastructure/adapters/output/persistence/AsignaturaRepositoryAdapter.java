package co.edu.udec.examenesacademicos.infrastructure.adapters.output.persistence;

import co.edu.udec.examenesacademicos.application.port.out.AsignaturaRepositoryPort;
import co.edu.udec.examenesacademicos.domain.model.Asignatura;
import co.edu.udec.examenesacademicos.infrastructure.adapters.output.persistence.entity.AsignaturaEntity;
import co.edu.udec.examenesacademicos.infrastructure.adapters.output.persistence.mapper.AsignaturaMapper;
import co.edu.udec.examenesacademicos.infrastructure.adapters.output.persistence.repository.AsignaturaJpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
public class AsignaturaRepositoryAdapter implements AsignaturaRepositoryPort {

    private final AsignaturaJpaRepository asignaturaJpaRepository;
    private final AsignaturaMapper asignaturaMapper;

    public AsignaturaRepositoryAdapter(AsignaturaJpaRepository asignaturaJpaRepository,
                                       AsignaturaMapper asignaturaMapper) {
        this.asignaturaJpaRepository = asignaturaJpaRepository;
        this.asignaturaMapper = asignaturaMapper;
    }

    @Override
    public Asignatura save(Asignatura asignatura) {
        AsignaturaEntity entity = asignaturaMapper.toEntity(asignatura);
        AsignaturaEntity savedEntity = asignaturaJpaRepository.save(entity);
        return asignaturaMapper.toDomain(savedEntity);
    }

    @Override
    public Optional<Asignatura> findById(Long id) {
        return asignaturaJpaRepository.findById(id)
                .map(asignaturaMapper::toDomain);
    }

    @Override
    public List<Asignatura> findAll() {
        return asignaturaJpaRepository.findAll()
                .stream()
                .map(asignaturaMapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public void deleteById(Long id) {
        asignaturaJpaRepository.deleteById(id);
    }

    @Override
    public boolean existsById(Long id) {
        return asignaturaJpaRepository.existsById(id);
    }
}