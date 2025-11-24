package co.edu.udec.examenesacademicos.infrastructure.adapters.input.rest;

import co.edu.udec.examenesacademicos.application.port.in.GestionNotaUseCase;
import co.edu.udec.examenesacademicos.domain.model.*;
import co.edu.udec.examenesacademicos.infrastructure.adapters.input.dto.EstudianteAsignaturaResponse;
import co.edu.udec.examenesacademicos.infrastructure.adapters.input.dto.EvaluacionResponse;
import co.edu.udec.examenesacademicos.infrastructure.adapters.input.dto.NotaRequest;
import co.edu.udec.examenesacademicos.infrastructure.adapters.input.dto.NotaResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/notas")
public class NotaRestController {

    private final GestionNotaUseCase gestionNotaUseCase;

    public NotaRestController(GestionNotaUseCase gestionNotaUseCase) {
        this.gestionNotaUseCase = gestionNotaUseCase;
    }

    @GetMapping("/asignatura/{asignaturaId}/evaluaciones")
    public ResponseEntity<List<EvaluacionResponse>> obtenerEvaluacionesPorAsignatura(@PathVariable Long asignaturaId) {
        List<Evaluacion> evaluaciones = gestionNotaUseCase.obtenerEvaluacionesPorAsignatura(asignaturaId);
        List<EvaluacionResponse> response = evaluaciones.stream()
                .map(this::mapToEvaluacionResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/asignatura/{asignaturaId}/estudiantes")
    public ResponseEntity<List<EstudianteAsignaturaResponse>> obtenerEstudiantesPorAsignatura(@PathVariable Long asignaturaId) {
        List<EstudianteAsignatura> estudiantes = gestionNotaUseCase.obtenerEstudiantesPorAsignatura(asignaturaId);
        List<EstudianteAsignaturaResponse> response = estudiantes.stream()
                .map(this::mapToEstudianteResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(response);
    }

    @PostMapping
    public ResponseEntity<NotaResponse> registrarNota(@RequestBody NotaRequest request) {
        Nota nota = mapToDomain(request);
        Nota notaRegistrada = gestionNotaUseCase.registrarNota(nota);
        return ResponseEntity.ok(mapToResponse(notaRegistrada));
    }

    @PostMapping("/masivo")
    public ResponseEntity<List<NotaResponse>> registrarNotasMasivamente(@RequestBody List<NotaRequest> requests) {
        List<Nota> notas = requests.stream()
                .map(this::mapToDomain)
                .collect(Collectors.toList());

        List<Nota> notasRegistradas = gestionNotaUseCase.registrarNotasMasivamente(notas);
        List<NotaResponse> response = notasRegistradas.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());

        return ResponseEntity.ok(response);
    }

    @GetMapping("/evaluacion/{evaluacionId}")
    public ResponseEntity<List<NotaResponse>> consultarNotasPorEvaluacion(@PathVariable Long evaluacionId) {
        List<Nota> notas = gestionNotaUseCase.consultarNotasPorEvaluacion(evaluacionId);
        List<NotaResponse> response = notas.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<NotaResponse> actualizarNota(@PathVariable Long id, @RequestBody NotaRequest request) {
        Nota nota = mapToDomain(request);
        Nota notaActualizada = gestionNotaUseCase.actualizarNota(id, nota);
        return ResponseEntity.ok(mapToResponse(notaActualizada));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarNota(@PathVariable Long id) {
        gestionNotaUseCase.eliminarNota(id);
        return ResponseEntity.noContent().build();
    }

    // Métodos de mapeo
    private Nota mapToDomain(NotaRequest request) {
        return new Nota(
                request.getValor(),
                null,
                request.getGrupo(),
                request.getEvaluacionId(),
                request.getEstudianteId()
        );
    }

    private NotaResponse mapToResponse(Nota nota) {
        NotaResponse response = new NotaResponse();
        response.setId(nota.getId());
        response.setValor(nota.getValor());
        response.setFechaRegistro(nota.getFechaRegistro());
        response.setGrupo(nota.getGrupo());
        response.setEvaluacionId(nota.getEvaluacionId());
        response.setEstudianteId(nota.getEstudianteId());
        return response;
    }

    private EstudianteAsignaturaResponse mapToEstudianteResponse(EstudianteAsignatura estudiante) {
        EstudianteAsignaturaResponse response = new EstudianteAsignaturaResponse();
        response.setId(estudiante.getId());
        response.setEstudianteId(estudiante.getEstudianteId());
        response.setAsignaturaId(estudiante.getAsignaturaId());
        response.setNombreEstudiante(estudiante.getNombreEstudiante());
        response.setCodigoEstudiante(estudiante.getCodigoEstudiante());
        return response;
    }

    private EvaluacionResponse mapToEvaluacionResponse(Evaluacion evaluacion) {
        EvaluacionResponse response = new EvaluacionResponse();
        response.setId(evaluacion.getId());
        response.setNombre(evaluacion.getNombre());
        response.setTipo(evaluacion.getTipo());
        response.setDescripcion(evaluacion.getDescripcion());
        response.setPorcentaje(evaluacion.getPorcentaje());
        response.setFechaCreacion(evaluacion.getFechaCreacion());
        response.setFechaActualizacion(evaluacion.getFechaActualizacion());
        response.setAsignaturaId(evaluacion.getAsignaturaId());
        return response;
    }
}