package com.bd.manageusers.multitenancy;

import com.zaxxer.hikari.HikariDataSource;
import org.hibernate.engine.jdbc.connections.spi.MultiTenantConnectionProvider;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Map;
import java.util.Objects;

public class TenantConnectionProvider implements MultiTenantConnectionProvider<String>, AutoCloseable {

    private final Map<String, DataSource> dataSources;
    private final DataSource defaultDataSource;

    public TenantConnectionProvider(Map<String, DataSource> dataSources) {
        this.dataSources = Map.copyOf(dataSources);
        this.defaultDataSource = Objects.requireNonNull(
                this.dataSources.get(TenantIdentifierResolver.TENANT_POR_DEFECTO),
                "A default tenant DataSource is required");
    }

    @Override
    public Connection getAnyConnection() throws SQLException {
        return defaultDataSource.getConnection();
    }

    @Override
    public void releaseAnyConnection(Connection connection) throws SQLException {
        connection.close();
    }

    @Override
    public Connection getConnection(String tenantIdentifier) throws SQLException {
        return dataSourceFor(tenantIdentifier).getConnection();
    }

    @Override
    public void releaseConnection(String tenantIdentifier, Connection connection) throws SQLException {
        connection.close();
    }

    @Override
    public boolean supportsAggressiveRelease() {
        return false;
    }

    @Override
    public boolean isUnwrappableAs(Class<?> unwrapType) {
        return unwrapType.isInstance(this);
    }

    @Override
    public <T> T unwrap(Class<T> unwrapType) {
        if (isUnwrappableAs(unwrapType)) {
            return unwrapType.cast(this);
        }
        throw new IllegalArgumentException("No se puede desenvolver TenantConnectionProvider como " +
                unwrapType.getName());
    }

    @Override
    public void close() {
        dataSources.values().stream()
                .filter(dataSource -> dataSource != defaultDataSource)
                .filter(HikariDataSource.class::isInstance)
                .map(HikariDataSource.class::cast)
                .forEach(HikariDataSource::close);
    }

    private DataSource dataSourceFor(String tenantIdentifier) {
        if (tenantIdentifier == null) {
            return defaultDataSource;
        }
        DataSource dataSource = dataSources.get(tenantIdentifier);
        return dataSource == null ? defaultDataSource : dataSource;
    }
}
