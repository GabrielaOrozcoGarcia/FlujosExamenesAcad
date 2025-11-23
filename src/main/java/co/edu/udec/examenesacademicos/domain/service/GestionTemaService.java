package co.edu.udec.examenesacademicos.domain.service;

import co.edu.udec.examenesacademicos.application.port.in.GestionTemaUseCase;
import co.edu.udec.examenesacademicos.application.port.out.TemaRepositoryPort;
import co.edu.udec.examenesacademicos.domain.model.Tema;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class GestionTemaService implements GestionTemaUseCase {

    private final TemaRepositoryPort temaRepository;

    public GestionTemaService(TemaRepositoryPort temaRepository) {
        this.temaRepository = temaRepository;
    }

    @Override
    public Tema crearTema(Tema tema) {
        return temaRepository.save(tema);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Tema> obtenerTemaPorId(Long id) {
        return temaRepository.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Tema> obtenerTemasPorAsignatura(Long idAsignatura) {
        return temaRepository.findByAsignaturaId(idAsignatura);
    }

    @Override
    public Tema actualizarTema(Long id, Tema temaActualizado) {
        return temaRepository.findById(id)
                .map(temaExistente -> {
                    temaExistente.setNombreTema(temaActualizado.getNombreTema());
                    temaExistente.setDescripcionTema(temaActualizado.getDescripcionTema());
                    temaExistente.setRecursos(temaActualizado.getRecursos());
                    temaExistente.setNivelDificultadTema(temaActualizado.getNivelDificultadTema());
                    return temaRepository.save(temaExistente);
                })
                .orElseThrow(() -> new RuntimeException("Tema no encontrado con id: " + id));
    }

    @Override
    public void eliminarTema(Long id) {
        temaRepository.deleteById(id);
    }
}