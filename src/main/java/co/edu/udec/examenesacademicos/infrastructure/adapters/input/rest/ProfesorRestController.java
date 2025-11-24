package co.edu.udec.examenesacademicos.infrastructure.adapters.input.rest;

import co.edu.udec.examenesacademicos.application.port.in.GestionProfesorUseCase;
import co.edu.udec.examenesacademicos.domain.model.Profesor;
import co.edu.udec.examenesacademicos.infrastructure.adapters.input.dto.ProfesorRequest;
import co.edu.udec.examenesacademicos.infrastructure.adapters.input.dto.ProfesorResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/profesores")
public class ProfesorRestController {

    private final GestionProfesorUseCase gestionProfesorUseCase;

    public ProfesorRestController(GestionProfesorUseCase gestionProfesorUseCase) {
        this.gestionProfesorUseCase = gestionProfesorUseCase;
    }

    @PostMapping
    public ResponseEntity<ProfesorResponse> crearProfesor(@RequestBody ProfesorRequest request) {
        Profesor profesor = mapToDomain(request);
        Profesor creado = gestionProfesorUseCase.crearProfesor(profesor);
        return ResponseEntity.ok(mapToResponse(creado));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProfesorResponse> obtenerProfesor(@PathVariable Long id) {
        return gestionProfesorUseCase.obtenerProfesorPorId(id)
                .map(this::mapToResponse)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping
    public ResponseEntity<List<ProfesorResponse>> obtenerTodosLosProfesores() {
        List<ProfesorResponse> profesores = gestionProfesorUseCase.obtenerTodosLosProfesores()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(profesores);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProfesorResponse> actualizarProfesor(
            @PathVariable Long id, @RequestBody ProfesorRequest request) {
        Profesor profesor = mapToDomain(request);
        Profesor actualizado = gestionProfesorUseCase.actualizarProfesor(id, profesor);
        return ResponseEntity.ok(mapToResponse(actualizado));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarProfesor(@PathVariable Long id) {
        gestionProfesorUseCase.eliminarProfesor(id);
        return ResponseEntity.noContent().build();
    }

    private Profesor mapToDomain(ProfesorRequest request) {
        Profesor profesor = new Profesor();
        profesor.setCodigoProfesor(request.getCodigoProfesor());
        profesor.setNombres(request.getNombres());
        profesor.setApellidos(request.getApellidos());
        profesor.setEmail(request.getEmail());
        profesor.setTelefono(request.getTelefono());
        profesor.setEspecialidad(request.getEspecialidad());
        profesor.setAñosExperiencia(request.getAñosExperiencia());
        profesor.setTipoContrato(request.getTipoContrato());
        profesor.setActivo(request.getActivo());
        return profesor;
    }

    private ProfesorResponse mapToResponse(Profesor profesor) {
        ProfesorResponse response = new ProfesorResponse();
        response.setIdProfesor(profesor.getIdProfesor());
        response.setCodigoProfesor(profesor.getCodigoProfesor());
        response.setNombres(profesor.getNombres());
        response.setApellidos(profesor.getApellidos());
        response.setEmail(profesor.getEmail());
        response.setTelefono(profesor.getTelefono());
        response.setEspecialidad(profesor.getEspecialidad());
        response.setAñosExperiencia(profesor.getAñosExperiencia());
        response.setTipoContrato(profesor.getTipoContrato());
        response.setActivo(profesor.getActivo());
        return response;
    }
}