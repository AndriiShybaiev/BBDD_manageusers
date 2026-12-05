package com.bd.manageusers.multitenancy;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.HashMap;
import java.util.Map;

@Getter
@Setter
@ConfigurationProperties(prefix = "multitenancy")
public class MultiTenancyProperties {

    private Map<String, TenantDb> tenants = new HashMap<>();

    @Getter
    @Setter
    public static class TenantDb {
        private String url;
        private String username;
        private String password;
    }
}
