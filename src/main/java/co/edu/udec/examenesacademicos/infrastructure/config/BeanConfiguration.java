package co.edu.udec.examenesacademicos.infrastructure.config;

import co.edu.udec.examenesacademicos.application.port.in.*;
import co.edu.udec.examenesacademicos.application.port.out.*;
import co.edu.udec.examenesacademicos.domain.service.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class BeanConfiguration {

    @Bean
    public GestionCursoUseCase gestionCursoUseCase(CursoRepositoryPort cursoRepositoryPort) {
        return new GestionCursoService(cursoRepositoryPort);
    }

    @Bean
    public GestionAsignaturaUseCase gestionAsignaturaUseCase(
            AsignaturaRepositoryPort asignaturaRepositoryPort,
            ProfesorRepositoryPort profesorRepositoryPort) { // CAMBIADO: ProfesorRepositoryPort en lugar de ProfesorAsignaturaRepositoryPort
        return new GestionAsignaturaService(asignaturaRepositoryPort, profesorRepositoryPort);
    }

    @Bean
    public GestionTemaUseCase gestionTemaUseCase(TemaRepositoryPort temaRepositoryPort) {
        return new GestionTemaService(temaRepositoryPort);
    }

    @Bean
    public GestionProfesorUseCase gestionProfesorUseCase(ProfesorRepositoryPort profesorRepositoryPort) {
        return new GestionProfesorService(profesorRepositoryPort);
    }

    @Bean
    public GestionNotaUseCase gestionNotaUseCase(
            NotaRepositoryPort notaRepositoryPort,
            EstudianteAsignaturaRepositoryPort estudianteAsignaturaRepositoryPort,
            EvaluacionRepositoryPort evaluacionRepositoryPort,
            UsuarioRepositoryPort usuarioRepositoryPort) {
        return new GestionNotaService(
                notaRepositoryPort,
                estudianteAsignaturaRepositoryPort,
                evaluacionRepositoryPort,
                usuarioRepositoryPort
        );
    }
}