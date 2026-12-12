package com.alejandro.mtobackoffice.configuration.security;

import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.http.converter.FormHttpMessageConverter;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientProvider;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientProviderBuilder;
import org.springframework.security.oauth2.client.endpoint.OAuth2AccessTokenResponseClient;
import org.springframework.security.oauth2.client.endpoint.OAuth2AuthorizationCodeGrantRequest;
import org.springframework.security.oauth2.client.endpoint.RestClientAuthorizationCodeTokenResponseClient;
import org.springframework.security.oauth2.client.endpoint.RestClientRefreshTokenTokenResponseClient;
import org.springframework.security.oauth2.client.http.OAuth2ErrorResponseErrorHandler;
import org.springframework.security.oauth2.client.oidc.authentication.OidcIdTokenDecoderFactory;
import org.springframework.security.oauth2.client.oidc.authentication.OidcIdTokenValidator;
import org.springframework.security.oauth2.client.registration.ClientRegistration;
import org.springframework.security.oauth2.core.http.converter.OAuth2AccessTokenResponseHttpMessageConverter;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoderFactory;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestOperations;
import org.springframework.web.client.RestTemplate;

import java.net.http.HttpClient;
import java.time.Duration;

/**
 * Los clientes HTTP con plazo de las llamadas a Keycloak que hace Spring Security: el endpoint de token
 * (canjear el codigo del login y renovar con el refresh token) y el JWK Set (el ID token del login y el
 * access token que lee {@link AccessTokenReader}). Son los que Spring Security construye por defecto, con
 * los mismos conversores, el mismo manejador de errores y los mismos validadores, mas los plazos de
 * {@link KeycloakHttpProperties}. El userinfo no se pide (el registro no lo declara), asi que no hay
 * tercera llamada que acotar.
 */
public final class KeycloakHttpClients {

    private KeycloakHttpClients() {
    }

    /**
     * El proveedor de {@code refresh_token} para el {@code AuthorizedClientServiceOAuth2AuthorizedClientManager}
     * construido a mano ({@code setAuthorizedClientProvider}): el de siempre, con el endpoint de token bajo plazo.
     */
    public static OAuth2AuthorizedClientProvider refreshTokenProvider(KeycloakHttpProperties properties) {
        RestClientRefreshTokenTokenResponseClient tokenClient = new RestClientRefreshTokenTokenResponseClient();
        tokenClient.setRestClient(tokenRestClient(properties.tokenConnectTimeout(), properties.tokenReadTimeout()));
        return OAuth2AuthorizedClientProviderBuilder.builder()
                .refreshToken(refreshToken -> refreshToken.accessTokenResponseClient(tokenClient))
                .build();
    }

    /**
     * El cliente con el que {@code oauth2Login} canjea el codigo por los tokens al entrar
     * ({@code tokenEndpoint().accessTokenResponseClient(...)}): el de por defecto, bajo plazo.
     */
    public static OAuth2AccessTokenResponseClient<OAuth2AuthorizationCodeGrantRequest> authorizationCodeTokenClient(
            KeycloakHttpProperties properties) {
        RestClientAuthorizationCodeTokenResponseClient tokenClient = new RestClientAuthorizationCodeTokenResponseClient();
        tokenClient.setRestClient(tokenRestClient(properties.tokenConnectTimeout(), properties.tokenReadTimeout()));
        return tokenClient;
    }

    /**
     * El {@code RestClient} del endpoint de token. Repite el que crea
     * {@code AbstractRestClientOAuth2AccessTokenResponseClient} en su constructor (Spring Security 7.1): el
     * conversor de formulario para la peticion, el de la respuesta de token y el manejador que convierte el
     * 400 con {@code {"error": ...}} en {@code OAuth2AuthorizationException} con su codigo. Sin ellos {@code setRestClient} deja un
     * cliente que no sabe leer la respuesta. Lo unico que cambia es la fabrica de peticiones: el
     * {@code HttpClient} de la JDK, que es tambien el que usa por defecto, con plazo de conexion y de
     * respuesta. No la de {@code HttpURLConnection} ({@code SimpleClientHttpRequestFactory}): con ella el 401
     * con el que Keycloak rechaza un secreto llega sin cuerpo y se pierde el motivo.
     */
    public static RestClient tokenRestClient(Duration connectTimeout, Duration readTimeout) {
        JdkClientHttpRequestFactory requestFactory = new JdkClientHttpRequestFactory(HttpClient.newBuilder()
                .version(HttpClient.Version.HTTP_1_1)
                .connectTimeout(connectTimeout)
                .build());
        requestFactory.setReadTimeout(readTimeout);
        return RestClient.builder()
                .requestFactory(requestFactory)
                .configureMessageConverters(converters -> converters
                        .addCustomConverter(new FormHttpMessageConverter())
                        .addCustomConverter(new OAuth2AccessTokenResponseHttpMessageConverter()))
                .defaultStatusHandler(new OAuth2ErrorResponseErrorHandler())
                .build();
    }

    /**
     * El {@code RestOperations} del JWK Set para {@code NimbusJwtDecoder.withJwkSetUri(...).restOperations(...)}:
     * el mismo {@code RestTemplate} sobre {@code SimpleClientHttpRequestFactory} que usa el decodificador por
     * defecto ({@code RestTemplateWithDefaultTimeouts}), con estos plazos en vez de sus 30 s y 30 s.
     */
    public static RestOperations jwkSetRestOperations(Duration connectTimeout, Duration readTimeout) {
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(connectTimeout);
        requestFactory.setReadTimeout(readTimeout);
        return new RestTemplate(requestFactory);
    }

    /**
     * La fabrica del decodificador del ID token que usa {@code oauth2Login} (la recoge como bean
     * {@code JwtDecoderFactory<ClientRegistration>}). {@code OidcIdTokenDecoderFactory}, la de por defecto, no
     * deja cambiar el cliente con el que descarga el JWK Set, asi que aqui se repite lo que hace para un
     * registro firmado con RS256 (Spring Security 7.1, {@code buildDecoder} y {@code createDecoder}): el
     * mismo algoritmo, los mismos validadores ({@code DefaultOidcIdTokenValidatorFactory}: los de por
     * defecto y {@code OidcIdTokenValidator}) y el mismo conversor de claims. Lo unico que cambia es el plazo.
     */
    public static JwtDecoderFactory<ClientRegistration> idTokenDecoderFactory(KeycloakHttpProperties properties) {
        return registration -> {
            NimbusJwtDecoder decoder = NimbusJwtDecoder
                    .withJwkSetUri(registration.getProviderDetails().getJwkSetUri())
                    .jwsAlgorithm(SignatureAlgorithm.RS256)
                    .restOperations(jwkSetRestOperations(properties.jwkSetConnectTimeout(), properties.jwkSetReadTimeout()))
                    .build();
            decoder.setJwtValidator(JwtValidators.createDefaultWithValidators(new OidcIdTokenValidator(registration)));
            decoder.setClaimSetConverter(OidcIdTokenDecoderFactory.createDefaultClaimTypeConverter());
            return decoder;
        };
    }
}
