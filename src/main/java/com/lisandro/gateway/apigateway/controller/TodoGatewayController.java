package com.lisandro.gateway.apigateway.controller;

import io.micronaut.core.type.Argument;
import io.micronaut.http.HttpHeaders;
import io.micronaut.http.HttpRequest;
import io.micronaut.http.HttpResponse;
import io.micronaut.http.HttpStatus;
import io.micronaut.http.MediaType;
import io.micronaut.http.MutableHttpRequest;
import io.micronaut.http.MutableHttpResponse;
import io.micronaut.http.annotation.*;
import io.micronaut.http.client.HttpClient;
import io.micronaut.http.client.annotation.Client;
import io.micronaut.http.client.exceptions.HttpClientException;
import io.micronaut.http.client.exceptions.HttpClientResponseException;
import io.micronaut.scheduling.TaskExecutors;
import io.micronaut.scheduling.annotation.ExecuteOn;

@Controller("/todos")
@ExecuteOn(TaskExecutors.IO)
public class TodoGatewayController {

    private final HttpClient todoHttpClient;

    public TodoGatewayController(
            @Client(id = "todo") HttpClient todoHttpClient
    ) {
        this.todoHttpClient = todoHttpClient;
    }

    @Get
    public HttpResponse<String> obtenerTodos(
            HttpRequest<?> incomingRequest
    ) {
        MutableHttpRequest<Object> outgoingRequest =
                HttpRequest.GET("/todos");

        return forwardRequest(
                outgoingRequest,
                incomingRequest
        );
    }

    @Post
    public HttpResponse<String> crearTodo(
            @Body String body,
            HttpRequest<?> incomingRequest
    ) {
        MutableHttpRequest<String> outgoingRequest =
                HttpRequest.POST(
                        "/todos",
                        body
                );

        return forwardRequest(
                outgoingRequest,
                incomingRequest
        );
    }

    @Get("/{id}")
    public HttpResponse<String> obtenerTodoPorId(
            @PathVariable String id,
            HttpRequest<?> incomingRequest
    ) {
        MutableHttpRequest<Object> outgoingRequest =
                HttpRequest.GET("/todos/" + id);

        return forwardRequest(
                outgoingRequest,
                incomingRequest
        );
    }

    @Put("/{id}")
    public HttpResponse<String> actualizarTodo(
            @PathVariable String id,
            @Body String body,
            HttpRequest<?> incomingRequest
    ) {
        MutableHttpRequest<String> outgoingRequest =
                HttpRequest.PUT(
                        "/todos/" + id,
                        body
                );

        return forwardRequest(
                outgoingRequest,
                incomingRequest
        );
    }

    @Delete("/{id}")
    public HttpResponse<String> eliminarTodo(
            @PathVariable String id,
            HttpRequest<?> incomingRequest
    ) {
        MutableHttpRequest<Object> outgoingRequest =
                HttpRequest.DELETE("/todos/" + id);

        return forwardRequest(
                outgoingRequest,
                incomingRequest
        );
    }

    private HttpResponse<String> forwardRequest(
            MutableHttpRequest<?> outgoingRequest,
            HttpRequest<?> incomingRequest
    ) {
        copyRequestHeaders(
                incomingRequest,
                outgoingRequest
        );

        try {
            HttpResponse<String> serviceResponse =
                    todoHttpClient
                            .toBlocking()
                            .exchange(
                                    outgoingRequest,
                                    Argument.of(String.class),
                                    Argument.of(String.class)
                            );

            return copyServiceResponse(serviceResponse);

        } catch (HttpClientResponseException exception) {
            /*
             * El microservicio sí respondió, pero con un código de error:
             * 400, 401, 403, 404, 500, etc.
             *
             * Conservamos esa respuesta original.
             */
            return copyServiceResponse(
                    exception.getResponse()
            );

        } catch (HttpClientException exception) {
            /*
             * No fue posible comunicarse con todo-service:
             * servicio apagado, conexión rechazada, DNS incorrecto, etc.
             */
            return HttpResponse
                    .status(HttpStatus.BAD_GATEWAY)
                    .contentType(MediaType.APPLICATION_JSON_TYPE)
                    .body("""
                            {
                              "mensaje": "todo-service no está disponible"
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
                incomingRequest
                        .getHeaders()
                        .get(HttpHeaders.ACCEPT);

        if (accept != null) {
            outgoingRequest.header(
                    HttpHeaders.ACCEPT,
                    accept
            );
        }

        String authorization =
                incomingRequest
                        .getHeaders()
                        .get(HttpHeaders.AUTHORIZATION);

        if (authorization != null) {
            outgoingRequest.header(
                    HttpHeaders.AUTHORIZATION,
                    authorization
            );
        }
    }

    private HttpResponse<String> copyServiceResponse(
            HttpResponse<?> serviceResponse
    ) {
        MutableHttpResponse<String> gatewayResponse =
                HttpResponse.status(
                        serviceResponse.code(),
                        serviceResponse.reason()
                );

        serviceResponse
                .getBody(String.class)
                .ifPresent(gatewayResponse::body);

        serviceResponse
                .getContentType()
                .ifPresent(gatewayResponse::contentType);

        return gatewayResponse;
    }
}