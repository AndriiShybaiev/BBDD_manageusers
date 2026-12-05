package com.bd.manageusers.multitenancy;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TenantIdentifierResolverTest {

    private final TenantIdentifierResolver resolver = new TenantIdentifierResolver();

    @AfterEach
    void clearTenantContext() {
        TenantIdentifierResolver.clearTenant();
    }

    @Test
    void clearingTenantContextFallsBackToDefault() {
        TenantIdentifierResolver.setTenantID("P501user1");

        TenantIdentifierResolver.clearTenant();

        assertEquals(TenantIdentifierResolver.TENANT_POR_DEFECTO, resolver.resolveCurrentTenantIdentifier());
    }

    @Test
    void withTenantClearsContextAfterSuccessfulOperation() {
        String activeTenant = TenantIdentifierResolver.withTenant("P501user1",
                resolver::resolveCurrentTenantIdentifier);

        assertEquals("P501user1", activeTenant);
        assertEquals(TenantIdentifierResolver.TENANT_POR_DEFECTO, resolver.resolveCurrentTenantIdentifier());
    }

    @Test
    void withTenantClearsContextWhenOperationThrows() {
        assertThrows(IllegalStateException.class, () -> TenantIdentifierResolver.withTenant("P501user2", () -> {
            assertEquals("P501user2", resolver.resolveCurrentTenantIdentifier());
            throw new IllegalStateException("Expected failure");
        }));

        assertEquals(TenantIdentifierResolver.TENANT_POR_DEFECTO, resolver.resolveCurrentTenantIdentifier());
    }

    @Test
    void nestedWithTenantRestoresPreviousContext() {
        TenantIdentifierResolver.setTenantID("P501user1");

        String outerTenant = TenantIdentifierResolver.withTenant("P501user2", () -> {
            assertEquals("P501user2", resolver.resolveCurrentTenantIdentifier());
            String nestedTenant = TenantIdentifierResolver.withTenant("default",
                    resolver::resolveCurrentTenantIdentifier);

            assertEquals("default", nestedTenant);
            return resolver.resolveCurrentTenantIdentifier();
        });

        assertEquals("P501user2", outerTenant);
        assertEquals("P501user1", resolver.resolveCurrentTenantIdentifier());
    }
}