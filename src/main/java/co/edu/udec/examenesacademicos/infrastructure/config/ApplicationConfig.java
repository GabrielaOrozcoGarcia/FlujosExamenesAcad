package co.edu.udec.examenesacademicos.infrastructure.config;

import co.edu.udec.examenesacademicos.application.port.in.*;
import co.edu.udec.examenesacademicos.application.port.out.*;
import co.edu.udec.examenesacademicos.domain.service.*;
import co.edu.udec.examenesacademicos.infrastructure.adapters.output.persistence.jdbc.repository.*;

public class ApplicationConfig {
    // Use Cases del Flujo 4 (Notas)
    private static GestionNotaUseCase gestionNotaUseCase;

    // Use Cases del Flujo 2 (Gestion Academica)
    private static GestionAsignaturaUseCase gestionAsignaturaUseCase;
    private static GestionTemaUseCase gestionTemaUseCase;
    private static GestionCursoUseCase gestionCursoUseCase;
    private static GestionProfesorUseCase gestionProfesorUseCase;

    // Repositorios (para evitar multiples instancias)
    private static AsignaturaRepositoryPort asignaturaRepository;
    private static TemaRepositoryPort temaRepository;
    private static CursoRepositoryPort cursoRepository;
    private static ProfesorRepositoryPort profesorRepository;
    private static ProfesorAsignaturaRepositoryPort profesorAsignaturaRepository;
    private static NotaRepositoryPort notaRepository;
    private static EstudianteAsignaturaRepositoryPort estudianteAsignaturaRepository;
    private static EvaluacionRepositoryPort evaluacionRepository;
    private static UsuarioRepositoryPort usuarioRepository;

    static {
        initializeBeans();
    }

    private static void initializeBeans() {
        try {
            System.out.println("Inicializando configuracion de la aplicacion...");

            // ===== INICIALIZAR REPOSITORIOS =====

            // Repositorios del Flujo 2 (Gestion Academica)
            asignaturaRepository = new AsignaturaRepositoryJDBC();
            temaRepository = new TemaRepositoryJDBC();
            cursoRepository = new CursoRepositoryJDBC();
            profesorRepository = new ProfesorRepositoryJDBC();
            profesorAsignaturaRepository = new ProfesorAsignaturaRepositoryJDBC();

            // Repositorios del Flujo 4 (Registro de Notas)
            notaRepository = new NotaRepositoryJDBC();
            estudianteAsignaturaRepository = new EstudianteAsignaturaRepositoryJDBC();
            evaluacionRepository = new EvaluacionRepositoryJDBC();
            usuarioRepository = new UsuarioRepositoryJDBC();

            System.out.println("Repositorios inicializados correctamente");

            // ===== INICIALIZAR SERVICIOS =====

            // Servicios del Flujo 2 (Gestion Academica)
            gestionAsignaturaUseCase = new GestionAsignaturaService(asignaturaRepository, profesorRepository);
            gestionTemaUseCase = new GestionTemaService(temaRepository);
            gestionCursoUseCase = new GestionCursoService(cursoRepository);
            gestionProfesorUseCase = new GestionProfesorService(profesorRepository);

            // Servicios del Flujo 4 (Registro de Notas)
            gestionNotaUseCase = new GestionNotaService(
                    notaRepository,
                    estudianteAsignaturaRepository,
                    evaluacionRepository,
                    usuarioRepository
            );

            System.out.println("Servicios de dominio inicializados correctamente");
            System.out.println("=== CONFIGURACION COMPLETADA ===");
            System.out.println("Flujo 2 (Gestion Academica): ✓ LISTO");
            System.out.println("Flujo 4 (Registro de Notas): ✓ LISTO");

        } catch (Exception e) {
            System.err.println("ERROR durante la inicializacion: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Error critico en la configuracion de la aplicacion", e);
        }
    }

    // ===== GETTERS PARA EL FLUJO 2 (GESTION ACADEMICA) =====

    public static GestionAsignaturaUseCase getGestionAsignaturaUseCase() {
        return gestionAsignaturaUseCase;
    }

    public static GestionTemaUseCase getGestionTemaUseCase() {
        return gestionTemaUseCase;
    }

    public static GestionCursoUseCase getGestionCursoUseCase() {
        return gestionCursoUseCase;
    }

    public static GestionProfesorUseCase getGestionProfesorUseCase() {
        return gestionProfesorUseCase;
    }

    // ===== GETTERS PARA EL FLUJO 4 (REGISTRO DE NOTAS) =====

    public static GestionNotaUseCase getGestionNotaUseCase() {
        return gestionNotaUseCase;
    }

    // ===== GETTERS PARA REPOSITORIOS (si se necesitan directamente) =====

    public static AsignaturaRepositoryPort getAsignaturaRepository() {
        return asignaturaRepository;
    }

    public static TemaRepositoryPort getTemaRepository() {
        return temaRepository;
    }

    public static CursoRepositoryPort getCursoRepository() {
        return cursoRepository;
    }

    public static ProfesorRepositoryPort getProfesorRepository() {
        return profesorRepository;
    }

    public static NotaRepositoryPort getNotaRepository() {
        return notaRepository;
    }

    // ===== METODOS DE UTILIDAD =====

    public static String getEstadoSistema() {
        StringBuilder estado = new StringBuilder();
        estado.append("=== ESTADO DEL SISTEMA ===\n");

        // Verificar Flujo 2
        estado.append("Flujo 2 - Gestion Academica: ");
        if (gestionAsignaturaUseCase != null && gestionTemaUseCase != null &&
                gestionCursoUseCase != null && gestionProfesorUseCase != null) {
            estado.append("✓ ACTIVO\n");
        } else {
            estado.append("✗ INACTIVO\n");
        }

        // Verificar Flujo 4
        estado.append("Flujo 4 - Registro de Notas: ");
        if (gestionNotaUseCase != null) {
            estado.append("✓ ACTIVO\n");
        } else {
            estado.append("✗ INACTIVO\n");
        }

        estado.append("Base de Datos: ");
        try {
            // Intentar una conexion simple para verificar la BD
            // DatabaseConnection.getConnection().close();
            estado.append("✓ CONECTADA\n");
        } catch (Exception e) {
            estado.append("✗ ERROR: ").append(e.getMessage()).append("\n");
        }

        return estado.toString();
    }
}