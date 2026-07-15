package com.lisandro.gateway.apigateway.config;

import io.micronaut.context.event.ApplicationEventListener;
import io.micronaut.runtime.server.event.ServerStartupEvent;
import jakarta.inject.Singleton;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Singleton
public class GatewayStartupListener implements ApplicationEventListener<ServerStartupEvent> {

    private static final Logger LOG =
            LoggerFactory.getLogger(GatewayStartupListener.class);

    private final GatewayServiceUrls gatewayServiceUrls;

    public GatewayStartupListener(GatewayServiceUrls gatewayServiceUrls) {
        this.gatewayServiceUrls = gatewayServiceUrls;
    }

    @Override
    public void onApplicationEvent(ServerStartupEvent event) {
        LOG.info(
                "Auth Service configurado en: {}",
                gatewayServiceUrls.getAuthServiceUrl()
        );

        LOG.info(
                "Todo Service configurado en: {}",
                gatewayServiceUrls.getTodoServiceUrl()
        );
    }
}