package com.alejandro.mtobackoffice.configuration.security;

/**
 * Los permisos del modulo de produccion (el avance de la obra y los partes diarios): los roles del cliente
 * {@code mto-production-api} tal como los emite {@link KeycloakRoleMapper} ({@code production-read} llega
 * como {@code ROLE_PRODUCTION_READ}). Ninguno implica otro, como en el servicio: escribir es de los partes y
 * sus lineas; supervisar (aprobar, rechazar, los cantones, el catalogo y los objetivos) va siempre junto
 * con escribir; borrar es aparte.
 */
public final class ProductionRoles {

    public static final String PRODUCTION_READ = "PRODUCTION_READ";
    public static final String PRODUCTION_WRITE = "PRODUCTION_WRITE";
    public static final String PRODUCTION_SUPERVISE = "PRODUCTION_SUPERVISE";
    public static final String PRODUCTION_DELETE = "PRODUCTION_DELETE";

    private ProductionRoles() {
    }
}
