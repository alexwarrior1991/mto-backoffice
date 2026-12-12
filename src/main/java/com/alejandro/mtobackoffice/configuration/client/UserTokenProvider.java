package com.alejandro.mtobackoffice.configuration.client;

import com.alejandro.mtobackoffice.client.error.SessionExpiredApiException;
import com.alejandro.mtobackoffice.client.error.UnreachableApiException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.oauth2.client.ClientAuthorizationException;
import org.springframework.security.oauth2.client.OAuth2AuthorizeRequest;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientManager;
import org.springframework.security.oauth2.core.OAuth2ErrorCodes;

import java.util.Set;

/**
 * El access token de una persona, pedido por su nombre de principal desde cualquier hilo.
 *
 * <p>Apoyado en {@code AuthorizedClientServiceOAuth2AuthorizedClientManager} y no en el manager
 * ligado a la peticion HTTP: {@code UI.access()}, push y el sondeo de trabajos corren sin
 * {@code HttpServletRequest}. El login ya hizo el authorization_code; aqui solo se refresca
 * (los access token duran cinco minutos). Sin token, o con el refresh caducado, la unica salida es
 * volver a entrar, y eso es lo que dice {@link SessionExpiredApiException}.</p>
 *
 * <p>Que Keycloak no conteste no es una sesion caducada. Si el endpoint de token no responde dentro de
 * su plazo ({@code app.keycloak.http.token-*}), rechaza la conexion, contesta algo que no es una respuesta
 * de token o un 5xx, Keycloak no ha dicho que no: el refresh token sigue guardado y la siguiente llamada
 * lo vuelve a intentar. Eso es {@link UnreachableApiException} («no se ha podido contactar, vuelve a
 * intentarlo»), no el «hay que volver a entrar» que mandaria a la persona a un login que tampoco contesta
 * y, si escribia algo, a perderlo. Es seguro reintentar: la llamada al gateway no llego a salir.</p>
 */
public class UserTokenProvider {

    private static final Logger LOGGER = LoggerFactory.getLogger(UserTokenProvider.class);

    /** La operacion que dice el fallo: no hay llamada al gateway todavia. */
    static final String TOKEN_REFRESH = "Keycloak token refresh";

    /**
     * Los codigos con los que Spring Security dice que el endpoint de token no ha dado una respuesta:
     * {@code invalid_token_response} es el fallo de transporte (plazo vencido, conexion rechazada) o un
     * cuerpo ilegible, y los otros dos, un 5xx de Keycloak. Cualquier otro ({@code invalid_grant}: el
     * refresh token caducado o la sesion SSO cerrada) es Keycloak diciendo que no.
     */
    private static final Set<String> KEYCLOAK_DID_NOT_ANSWER = Set.of(
            "invalid_token_response", OAuth2ErrorCodes.SERVER_ERROR, OAuth2ErrorCodes.TEMPORARILY_UNAVAILABLE);

    private final OAuth2AuthorizedClientManager authorizedClientManager;
    private final String clientRegistrationId;

    public UserTokenProvider(OAuth2AuthorizedClientManager authorizedClientManager, String clientRegistrationId) {
        this.authorizedClientManager = authorizedClientManager;
        this.clientRegistrationId = clientRegistrationId;
    }

    public String accessToken(String principalName) {
        OAuth2AuthorizeRequest request = OAuth2AuthorizeRequest.withClientRegistrationId(clientRegistrationId)
                .principal(principalName)
                .build();
        OAuth2AuthorizedClient client;
        try {
            client = authorizedClientManager.authorize(request);
        } catch (ClientAuthorizationException exception) {
            if (KEYCLOAK_DID_NOT_ANSWER.contains(exception.getError().getErrorCode())) {
                UnreachableApiException unreachable = new UnreachableApiException(TOKEN_REFRESH, null, exception);
                LOGGER.warn("{} for '{}'", unreachable.getMessage(), principalName);
                throw unreachable;
            }
            throw new SessionExpiredApiException("The Keycloak session of '" + principalName
                    + "' can no longer be refreshed (" + exception.getError().getErrorCode() + "): log in again", exception);
        }
        if (client == null) {
            throw new SessionExpiredApiException("There is no token for '" + principalName + "': log in again", null);
        }
        return client.getAccessToken().getTokenValue();
    }
}
