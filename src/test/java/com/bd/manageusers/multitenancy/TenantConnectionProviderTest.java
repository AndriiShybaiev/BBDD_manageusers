package com.bd.manageusers.multitenancy;

import com.zaxxer.hikari.HikariDataSource;
import org.junit.jupiter.api.Test;

import javax.sql.DataSource;
import java.sql.Connection;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class TenantConnectionProviderTest {

    @Test
    void usesDefaultDataSourceForDefaultTenant() throws Exception {
        DataSource defaultDataSource = mock(DataSource.class);
        Connection connection = mock(Connection.class);
        TenantConnectionProvider provider = new TenantConnectionProvider(
                Map.of(TenantIdentifierResolver.TENANT_POR_DEFECTO, defaultDataSource));
        when(defaultDataSource.getConnection()).thenReturn(connection);

        assertSame(connection, provider.getConnection(TenantIdentifierResolver.TENANT_POR_DEFECTO));
        verify(defaultDataSource).getConnection();
    }

    @Test
    void selectsTheDataSourceForEachConfiguredTenant() throws Exception {
        DataSource defaultDataSource = mock(DataSource.class);
        DataSource tenant1DataSource = mock(DataSource.class);
        DataSource tenant2DataSource = mock(DataSource.class);
        Connection tenant1Connection = mock(Connection.class);
        Connection tenant2Connection = mock(Connection.class);
        TenantConnectionProvider provider = provider(defaultDataSource, tenant1DataSource, tenant2DataSource);
        when(tenant1DataSource.getConnection()).thenReturn(tenant1Connection);
        when(tenant2DataSource.getConnection()).thenReturn(tenant2Connection);

        assertSame(tenant1Connection, provider.getConnection("P501user1"));
        assertSame(tenant2Connection, provider.getConnection("P501user2"));
        verify(tenant1DataSource).getConnection();
        verify(tenant2DataSource).getConnection();
    }

    @Test
    void fallsBackToDefaultDataSourceForUnknownTenant() throws Exception {
        DataSource defaultDataSource = mock(DataSource.class);
        Connection connection = mock(Connection.class);
        TenantConnectionProvider provider = new TenantConnectionProvider(
                Map.of(TenantIdentifierResolver.TENANT_POR_DEFECTO, defaultDataSource));
        when(defaultDataSource.getConnection()).thenReturn(connection);

        assertSame(connection, provider.getConnection("unknown"));
        verify(defaultDataSource).getConnection();
    }

    @Test
    void fallsBackToDefaultDataSourceForNullTenant() throws Exception {
        DataSource defaultDataSource = mock(DataSource.class);
        Connection connection = mock(Connection.class);
        TenantConnectionProvider provider = new TenantConnectionProvider(
                Map.of(TenantIdentifierResolver.TENANT_POR_DEFECTO, defaultDataSource));
        when(defaultDataSource.getConnection()).thenReturn(connection);

        assertSame(connection, provider.getConnection(null));
        verify(defaultDataSource).getConnection();
    }

    @Test
    void releasesTenantConnectionBackToItsDataSource() throws Exception {
        DataSource defaultDataSource = mock(DataSource.class);
        HikariDataSource tenantDataSource = mock(HikariDataSource.class);
        Connection connection = mock(Connection.class);
        TenantConnectionProvider provider = new TenantConnectionProvider(Map.of(
                TenantIdentifierResolver.TENANT_POR_DEFECTO, defaultDataSource,
                "P501user1", tenantDataSource));
        when(tenantDataSource.getConnection()).thenReturn(connection);

        Connection borrowedConnection = provider.getConnection("P501user1");
        provider.releaseConnection("P501user1", borrowedConnection);

        verify(connection).close();
        verify(tenantDataSource, never()).close();
    }

    @Test
    void releasesAnyConnection() throws Exception {
        DataSource defaultDataSource = mock(DataSource.class);
        Connection connection = mock(Connection.class);
        TenantConnectionProvider provider = new TenantConnectionProvider(
                Map.of(TenantIdentifierResolver.TENANT_POR_DEFECTO, defaultDataSource));

        provider.releaseAnyConnection(connection);

        verify(connection).close();
    }

    @Test
    void closesTenantPoolsButLeavesDefaultPoolToSpring() {
        HikariDataSource defaultDataSource = mock(HikariDataSource.class);
        HikariDataSource tenantDataSource = mock(HikariDataSource.class);
        TenantConnectionProvider provider = new TenantConnectionProvider(Map.of(
                TenantIdentifierResolver.TENANT_POR_DEFECTO, defaultDataSource,
                "P501user1", tenantDataSource));

        provider.close();

        verify(tenantDataSource).close();
        verify(defaultDataSource, never()).close();
    }

    private TenantConnectionProvider provider(DataSource defaultDataSource,
                                              DataSource tenant1DataSource,
                                              DataSource tenant2DataSource) {
        return new TenantConnectionProvider(Map.of(
                TenantIdentifierResolver.TENANT_POR_DEFECTO, defaultDataSource,
                "P501user1", tenant1DataSource,
                "P501user2", tenant2DataSource));
    }
}
