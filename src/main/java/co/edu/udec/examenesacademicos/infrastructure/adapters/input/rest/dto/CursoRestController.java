package co.edu.udec.examenesacademicos.infrastructure.adapters.input.rest.dto;

import co.edu.udec.examenesacademicos.application.port.in.GestionCursoUseCase;
import co.edu.udec.examenesacademicos.domain.model.Curso;
import co.edu.udec.examenesacademicos.infrastructure.adapters.input.rest.dto.CursoRequest;
import co.edu.udec.examenesacademicos.infrastructure.adapters.input.rest.dto.CursoResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/cursos")
public class CursoRestController {

    private final GestionCursoUseCase gestionCursoUseCase;

    public CursoRestController(GestionCursoUseCase gestionCursoUseCase) {
        this.gestionCursoUseCase = gestionCursoUseCase;
    }

    @PostMapping
    public ResponseEntity<CursoResponse> crearCurso(@RequestBody CursoRequest request) {
        Curso curso = mapToDomain(request);
        Curso creado = gestionCursoUseCase.crearCurso(curso);
        return ResponseEntity.ok(mapToResponse(creado));
    }

    @GetMapping("/{id}")
    public ResponseEntity<CursoResponse> obtenerCurso(@PathVariable Long id) {
        return gestionCursoUseCase.obtenerCursoPorId(id)
                .map(this::mapToResponse)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping
    public ResponseEntity<List<CursoResponse>> obtenerTodosLosCursos() {
        List<CursoResponse> cursos = gestionCursoUseCase.obtenerTodosLosCursos()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(cursos);
    }

    @GetMapping("/filtro")
    public ResponseEntity<List<CursoResponse>> obtenerCursosPorAnioYSemestre(
            @RequestParam String anioAcademico,
            @RequestParam String semestre) {
        List<CursoResponse> cursos = gestionCursoUseCase.obtenerCursosPorAnioYSemestre(anioAcademico, semestre)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(cursos);
    }

    @PutMapping("/{id}")
    public ResponseEntity<CursoResponse> actualizarCurso(
            @PathVariable Long id, @RequestBody CursoRequest request) {
        Curso curso = mapToDomain(request);
        Curso actualizado = gestionCursoUseCase.actualizarCurso(id, curso);
        return ResponseEntity.ok(mapToResponse(actualizado));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarCurso(@PathVariable Long id) {
        gestionCursoUseCase.eliminarCurso(id);
        return ResponseEntity.noContent().build();
    }

    private Curso mapToDomain(CursoRequest request) {
        return new Curso(
                null, // id se genera automáticamente
                request.getNombreCurso(),
                request.getDescripcionCurso(),
                request.getAnioAcademico(),
                request.getSemestre(),
                request.getCapacidadMaxima()
        );
    }

    private CursoResponse mapToResponse(Curso curso) {
        CursoResponse response = new CursoResponse();
        response.setIdCurso(curso.getIdCurso());
        response.setNombreCurso(curso.getNombreCurso());
        response.setDescripcionCurso(curso.getDescripcionCurso());
        response.setAnioAcademico(curso.getAnioAcademico());
        response.setSemestre(curso.getSemestre());
        response.setCapacidadMaxima(curso.getCapacidadMaxima());
        return response;
    }
}