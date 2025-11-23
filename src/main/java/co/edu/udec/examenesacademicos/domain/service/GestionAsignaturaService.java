package co.edu.udec.examenesacademicos.domain.service;

import co.edu.udec.examenesacademicos.application.port.in.GestionAsignaturaUseCase;
import co.edu.udec.examenesacademicos.application.port.out.AsignaturaRepositoryPort;
import co.edu.udec.examenesacademicos.application.port.out.ProfesorRepositoryPort;
import co.edu.udec.examenesacademicos.domain.model.Asignatura;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class GestionAsignaturaService implements GestionAsignaturaUseCase {

    private final AsignaturaRepositoryPort asignaturaRepository;
    private final ProfesorRepositoryPort profesorRepository;

    public GestionAsignaturaService(AsignaturaRepositoryPort asignaturaRepository,
                                    ProfesorRepositoryPort profesorRepository) {
        this.asignaturaRepository = asignaturaRepository;
        this.profesorRepository = profesorRepository;
    }

    @Override
    public Asignatura crearAsignatura(Asignatura asignatura) {
        return asignaturaRepository.save(asignatura);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Asignatura> obtenerAsignaturaPorId(Long id) {
        return asignaturaRepository.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Asignatura> obtenerTodasLasAsignaturas() {
        return asignaturaRepository.findAll();
    }

    @Override
    public Asignatura actualizarAsignatura(Long id, Asignatura asignaturaActualizada) {
        return asignaturaRepository.findById(id)
                .map(asignaturaExistente -> {
                    asignaturaExistente.setNombreAsignatura(asignaturaActualizada.getNombreAsignatura());
                    asignaturaExistente.setCreditos(asignaturaActualizada.getCreditos());
                    asignaturaExistente.setDescripcionAsignatura(asignaturaActualizada.getDescripcionAsignatura());
                    asignaturaExistente.setAnioAcademico(asignaturaActualizada.getAnioAcademico());
                    asignaturaExistente.setSemestre(asignaturaActualizada.getSemestre());
                    asignaturaExistente.setHorario(asignaturaActualizada.getHorario());
                    return asignaturaRepository.save(asignaturaExistente);
                })
                .orElseThrow(() -> new RuntimeException("Asignatura no encontrada con id: " + id));
    }

    @Override
    public void eliminarAsignatura(Long id) {
        asignaturaRepository.deleteById(id);
    }



    @Override
    @Transactional
    public Asignatura asignarProfesor(Long idAsignatura, Long idProfesor) {
        Asignatura asignatura = asignaturaRepository.findById(idAsignatura)
                .orElseThrow(() -> new RuntimeException("Asignatura no encontrada"));

        profesorRepository.findById(idProfesor)
                .orElseThrow(() -> new RuntimeException("Profesor no encontrado"));


        asignatura.setIdProfesor(idProfesor);

        return asignaturaRepository.save(asignatura);
    }
}