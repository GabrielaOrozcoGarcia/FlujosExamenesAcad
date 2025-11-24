package co.edu.udec.examenesacademicos.infrastructure.adapters.input.rest;

import co.edu.udec.examenesacademicos.application.port.in.GestionAsignaturaUseCase;
import co.edu.udec.examenesacademicos.domain.model.Asignatura;
import co.edu.udec.examenesacademicos.infrastructure.adapters.input.dto.AsignaturaRequest;
import co.edu.udec.examenesacademicos.infrastructure.adapters.input.dto.AsignaturaResponse;
import co.edu.udec.examenesacademicos.infrastructure.adapters.input.dto.ProfesorAsignacionRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/asignaturas")
public class AsignaturaRestController {

    private final GestionAsignaturaUseCase gestionAsignaturaUseCase;

    public AsignaturaRestController(GestionAsignaturaUseCase gestionAsignaturaUseCase) {
        this.gestionAsignaturaUseCase = gestionAsignaturaUseCase;
    }

    @PostMapping
    public ResponseEntity<AsignaturaResponse> crearAsignatura(@RequestBody AsignaturaRequest request) {
        Asignatura asignatura = mapToDomain(request);
        Asignatura creada = gestionAsignaturaUseCase.crearAsignatura(asignatura);
        return ResponseEntity.ok(mapToResponse(creada));
    }

    @GetMapping("/{id}")
    public ResponseEntity<AsignaturaResponse> obtenerAsignatura(@PathVariable Long id) {
        return gestionAsignaturaUseCase.obtenerAsignaturaPorId(id)
                .map(this::mapToResponse)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping
    public ResponseEntity<List<AsignaturaResponse>> obtenerTodasLasAsignaturas() {
        List<AsignaturaResponse> asignaturas = gestionAsignaturaUseCase.obtenerTodasLasAsignaturas()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(asignaturas);
    }

    @PutMapping("/{id}")
    public ResponseEntity<AsignaturaResponse> actualizarAsignatura(
            @PathVariable Long id, @RequestBody AsignaturaRequest request) {
        Asignatura asignatura = mapToDomain(request);
        Asignatura actualizada = gestionAsignaturaUseCase.actualizarAsignatura(id, asignatura);
        return ResponseEntity.ok(mapToResponse(actualizada));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarAsignatura(@PathVariable Long id) {
        gestionAsignaturaUseCase.eliminarAsignatura(id);
        return ResponseEntity.noContent().build();
    }


    private Asignatura mapToDomain(AsignaturaRequest request) {
        return new Asignatura(
                null, // id se genera automáticamente
                request.getIdCurso(),
                request.getIdProfesor(),
                request.getNombreAsignatura(),
                request.getCreditos(),
                request.getDescripcionAsignatura(),
                request.getAnioAcademico(),
                request.getSemestre(),
                request.getHorario()
        );
    }

    private AsignaturaResponse mapToResponse(Asignatura asignatura) {
        AsignaturaResponse response = new AsignaturaResponse();
        response.setIdAsignatura(asignatura.getIdAsignatura());
        response.setIdCurso(asignatura.getIdCurso());
        response.setIdProfesor(asignatura.getIdProfesor());
        response.setNombreAsignatura(asignatura.getNombreAsignatura());
        response.setCreditos(asignatura.getCreditos());
        response.setDescripcionAsignatura(asignatura.getDescripcionAsignatura());
        response.setAnioAcademico(asignatura.getAnioAcademico());
        response.setSemestre(asignatura.getSemestre());
        response.setHorario(asignatura.getHorario());
        return response;
    }

    @PostMapping("/{id}/profesores")
    public ResponseEntity<AsignaturaResponse> asignarProfesor(
            @PathVariable Long id,
            @RequestBody ProfesorAsignacionRequest request) {
        Asignatura asignatura = gestionAsignaturaUseCase.asignarProfesor(id, request.getIdProfesor());
        return ResponseEntity.ok(mapToResponse(asignatura));
    }
}