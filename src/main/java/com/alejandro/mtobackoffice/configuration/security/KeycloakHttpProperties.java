package com.alejandro.mtobackoffice.configuration.security;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

import java.time.Duration;

/**
 * Los plazos de las llamadas a Keycloak que Spring Security hace por su cuenta ({@code app.keycloak.http.*})
 * y que, sin esto, no tenian uno razonable: el endpoint de token (canjear el codigo al entrar y renovar el
 * token de la persona, sin plazo ninguno: un Keycloak que acepta la conexion y no contesta colgaba al que
 * llamaba para siempre) y el JWK Set con el que se verifican el ID token y el access token (30 s de conexion
 * y 30 s de lectura). Las mismas properties que los servicios hermanos.
 *
 * @param tokenConnectTimeout  conectar con el endpoint de token
 * @param tokenReadTimeout     la respuesta entera del endpoint de token
 * @param jwkSetConnectTimeout conectar con el JWK Set
 * @param jwkSetReadTimeout    cada lectura de la respuesta del JWK Set
 */
@ConfigurationProperties(prefix = "app.keycloak.http")
public record KeycloakHttpProperties(@DefaultValue("2s") Duration tokenConnectTimeout,
                                     @DefaultValue("5s") Duration tokenReadTimeout,
                                     @DefaultValue("2s") Duration jwkSetConnectTimeout,
                                     @DefaultValue("3s") Duration jwkSetReadTimeout) {

    public KeycloakHttpProperties {
        requirePositive(tokenConnectTimeout, "app.keycloak.http.token-connect-timeout");
        requirePositive(tokenReadTimeout, "app.keycloak.http.token-read-timeout");
        requirePositive(jwkSetConnectTimeout, "app.keycloak.http.jwk-set-connect-timeout");
        requirePositive(jwkSetReadTimeout, "app.keycloak.http.jwk-set-read-timeout");
    }

    /** Un plazo a cero o negativo es, para el cliente HTTP, no tener plazo: mejor no arrancar. */
    private static void requirePositive(Duration value, String property) {
        if (value == null || value.isZero() || value.isNegative()) {
            throw new IllegalArgumentException(property + " must be a positive duration");
        }
    }
}
