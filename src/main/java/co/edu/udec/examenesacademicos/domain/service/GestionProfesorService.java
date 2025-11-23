package co.edu.udec.examenesacademicos.domain.service;

import co.edu.udec.examenesacademicos.application.port.in.GestionProfesorUseCase;
import co.edu.udec.examenesacademicos.application.port.out.ProfesorRepositoryPort;
import co.edu.udec.examenesacademicos.domain.model.Profesor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class GestionProfesorService implements GestionProfesorUseCase {

    private final ProfesorRepositoryPort profesorRepository;

    public GestionProfesorService(ProfesorRepositoryPort profesorRepository) {
        this.profesorRepository = profesorRepository;
    }

    @Override
    public Profesor crearProfesor(Profesor profesor) {
        return profesorRepository.save(profesor);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Profesor> obtenerProfesorPorId(Long id) {
        return profesorRepository.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Profesor> obtenerTodosLosProfesores() {
        return profesorRepository.findAll();
    }

    @Override
    public Profesor actualizarProfesor(Long id, Profesor profesorActualizado) {
        return profesorRepository.findById(id)
                .map(profesorExistente -> {
                    profesorExistente.setCodigoProfesor(profesorActualizado.getCodigoProfesor());
                    profesorExistente.setNombres(profesorActualizado.getNombres());
                    profesorExistente.setApellidos(profesorActualizado.getApellidos());
                    profesorExistente.setEmail(profesorActualizado.getEmail());
                    profesorExistente.setTelefono(profesorActualizado.getTelefono());
                    profesorExistente.setEspecialidad(profesorActualizado.getEspecialidad());
                    profesorExistente.setAñosExperiencia(profesorActualizado.getAñosExperiencia());
                    profesorExistente.setTipoContrato(profesorActualizado.getTipoContrato());
                    profesorExistente.setActivo(profesorActualizado.getActivo());
                    return profesorRepository.save(profesorExistente);
                })
                .orElseThrow(() -> new RuntimeException("Profesor no encontrado con id: " + id));
    }

    @Override
    public void eliminarProfesor(Long id) {
        profesorRepository.deleteById(id);
    }
}