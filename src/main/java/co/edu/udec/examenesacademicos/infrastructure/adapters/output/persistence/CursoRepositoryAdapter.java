package co.edu.udec.examenesacademicos.infrastructure.adapters.output.persistence;

import co.edu.udec.examenesacademicos.application.port.out.CursoRepositoryPort;
import co.edu.udec.examenesacademicos.domain.model.Curso;
import co.edu.udec.examenesacademicos.infrastructure.adapters.output.persistence.entity.CursoEntity;
import co.edu.udec.examenesacademicos.infrastructure.adapters.output.persistence.mapper.CursoMapper;
import co.edu.udec.examenesacademicos.infrastructure.adapters.output.persistence.repository.CursoJpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
public class CursoRepositoryAdapter implements CursoRepositoryPort {

    private final CursoJpaRepository cursoJpaRepository;
    private final CursoMapper cursoMapper;

    public CursoRepositoryAdapter(CursoJpaRepository cursoJpaRepository, CursoMapper cursoMapper) {
        this.cursoJpaRepository = cursoJpaRepository;
        this.cursoMapper = cursoMapper;
    }

    @Override
    public Curso save(Curso curso) {
        CursoEntity entity = cursoMapper.toEntity(curso);
        CursoEntity savedEntity = cursoJpaRepository.save(entity);
        return cursoMapper.toDomain(savedEntity);
    }

    @Override
    public Optional<Curso> findById(Long id) {
        return cursoJpaRepository.findById(id)
                .map(cursoMapper::toDomain);
    }

    @Override
    public List<Curso> findAll() {
        return cursoJpaRepository.findAll()
                .stream()
                .map(cursoMapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<Curso> findByAnioAcademicoAndSemestre(String anioAcademico, String semestre) {
        return cursoJpaRepository.findByAnioAcademicoAndSemestre(anioAcademico, semestre)
                .stream()
                .map(cursoMapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public void deleteById(Long id) {
        cursoJpaRepository.deleteById(id);
    }

    @Override
    public boolean existsById(Long id) {
        return cursoJpaRepository.existsById(id);
    }
}