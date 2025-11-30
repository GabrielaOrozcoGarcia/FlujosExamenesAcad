package co.edu.udec.examenesacademicos.domain.service;

import co.edu.udec.examenesacademicos.application.port.in.GestionTemaUseCase;
import co.edu.udec.examenesacademicos.application.port.out.TemaRepositoryPort;
import co.edu.udec.examenesacademicos.domain.model.Tema;
import java.util.List;
import java.util.Optional;

public class GestionTemaService implements GestionTemaUseCase {

    private final TemaRepositoryPort temaRepositoryPort;

    public GestionTemaService(TemaRepositoryPort temaRepositoryPort) {
        this.temaRepositoryPort = temaRepositoryPort;
    }

    @Override
    public Tema crearTema(Tema tema) {
        // Validaciones de negocio
        if (tema.getNombreTema() == null || tema.getNombreTema().trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del tema es requerido");
        }
        if (tema.getIdAsignatura() == null) {
            throw new IllegalArgumentException("El ID de la asignatura es requerido");
        }
        if (tema.getNivelDificultadTema() == null || tema.getNivelDificultadTema().trim().isEmpty()) {
            throw new IllegalArgumentException("El nivel de dificultad es requerido");
        }

        return temaRepositoryPort.save(tema);
    }

    @Override
    public Optional<Tema> obtenerTemaPorId(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("ID de tema invalido");
        }
        return temaRepositoryPort.findById(id);
    }

    @Override
    public List<Tema> obtenerTemasPorAsignatura(Long idAsignatura) {
        if (idAsignatura == null || idAsignatura <= 0) {
            throw new IllegalArgumentException("ID de asignatura invalido");
        }
        return temaRepositoryPort.findByAsignaturaId(idAsignatura);
    }

    @Override
    public Tema actualizarTema(Long id, Tema tema) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("ID de tema invalido");
        }

        // Verificar que el tema existe
        Optional<Tema> temaExistente = temaRepositoryPort.findById(id);
        if (temaExistente.isEmpty()) {
            throw new IllegalArgumentException("Tema no encontrado con ID: " + id);
        }

        // Validaciones de negocio
        if (tema.getNombreTema() == null || tema.getNombreTema().trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del tema es requerido");
        }
        if (tema.getNivelDificultadTema() == null || tema.getNivelDificultadTema().trim().isEmpty()) {
            throw new IllegalArgumentException("El nivel de dificultad es requerido");
        }

        // Mantener el ID original
        tema.setIdTema(id);
        return temaRepositoryPort.save(tema);
    }

    @Override
    public void eliminarTema(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("ID de tema invalido");
        }

        // Verificar que el tema existe
        if (!temaRepositoryPort.existsById(id)) {
            throw new IllegalArgumentException("Tema no encontrado con ID: " + id);
        }

        temaRepositoryPort.deleteById(id);
    }
}