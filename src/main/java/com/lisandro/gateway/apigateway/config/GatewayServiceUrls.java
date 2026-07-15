package com.lisandro.gateway.apigateway.config;

import io.micronaut.context.annotation.Value;
import jakarta.inject.Singleton;

@Singleton
public class GatewayServiceUrls {

    private final String authServiceUrl;
    private final String todoServiceUrl;

    public GatewayServiceUrls(
            @Value("${gateway.services.auth.url}") String authServiceUrl,
            @Value("${gateway.services.todo.url}") String todoServiceUrl
    ) {
        this.authServiceUrl = authServiceUrl;
        this.todoServiceUrl = todoServiceUrl;
    }

    public String getAuthServiceUrl() {
        return authServiceUrl;
    }

    public String getTodoServiceUrl() {
        return todoServiceUrl;
    }
}