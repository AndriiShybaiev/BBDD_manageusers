package com.bd.manageusers.multitenancy;

import org.hibernate.context.spi.CurrentTenantIdentifierResolver;

import java.util.Objects;
import java.util.function.Supplier;

public class TenantIdentifierResolver implements CurrentTenantIdentifierResolver<String> {

    public static final String TENANT_POR_DEFECTO = "default";

    private static final ThreadLocal<String> TENANT = new ThreadLocal<>();

    public static void setTenantID(String id) {
        if (id == null) {
            clearTenant();
        } else {
            TENANT.set(id);
        }
    }

    public static void clearTenant() {
        TENANT.remove();
    }

    public static <T> T withTenant(String id, Supplier<T> operation) {
        Objects.requireNonNull(operation, "operation");
        String previousTenant = TENANT.get();
        setTenantID(id);
        try {
            return operation.get();
        } finally {
            if (previousTenant == null) {
                clearTenant();
            } else {
                TENANT.set(previousTenant);
            }
        }
    }

    @Override
    public String resolveCurrentTenantIdentifier() {
        String tenant = TENANT.get();
        return tenant == null ? TENANT_POR_DEFECTO : tenant;
    }

    @Override
    public boolean validateExistingCurrentSessions() {
        return true;
    }
}
