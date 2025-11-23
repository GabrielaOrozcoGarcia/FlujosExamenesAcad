package co.edu.udec.examenesacademicos.application.port.in;

import co.edu.udec.examenesacademicos.domain.model.Tema;
import java.util.List;
import java.util.Optional;

public interface GestionTemaUseCase {
    Tema crearTema(Tema tema);
    Optional<Tema> obtenerTemaPorId(Long id);
    List<Tema> obtenerTemasPorAsignatura(Long idAsignatura);
    Tema actualizarTema(Long id, Tema tema);
    void eliminarTema(Long id);
}