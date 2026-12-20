package com.alejandro.mtobackoffice.client.error;

import org.springframework.http.HttpStatus;

/**
 * La peticion no llego a salir: el gateway no acepta la conexion, no se resuelve su nombre o no se
 * conecta dentro del {@code connect-timeout}. No hay estado ni cuerpo que leer, asi que no pasa por
 * {@link ApiErrorDecoder}: lo traduce {@code TransportFailureInterceptor}, y es el {@code NetworkError}
 * de mto-frontend. Nadie pudo hacer nada con ella: es transitorio y reintentar vale. Su referencia es
 * el {@code X-Correlation-Id} que se habria mandado.
 *
 * <p>La que si salio y se quedo sin respuesta (el {@code read-timeout}) es otra cosa,
 * {@link UnansweredApiException}: no se sabe si se hizo.</p>
 *
 * <p>Tambien lo es que Keycloak no conteste al renovar el token de la persona ({@code UserTokenProvider}):
 * no es una sesion caducada, la llamada al gateway no llego a salir (no hay referencia) y reintentar vale.</p>
 *
 * <p>{@link #getStatus()} dice 503, que es lo que una descarga servida por esta aplicacion
 * responde al navegador; ningun servicio lo ha dicho.</p>
 */
public class UnreachableApiException extends BackofficeApiException {

    public UnreachableApiException(String operation, String correlationId, Throwable cause) {
        super(describe(operation, cause), HttpStatus.SERVICE_UNAVAILABLE, ApiProblem.empty(), correlationId,
                operation, cause);
    }

    private static String describe(String operation, Throwable cause) {
        StringBuilder message = new StringBuilder(operation == null ? "API call" : operation).append(" -> no response");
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
