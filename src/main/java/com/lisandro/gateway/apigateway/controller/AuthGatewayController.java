package com.lisandro.gateway.apigateway.controller;

import io.micronaut.http.HttpHeaders;
import io.micronaut.http.HttpRequest;
import io.micronaut.http.HttpResponse;
import io.micronaut.http.HttpStatus;
import io.micronaut.http.MediaType;
import io.micronaut.http.MutableHttpRequest;
import io.micronaut.http.MutableHttpResponse;
import io.micronaut.http.annotation.Body;
import io.micronaut.http.annotation.Controller;
import io.micronaut.http.annotation.Post;
import io.micronaut.http.client.HttpClient;
import io.micronaut.http.client.annotation.Client;
import io.micronaut.http.client.exceptions.HttpClientException;
import io.micronaut.scheduling.TaskExecutors;
import io.micronaut.scheduling.annotation.ExecuteOn;

@Controller("/auth")
@ExecuteOn(TaskExecutors.IO)
public class AuthGatewayController {

    private final HttpClient authHttpClient;

    public AuthGatewayController(
            @Client(id = "auth") HttpClient authHttpClient
    ) {
        this.authHttpClient = authHttpClient;
    }

    @Post("/login")
    public HttpResponse<String> login(
            @Body String body,
            HttpRequest<?> incomingRequest
    ) {
        return forwardPostRequest(
                "/auth/login",
                body,
                incomingRequest
        );
    }

    @Post("/registro")
    public HttpResponse<String> registro(
            @Body String body,
            HttpRequest<?> incomingRequest
    ) {
        return forwardPostRequest(
                "/auth/registro",
                body,
                incomingRequest
        );
    }

    private HttpResponse<String> forwardPostRequest(
            String path,
            String body,
            HttpRequest<?> incomingRequest
    ) {
        MutableHttpRequest<String> outgoingRequest =
                HttpRequest.POST(path, body);

        copyRequestHeaders(incomingRequest, outgoingRequest);

        try {
            HttpResponse<String> serviceResponse =
                    authHttpClient
                            .toBlocking()
                            .exchange(outgoingRequest, String.class);

            return copyServiceResponse(serviceResponse);

        } catch (HttpClientException exception) {
            return HttpResponse
                    .status(HttpStatus.BAD_GATEWAY)
                    .contentType(MediaType.APPLICATION_JSON_TYPE)
                    .body("""
                            {
                              "mensaje": "auth-service no está disponible"
                            }
                            """);
        }
    }

    private void copyRequestHeaders(
            HttpRequest<?> incomingRequest,
            MutableHttpRequest<?> outgoingRequest
    ) {
        incomingRequest
                .getContentType()
                .ifPresent(outgoingRequest::contentType);

        String accept =
                incomingRequest.getHeaders().get(HttpHeaders.ACCEPT);

        if (accept != null) {
            outgoingRequest.header(HttpHeaders.ACCEPT, accept);
        }

        String authorization =
                incomingRequest.getHeaders().get(HttpHeaders.AUTHORIZATION);

        if (authorization != null) {
            outgoingRequest.header(
                    HttpHeaders.AUTHORIZATION,
                    authorization
            );
        }
    }

    private HttpResponse<String> copyServiceResponse(
            HttpResponse<String> serviceResponse
    ) {
        MutableHttpResponse<String> gatewayResponse =
                HttpResponse.status(
                        serviceResponse.code(),
                        serviceResponse.reason()
                );

        gatewayResponse.body(serviceResponse.body());

        serviceResponse
                .getContentType()
                .ifPresent(gatewayResponse::contentType);

        return gatewayResponse;
    }
}