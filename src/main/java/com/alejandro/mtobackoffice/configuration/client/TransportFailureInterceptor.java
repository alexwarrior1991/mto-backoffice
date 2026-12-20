package com.alejandro.mtobackoffice.configuration.client;

import com.alejandro.mtobackoffice.client.error.BackofficeApiException;
import com.alejandro.mtobackoffice.client.error.UnansweredApiException;
import com.alejandro.mtobackoffice.client.error.UnreachableApiException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpRequest;
import org.springframework.http.client.ClientHttpRequestExecution;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.http.client.ClientHttpResponse;

import java.io.IOException;
import java.net.ConnectException;
import java.net.NoRouteToHostException;
import java.net.UnknownHostException;
import java.net.http.HttpConnectTimeoutException;
import java.nio.channels.UnresolvedAddressException;

/**
 * Tipa lo que no llega a ser una respuesta. Sin esto el {@code RestClient} lo lanza como
 * {@code ResourceAccessException}, que no es un {@code BackofficeApiException}: las vistas no lo capturan
 * y la pantalla acaba en el error interno de Vaadin.
 *
 * <p>Son dos casos, y no se dicen igual. El cliente es el de la JDK ({@code JdkClientHttpRequestFactory},
 * el que Boot elige sin Apache HttpClient, Jetty ni Reactor en el classpath), y lo que lanza es:</p>
 * <ul>
 *   <li><b>La peticion no llego a salir</b>, {@link UnreachableApiException}: conexion rechazada o nombre
 *   sin resolver ({@link ConnectException}, con {@code ClosedChannelException} o
 *   {@link UnresolvedAddressException} de causa) y el {@code connect-timeout}
 *   ({@link HttpConnectTimeoutException}). Reintentar vale.</li>
 *   <li><b>Salio y no hubo respuesta</b>, {@link UnansweredApiException}: el {@code read-timeout}
 *   ({@code HttpTimeoutException} «Request cancelled», que no es la de conexion), el gateway que cierra sin
 *   contestar ({@code IOException} con {@code EOFException}) y <b>cualquier otra cosa</b>: lo que no se
 *   sabe clasificar cae de este lado, porque el servicio pudo hacerla.</li>
 * </ul>
 *
 * <p>Va el ultimo de la cadena, despues de {@link CorrelationIdInterceptor}: asi la peticion ya
 * lleva el id de correlacion que se mando, que es la referencia del fallo.</p>
 */
public class TransportFailureInterceptor implements ClientHttpRequestInterceptor {

    private static final Logger LOGGER = LoggerFactory.getLogger(TransportFailureInterceptor.class);

    private final String correlationHeader;

    public TransportFailureInterceptor(String correlationHeader) {
        this.correlationHeader = correlationHeader;
    }

    @Override
    public ClientHttpResponse intercept(HttpRequest request, byte[] body, ClientHttpRequestExecution execution) {
        try {
            return execution.execute(request, body);
        } catch (IOException failure) {
            String operation = request.getMethod() + " " + request.getURI().getPath();
            String correlationId = request.getHeaders().getFirst(correlationHeader);
            BackofficeApiException typed = neverSent(failure)
                    ? new UnreachableApiException(operation, correlationId, failure)
                    : new UnansweredApiException(operation, correlationId, failure);
            // Como ApiErrorDecoder con una respuesta de error: una linea, con la referencia.
            LOGGER.warn("{} (reference={})", typed.getMessage(), typed.getReference());
            throw typed;
        }
    }

    /**
     * Si el fallo dice, sin duda, que no se llego a conectar: entonces la peticion no salio. Se mira toda
     * la cadena de causas, porque quien falla al conectar va a veces envuelto.
     */
    static boolean neverSent(Throwable failure) {
        int depth = 0;
        for (Throwable cause = failure; cause != null && depth < 10; cause = cause.getCause(), depth++) {
            if (cause instanceof ConnectException || cause instanceof HttpConnectTimeoutException
                    || cause instanceof UnknownHostException || cause instanceof NoRouteToHostException
                    || cause instanceof UnresolvedAddressException) {
                return true;
            }
        }
        return false;
    }
}
