package co.edu.udec.examenesacademicos.infrastructure.config;

import co.edu.udec.examenesacademicos.application.port.in.*;
import co.edu.udec.examenesacademicos.application.port.out.*;
import co.edu.udec.examenesacademicos.domain.service.GestionAsignaturaService;
import co.edu.udec.examenesacademicos.domain.service.GestionTemaService;
import co.edu.udec.examenesacademicos.domain.service.GestionCursoService;
import co.edu.udec.examenesacademicos.domain.service.GestionProfesorService;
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
}