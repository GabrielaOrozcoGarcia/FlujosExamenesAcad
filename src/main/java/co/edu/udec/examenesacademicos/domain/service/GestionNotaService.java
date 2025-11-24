package co.edu.udec.examenesacademicos.domain.service;

import co.edu.udec.examenesacademicos.application.port.in.GestionNotaUseCase;
import co.edu.udec.examenesacademicos.application.port.out.*;
import co.edu.udec.examenesacademicos.domain.model.*;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class GestionNotaService implements GestionNotaUseCase {

    private final NotaRepositoryPort notaRepositoryPort;
    private final EstudianteAsignaturaRepositoryPort estudianteAsignaturaRepositoryPort;
    private final EvaluacionRepositoryPort evaluacionRepositoryPort;
    private final UsuarioRepositoryPort usuarioRepositoryPort;

    public GestionNotaService(NotaRepositoryPort notaRepositoryPort,
                              EstudianteAsignaturaRepositoryPort estudianteAsignaturaRepositoryPort,
                              EvaluacionRepositoryPort evaluacionRepositoryPort,
                              UsuarioRepositoryPort usuarioRepositoryPort) {
        this.notaRepositoryPort = notaRepositoryPort;
        this.estudianteAsignaturaRepositoryPort = estudianteAsignaturaRepositoryPort;
        this.evaluacionRepositoryPort = evaluacionRepositoryPort;
        this.usuarioRepositoryPort = usuarioRepositoryPort;
    }

    @Override
    public List<Evaluacion> obtenerEvaluacionesPorAsignatura(Long asignaturaId) {
        return evaluacionRepositoryPort.findByAsignaturaId(asignaturaId);
    }

    @Override
    public List<EstudianteAsignatura> obtenerEstudiantesPorAsignatura(Long asignaturaId) {
        return estudianteAsignaturaRepositoryPort.findByAsignaturaId(asignaturaId);
    }

    @Override
    public Nota registrarNota(Nota nota) {
        validarEvaluacionExistente(nota.getEvaluacionId());
        validarEstudianteExistente(nota.getEstudianteId());
        nota.setFechaRegistro(LocalDateTime.now());
        return notaRepositoryPort.save(nota);
    }

    @Override
    public List<Nota> registrarNotasMasivamente(List<Nota> notas) {
        if (notas == null || notas.isEmpty()) {
            throw new IllegalArgumentException("La lista de notas no puede estar vacía");
        }

        Long evaluacionId = notas.get(0).getEvaluacionId();
        validarEvaluacionExistente(evaluacionId);

        notas.forEach(nota -> {
            validarEstudianteExistente(nota.getEstudianteId());
            nota.setFechaRegistro(LocalDateTime.now());
        });

        return notaRepositoryPort.saveAll(notas);
    }

    @Override
    public List<Nota> consultarNotasPorEvaluacion(Long evaluacionId) {
        validarEvaluacionExistente(evaluacionId);
        return notaRepositoryPort.findByEvaluacionId(evaluacionId);
    }

    @Override
    public Nota actualizarNota(Long id, Nota nota) {
        Nota notaExistente = notaRepositoryPort.findById(id);
        if (notaExistente == null) {
            throw new IllegalArgumentException("Nota no encontrada con ID: " + id);
        }

        if (!notaExistente.getEstudianteId().equals(nota.getEstudianteId())) {
            validarEstudianteExistente(nota.getEstudianteId());
        }

        notaExistente.setValor(nota.getValor());
        notaExistente.setGrupo(nota.getGrupo());
        notaExistente.setEstudianteId(nota.getEstudianteId());

        return notaRepositoryPort.save(notaExistente);
    }

    @Override
    public void eliminarNota(Long id) {
        notaRepositoryPort.deleteById(id);
    }

    private void validarEvaluacionExistente(Long evaluacionId) {
        Optional<Evaluacion> evaluacion = evaluacionRepositoryPort.findById(evaluacionId);
        if (evaluacion.isEmpty()) {
            throw new IllegalArgumentException("Evaluación no encontrada con ID: " + evaluacionId);
        }
    }

    private void validarEstudianteExistente(Long estudianteId) {
        Optional<Usuario> estudiante = usuarioRepositoryPort.findById(estudianteId);
        if (estudiante.isEmpty() || !"ESTUDIANTE".equals(estudiante.get().getTipo())) {
            throw new IllegalArgumentException("Estudiante no encontrado con ID: " + estudianteId);
        }
    }
}