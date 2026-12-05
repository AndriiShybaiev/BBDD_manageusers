package com.bd.manageusers.service;

import com.bd.manageusers.model.Perfil;
import com.bd.manageusers.model.Usuario;
import com.bd.manageusers.multitenancy.TenantIdentifierResolver;
import com.bd.manageusers.repository.PerfilRepository;
import com.bd.manageusers.repository.UsuarioRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import lombok.RequiredArgsConstructor;
import org.ajbrown.namemachine.Name;
import org.ajbrown.namemachine.NameGenerator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class MultiTenancyService {

    private static final String TENANT_1 = "P501user1";
    private static final String TENANT_2 = "P501user2";

    private final UsuarioRepository usuarioRepository;
    private final PerfilRepository perfilRepository;
    private final TransactionTemplate transactionTemplate;
    private final Random random = new Random();

    @PersistenceContext
    private EntityManager entityManager;

    public void runTwoTenantsTest() {
        List<Name> names = new NameGenerator().generateNames(10);
        for (String tenant : List.of(TENANT_1, TENANT_2)) {
            TenantIdentifierResolver.withTenant(tenant, () -> {
                System.out.println("=== Tenant activo: " + tenant + " ===");

                Long usersBefore = transactionTemplate.execute(status -> {
                    verifyDatabase(tenant);
                    return usuarioRepository.count();
                });
                if (usersBefore == null) {
                    throw new IllegalStateException("No se pudo contar usuarios en " + tenant);
                }

                List<Integer> ids = transactionTemplate.execute(status -> {
                    verifyDatabase(tenant);
                    return createUsers(names);
                });
                if (ids == null) {
                    throw new IllegalStateException("No se pudieron crear usuarios en " + tenant);
                }

                try {
                    transactionTemplate.executeWithoutResult(status -> {
                        verifyDatabase(tenant);
                        ids.forEach(id -> {
                            Usuario user = usuarioRepository.findById(id).orElseThrow();
                            System.out.println(user.getId() + " - " + user.getNombre() + " " + user.getApellidos());
                        });
                    });
                } finally {
                    transactionTemplate.executeWithoutResult(status -> {
                        verifyDatabase(tenant);
                        ids.forEach(usuarioRepository::deleteById);
                    });
                }

                Long usersAfter = transactionTemplate.execute(status -> {
                    verifyDatabase(tenant);
                    return usuarioRepository.count();
                });
                if (!usersBefore.equals(usersAfter)) {
                    throw new IllegalStateException("El recuento de usuarios cambió en " + tenant + ": " +
                            usersBefore + " -> " + usersAfter);
                }
                System.out.printf("Usuarios de prueba limpiados en %s; total sin cambios: %d%n", tenant, usersAfter);
                return null;
            });
        }
    }

    public void runCrossTenantTest() {
        String email = "cross.tenant." + UUID.randomUUID() + "@dlsi.ua.es";
        Long usersBefore = TenantIdentifierResolver.withTenant(TENANT_1, () ->
                transactionTemplate.execute(status -> {
                    verifyDatabase(TENANT_1);
                    return usuarioRepository.count();
                }));
        if (usersBefore == null) {
            throw new IllegalStateException("No se pudo contar usuarios en " + TENANT_1);
        }

        Integer userId = TenantIdentifierResolver.withTenant(TENANT_1, () ->
                transactionTemplate.execute(status -> {
                    verifyDatabase(TENANT_1);
                    return createUser("Cross", "Tenant", email).getId();
                }));
        if (userId == null) {
            throw new IllegalStateException("No se pudo crear el usuario de prueba cross-tenant");
        }

        try {
            boolean visibleFromTenant1 = isVisibleInTenant(TENANT_1, TENANT_1, email);
            boolean visibleFromTenant2 = isVisibleInTenant(TENANT_2, TENANT_2, email);
            boolean visibleFromDefault = isVisibleInTenant(
                    TenantIdentifierResolver.TENANT_POR_DEFECTO, "P501", email);

            System.out.printf("Cross-tenant user %d (%s): visible en %s=%s, en %s=%s, en default P501=%s%n",
                    userId, email, TENANT_1, visibleFromTenant1, TENANT_2, visibleFromTenant2, visibleFromDefault);
            if (!visibleFromTenant1) {
                throw new IllegalStateException("El usuario no fue visible en su tenant de origen " + TENANT_1);
            }
            if (visibleFromTenant2 || visibleFromDefault) {
                throw new IllegalStateException("El usuario de " + TENANT_1 + " fue visible desde otro tenant");
            }
        } finally {
            TenantIdentifierResolver.withTenant(TENANT_1, () -> {
                transactionTemplate.executeWithoutResult(status -> {
                    verifyDatabase(TENANT_1);
                    usuarioRepository.deleteById(userId);
                });
                return null;
            });
        }

        Long usersAfter = TenantIdentifierResolver.withTenant(TENANT_1, () ->
                transactionTemplate.execute(status -> {
                    verifyDatabase(TENANT_1);
                    return usuarioRepository.count();
                }));
        if (!usersBefore.equals(usersAfter)) {
            throw new IllegalStateException("El recuento de usuarios cambió en " + TENANT_1 + ": " +
                    usersBefore + " -> " + usersAfter);
        }
        System.out.printf("Usuario cross-tenant eliminado; total sin cambios en %s: %d%n", TENANT_1, usersAfter);
    }

    private boolean isVisibleInTenant(String tenant, String expectedDatabase, String email) {
        return TenantIdentifierResolver.withTenant(tenant, () ->
                Boolean.TRUE.equals(transactionTemplate.execute(status -> {
                    verifyDatabase(expectedDatabase);
                    return usuarioRepository.existsByEmail(email);
                })));
    }

    private List<Integer> createUsers(List<Name> names) {
        List<Integer> ids = new ArrayList<>();
        for (Name name : names) {
            String namePart = (name.getFirstName() + "." + name.getLastName()).toLowerCase(Locale.ROOT)
                    .replaceAll("[^a-z0-9.]", "");
            String email = namePart + "." + UUID.randomUUID().toString().substring(0, 8) + "@dlsi.ua.es";
            ids.add(createUser(name.getFirstName(), name.getLastName(), email).getId());
        }
        return ids;
    }

    private Usuario createUser(String nombre, String apellidos, String email) {
        Usuario user = new Usuario();
        user.setNombre(nombre);
        user.setApellidos(apellidos);
        user.setEmail(email);
        user.setPassword(Long.toHexString(Double.doubleToLongBits(Math.random())).getBytes());
        user.setApodo(null);

        short perfilId = (short) random.nextInt(3);
        Perfil perfil = perfilRepository.findById(perfilId).orElseThrow();
        user.setPerfil(perfil);
        user.setNacido(LocalDate.now().minusYears(18L + random.nextInt(43)).minusDays(random.nextInt(365)));
        return usuarioRepository.save(user);
    }

    private void verifyDatabase(String expectedDatabase) {
        String actualDatabase = String.valueOf(entityManager.createNativeQuery("SELECT DB_NAME()").getSingleResult());
        if (!expectedDatabase.equalsIgnoreCase(actualDatabase)) {
            throw new IllegalStateException("Tenant esperaba la base " + expectedDatabase +
                    " pero la conexión actual usa " + actualDatabase);
        }
        System.out.println("Conexión verificada en base de datos: " + actualDatabase);
    }
}
