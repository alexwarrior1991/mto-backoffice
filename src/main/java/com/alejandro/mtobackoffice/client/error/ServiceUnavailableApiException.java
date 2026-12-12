package com.alejandro.mtobackoffice.client.error;

import org.springframework.http.HttpStatusCode;

import java.time.Duration;
import java.util.Optional;

/**
 * El servicio no esta: 503 del fallback del circuit breaker del gateway (con {@code Retry-After}
 * y {@code service}), o 502/504 por un fallo o timeout aguas abajo. El 503 es transitorio: la peticion
 * no llego a salir, y la vista lo dice y ofrece reintentar.
 *
 * <p>El 504 no: el gateway lo contesta (con el mismo cuerpo, {@code service} y {@code correlationId}, y
 * sin {@code Retry-After}) cuando la peticion ya habia salido y el servicio no respondio en sus 15 s. El
 * servicio pudo hacerla, asi que {@code UiErrors} no dice «reintenta» sino «no se sabe si se hizo:
 * compruebalo antes de repetirla».</p>
 */
public class ServiceUnavailableApiException extends BackofficeApiException {

    private final transient Duration retryAfter;

    ServiceUnavailableApiException(String message, HttpStatusCode status, ApiProblem problem, String correlationId,
                                   String operation, Duration retryAfter) {
        super(message, status, problem, correlationId, operation, null);
        this.retryAfter = retryAfter;
    }

    public Optional<Duration> getRetryAfter() {
        return Optional.ofNullable(retryAfter);
    }
}
