package com.alejandro.mtobackoffice.client.error;

import org.springframework.http.HttpStatus;

/**
 * La peticion salio hacia el gateway y no hubo respuesta: vencio el {@code read-timeout}, o la conexion
 * se corto sin contestar. A diferencia de {@link UnreachableApiException} (no llego a salir), el servicio
 * pudo hacerla, como tras el 504 del gateway: se dice igual («no se sabe si la operacion se hizo»), con
 * el {@code X-Correlation-Id} que se mando como referencia para buscarla, y sin invitar a reintentar. Es
 * el {@code UnansweredError} de mto-frontend. Lo traduce {@code TransportFailureInterceptor}, y aqui cae
 * tambien lo que no se sabe clasificar: ante la duda, no se invita a repetir.
 *
 * <p>{@link #getStatus()} dice 504, que es lo que una descarga servida por esta aplicacion responde
 * al navegador; ningun servicio lo ha dicho.</p>
 */
public class UnansweredApiException extends BackofficeApiException {

    public UnansweredApiException(String operation, String correlationId, Throwable cause) {
        super(describe(operation, cause), HttpStatus.GATEWAY_TIMEOUT, ApiProblem.empty(), correlationId,
                operation, cause);
    }

    private static String describe(String operation, Throwable cause) {
        StringBuilder message = new StringBuilder(operation == null ? "API call" : operation)
                .append(" -> sent, no response");
        if (cause != null) {
            message.append(" (").append(cause.getClass().getSimpleName());
            if (cause.getMessage() != null) {
                message.append(": ").append(cause.getMessage());
            }
            message.append(')');
        }
        return message.toString();
    }
}
