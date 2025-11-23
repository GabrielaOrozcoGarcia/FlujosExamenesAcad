package co.edu.udec.examenesacademicos.infrastructure.adapters.output.persistence;

import co.edu.udec.examenesacademicos.application.port.out.TemaRepositoryPort;
import co.edu.udec.examenesacademicos.domain.model.Tema;
import co.edu.udec.examenesacademicos.infrastructure.adapters.output.persistence.entity.TemaEntity;
import co.edu.udec.examenesacademicos.infrastructure.adapters.output.persistence.mapper.TemaMapper;
import co.edu.udec.examenesacademicos.infrastructure.adapters.output.persistence.repository.TemaJpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
public class TemaRepositoryAdapter implements TemaRepositoryPort {

    private final TemaJpaRepository temaJpaRepository;
    private final TemaMapper temaMapper;

    public TemaRepositoryAdapter(TemaJpaRepository temaJpaRepository, TemaMapper temaMapper) {
        this.temaJpaRepository = temaJpaRepository;
        this.temaMapper = temaMapper;
    }

    @Override
    public Tema save(Tema tema) {
        TemaEntity entity = temaMapper.toEntity(tema);
        TemaEntity savedEntity = temaJpaRepository.save(entity);
        return temaMapper.toDomain(savedEntity);
    }

    @Override
    public Optional<Tema> findById(Long id) {
        return temaJpaRepository.findById(id)
                .map(temaMapper::toDomain);
    }

    @Override
    public List<Tema> findByAsignaturaId(Long idAsignatura) {
        return temaJpaRepository.findByIdAsignatura(idAsignatura)
                .stream()
                .map(temaMapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<Tema> findAll() {
        return temaJpaRepository.findAll()
                .stream()
                .map(temaMapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public void deleteById(Long id) {
        temaJpaRepository.deleteById(id);
    }

    @Override
    public boolean existsById(Long id) {
        return temaJpaRepository.existsById(id);
    }
}