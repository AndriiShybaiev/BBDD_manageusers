package com.bd.manageusers.multitenancy;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.hibernate.cfg.AvailableSettings;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.hibernate.autoconfigure.HibernatePropertiesCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import javax.sql.DataSource;
import java.util.HashMap;
import java.util.Map;

@Configuration
@Profile("multitenancy")
@EnableConfigurationProperties(MultiTenancyProperties.class)
public class MultiTenancyConfig {

    @Bean(destroyMethod = "close")
    public TenantConnectionProvider tenantConnectionProvider(DataSource defaultDataSource,
                                                             MultiTenancyProperties properties) {
        Map<String, DataSource> dataSources = new HashMap<>();
        dataSources.put(TenantIdentifierResolver.TENANT_POR_DEFECTO, defaultDataSource);
        properties.getTenants().forEach((tenant, database) ->
                dataSources.put(tenant, createDataSource(tenant, database)));
        return new TenantConnectionProvider(dataSources);
    }

    @Bean
    public HibernatePropertiesCustomizer multiTenancyCustomizer(TenantConnectionProvider provider) {
        return hibernateProperties -> {
            hibernateProperties.put(AvailableSettings.MULTI_TENANT_CONNECTION_PROVIDER, provider);
            hibernateProperties.put(AvailableSettings.MULTI_TENANT_IDENTIFIER_RESOLVER,
                    new TenantIdentifierResolver());
        };
    }

    private DataSource createDataSource(String tenant, MultiTenancyProperties.TenantDb database) {
        HikariConfig config = new HikariConfig();
        config.setPoolName("manageusers-" + tenant);
        config.setJdbcUrl(database.getUrl());
        config.setUsername(database.getUsername());
        config.setPassword(database.getPassword());
        config.setMaximumPoolSize(3);
        config.setInitializationFailTimeout(-1);
        return new HikariDataSource(config);
    }
}
