package com.bd.manageusers.service;

import com.bd.manageusers.model.Perfil;
import com.bd.manageusers.model.Usuario;
import com.bd.manageusers.repository.PerfilRepository;
import com.bd.manageusers.repository.UsuarioRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import lombok.RequiredArgsConstructor;
import org.hibernate.search.mapper.orm.Search;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.LocalDate;
import java.util.Random;

@Service
@RequiredArgsConstructor
public class InsertUsersService {

    private static final String SEED_DATABASE = "P501_PERF";

    private final UsuarioRepository usuarioRepository;
    private final PerfilRepository perfilRepository;
    private final TransactionTemplate transactionTemplate;
    private final JdbcTemplate jdbcTemplate;
    private final Random random = new Random();

    @PersistenceContext
    private EntityManager entityManager;

    public void insertUsers() {
        String currentDatabase = jdbcTemplate.queryForObject("SELECT DB_NAME()", String.class);
        if (!SEED_DATABASE.equalsIgnoreCase(currentDatabase)) {
            throw new IllegalStateException("La inserción de datos de búsqueda solo está permitida en " +
                    SEED_DATABASE + "; base actual: " + currentDatabase);
        }

        transactionTemplate.executeWithoutResult(status -> createUsers());
        indexar();
    }

    public void indexar() {
        transactionTemplate.executeWithoutResult(status -> {
            try {
                Search.session(entityManager).massIndexer(Usuario.class)
                        .threadsToLoadObjects(1)
                        .startAndWait();
                System.out.println("Indexación inicial de Lucene completada");
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new IllegalStateException("La indexación de Lucene fue interrumpida", e);
            }
        });
    }

    private void createUsers() {
        createUser("Jaime", "García", "jaime.garcia@dlsi.ua.es");
        createUser("Jaime", "Peris", "jaime.peris@dlsi.ua.es");
        createUser("Clara", "García", "clara.garcia@dlsi.ua.es");
        createUser("Francisco", "Gracia", "francisco.gracia@dlsi.ua.es");
        createUser("Helena", "González", "helena.gonzalez@dlsi.ua.es");
        createUser("Jaime", "Carreras", "jaime.carreras@dlsi.ua.es");
        createUser("Laura", "Bernal", "laura.bernal@dlsi.ua.es");
        createUser("Severino", "García", "severino.garcia@dlsi.ua.es");
        System.out.println("Usuarios de prueba comprobados en P501_PERF");
    }

    private void createUser(String nombre, String apellidos, String email) {
        if (usuarioRepository.existsByEmail(email)) {
            return;
        }

        Usuario user = new Usuario();
        user.setNombre(nombre);
        user.setApellidos(apellidos);
        user.setEmail(email);
        user.setPassword(Long.toHexString(Double.doubleToLongBits(Math.random())).getBytes());
        user.setApodo(null);
        user.setPerfil(perfilRepository.findById((short) random.nextInt(3)).orElseThrow());
        user.setNacido(LocalDate.now().minusYears(18L + random.nextInt(43)).minusDays(random.nextInt(365)));
        usuarioRepository.save(user);
    }
}
