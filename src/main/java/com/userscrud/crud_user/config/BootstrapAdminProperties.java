package com.userscrud.crud_user.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.bootstrap.admin")
public record BootstrapAdminProperties(
        String name,
        String email,
        String password,
        String campus
) {
}
