package co.edu.udec.examenesacademicos.infrastructure.adapters.output.persistence;

import co.edu.udec.examenesacademicos.application.port.out.NotaRepositoryPort;
import co.edu.udec.examenesacademicos.domain.model.Nota;
import co.edu.udec.examenesacademicos.infrastructure.adapters.output.mapper.NotaMapper;
import co.edu.udec.examenesacademicos.infrastructure.adapters.output.repository.NotaJpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class NotaRepositoryAdapter implements NotaRepositoryPort {

    private final NotaJpaRepository notaJpaRepository;
    private final NotaMapper notaMapper;

    public NotaRepositoryAdapter(NotaJpaRepository notaJpaRepository, NotaMapper notaMapper) {
        this.notaJpaRepository = notaJpaRepository;
        this.notaMapper = notaMapper;
    }

    @Override
    public Nota save(Nota nota) {
        return notaMapper.toDomain(notaJpaRepository.save(notaMapper.toEntity(nota)));
    }

    @Override
    public List<Nota> saveAll(List<Nota> notas) {
        List<Nota> savedNotas = notaJpaRepository.saveAll(
                notas.stream().map(notaMapper::toEntity).collect(Collectors.toList())
        ).stream().map(notaMapper::toDomain).collect(Collectors.toList());
        return savedNotas;
    }

    @Override
    public List<Nota> findByEvaluacionId(Long evaluacionId) {
        return notaJpaRepository.findByEvaluacionId(evaluacionId).stream()
                .map(notaMapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<Nota> findByEvaluacionIdAndEstudianteId(Long evaluacionId, Long estudianteId) {
        return notaJpaRepository.findByEvaluacionIdAndEstudianteId(evaluacionId, estudianteId).stream()
                .map(notaMapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public void deleteById(Long id) {
        notaJpaRepository.deleteById(id);
    }

    @Override
    public Nota findById(Long id) {
        return notaJpaRepository.findById(id)
                .map(notaMapper::toDomain)
                .orElse(null);
    }
}