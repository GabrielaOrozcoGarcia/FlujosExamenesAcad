package co.edu.udec.examenesacademicos.infrastructure.adapters.input.rest;

import co.edu.udec.examenesacademicos.application.port.in.GestionTemaUseCase;
import co.edu.udec.examenesacademicos.domain.model.Tema;
import co.edu.udec.examenesacademicos.infrastructure.adapters.input.dto.TemaRequest;
import co.edu.udec.examenesacademicos.infrastructure.adapters.input.dto.TemaResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/temas")
public class TemaRestController {

    private final GestionTemaUseCase gestionTemaUseCase;

    public TemaRestController(GestionTemaUseCase gestionTemaUseCase) {
        this.gestionTemaUseCase = gestionTemaUseCase;
    }

    @PostMapping
    public ResponseEntity<TemaResponse> crearTema(@RequestBody TemaRequest request) {
        Tema tema = mapToDomain(request);
        Tema creado = gestionTemaUseCase.crearTema(tema);
        return ResponseEntity.ok(mapToResponse(creado));
    }

    @GetMapping("/{id}")
    public ResponseEntity<TemaResponse> obtenerTema(@PathVariable Long id) {
        return gestionTemaUseCase.obtenerTemaPorId(id)
                .map(this::mapToResponse)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/asignatura/{idAsignatura}")
    public ResponseEntity<List<TemaResponse>> obtenerTemasPorAsignatura(@PathVariable Long idAsignatura) {
        List<TemaResponse> temas = gestionTemaUseCase.obtenerTemasPorAsignatura(idAsignatura)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(temas);
    }

    @PutMapping("/{id}")
    public ResponseEntity<TemaResponse> actualizarTema(@PathVariable Long id, @RequestBody TemaRequest request) {
        Tema tema = mapToDomain(request);
        Tema actualizado = gestionTemaUseCase.actualizarTema(id, tema);
        return ResponseEntity.ok(mapToResponse(actualizado));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarTema(@PathVariable Long id) {
        gestionTemaUseCase.eliminarTema(id);
        return ResponseEntity.noContent().build();
    }

    private Tema mapToDomain(TemaRequest request) {
        return new Tema(
                null, // id se genera automáticamente
                request.getIdAsignatura(),
                request.getNombreTema(),
                request.getDescripcionTema(),
                request.getRecursos(),
                request.getNivelDificultadTema()
        );
    }

    private TemaResponse mapToResponse(Tema tema) {
        TemaResponse response = new TemaResponse();
        response.setIdTema(tema.getIdTema());
        response.setIdAsignatura(tema.getIdAsignatura());
        response.setNombreTema(tema.getNombreTema());
        response.setDescripcionTema(tema.getDescripcionTema());
        response.setRecursos(tema.getRecursos());
        response.setNivelDificultadTema(tema.getNivelDificultadTema());
        return response;
    }
}