package co.edu.udec.examenesacademicos.domain.service;

import co.edu.udec.examenesacademicos.application.port.in.GestionCursoUseCase;
import co.edu.udec.examenesacademicos.application.port.out.CursoRepositoryPort;
import co.edu.udec.examenesacademicos.domain.model.Curso;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class GestionCursoService implements GestionCursoUseCase {

    private final CursoRepositoryPort cursoRepository;

    public GestionCursoService(CursoRepositoryPort cursoRepository) {
        this.cursoRepository = cursoRepository;
    }

    @Override
    public Curso crearCurso(Curso curso) {
        return cursoRepository.save(curso);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Curso> obtenerCursoPorId(Long id) {
        return cursoRepository.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Curso> obtenerTodosLosCursos() {
        return cursoRepository.findAll();
    }

    @Override
    public Curso actualizarCurso(Long id, Curso cursoActualizado) {
        return cursoRepository.findById(id)
                .map(cursoExistente -> {
                    cursoExistente.setNombreCurso(cursoActualizado.getNombreCurso());
                    cursoExistente.setDescripcionCurso(cursoActualizado.getDescripcionCurso());
                    cursoExistente.setAnioAcademico(cursoActualizado.getAnioAcademico());
                    cursoExistente.setSemestre(cursoActualizado.getSemestre());
                    cursoExistente.setCapacidadMaxima(cursoActualizado.getCapacidadMaxima());
                    return cursoRepository.save(cursoExistente);
                })
                .orElseThrow(() -> new RuntimeException("Curso no encontrado con id: " + id));
    }

    @Override
    public void eliminarCurso(Long id) {
        cursoRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Curso> obtenerCursosPorAnioYSemestre(String anioAcademico, String semestre) {
        return cursoRepository.findByAnioAcademicoAndSemestre(anioAcademico, semestre);
    }
}