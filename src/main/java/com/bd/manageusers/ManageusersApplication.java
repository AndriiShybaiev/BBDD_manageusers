package com.bd.manageusers;

import com.bd.manageusers.service.PerformanceService;
import com.bd.manageusers.service.QueriesService;
import com.bd.manageusers.service.MultiTenancyService;
import com.bd.manageusers.service.InsertUsersService;
import com.bd.manageusers.service.UserSearchService;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NullMarked;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@RequiredArgsConstructor
@NullMarked
public class ManageusersApplication implements CommandLineRunner {

    @Value("${app.mode:idle}")
    private String appMode;

    private final QueriesService queriesService;
    private final PerformanceService performanceService;
    private final InsertUsersService insertUsersService;
    private final UserSearchService userSearchService;
    private final MultiTenancyService multiTenancyService;

    static void main(String[] args) {
        System.exit(SpringApplication.exit(SpringApplication.run(ManageusersApplication.class, args)));
    }

    @Override
    public void run(String... args) {
        switch (appMode.toLowerCase().trim()) {
            case "queries" -> {
                System.out.println("=== Ejecutando consultas de la Sesión 6 (QueriesService) ===");
                queriesService.ejecutarTodo();
            }
            case "performance" -> {
                System.out.println("=== Ejecutando pruebas de rendimiento de la Sesión 7 (PerformanceService) ===");
                performanceService.ejecutar();
            }
            case "search-seed" -> {
                System.out.println("=== Insertando usuarios de prueba e indexando en P501_PERF ===");
                insertUsersService.insertUsers();
            }
            case "search" -> {
                System.out.println("=== Ejecutando búsquedas Hibernate Search ===");
                userSearchService.executeQueries();
            }
            case "multitenancy" -> {
                System.out.println("=== Ejecutando pruebas multi-tenant ===");
                multiTenancyService.runTwoTenantsTest();
                multiTenancyService.runCrossTenantTest();
            }
            case "idle" -> {
                System.out.println("=== Aplicación iniciada en modo seguro (IDLE) ===");
                System.out.println("Para ejecutar una práctica, configure 'app.mode' en application.properties:");
                System.out.println(" - app.mode=queries      -> Ejecuta los 13 ejercicios de consulta (Sesión 6)");
                System.out.println(" - app.mode=performance  -> Ejecuta las pruebas de rendimiento (Sesión 7)");
                System.out.println(" - app.mode=search-seed  -> Inserta usuarios de prueba e inicializa Lucene en P501_PERF");
                System.out.println(" - app.mode=search       -> Ejecuta las cuatro búsquedas Hibernate Search");
                System.out.println(" - app.mode=multitenancy -> Ejecuta pruebas en P501user1/P501user2 (requiere perfil multitenancy)");
            }
            default -> throw new IllegalArgumentException(
                    "Modo 'app.mode=" + appMode + "' no reconocido. Opciones válidas: 'queries', 'performance', " +
                            "'search-seed', 'search', 'multitenancy', 'idle'");
        }
    }
}
