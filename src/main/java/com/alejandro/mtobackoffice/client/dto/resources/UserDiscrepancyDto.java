package com.alejandro.mtobackoffice.client.dto.resources;

import java.util.UUID;

/**
 * Una persona activa cuyo usuario no vale en Keycloak. {@code reason} es la cadena leida
 * ({@code USER_NOT_FOUND}, {@code USER_DISABLED}): una que esta aplicacion no conoce se ensena tal cual.
 */
public record UserDiscrepancyDto(UUID personId, String personCode, String fullName, String username, PersonCategory category,
                                 String keycloakUserId, String reason) {

    public String personLabel() {
        if (personCode == null) {
            return fullName == null ? "" : fullName;
        }
        return fullName == null || fullName.isBlank() ? personCode : personCode + " · " + fullName;
    }

    /** Por que no vale, dicho; una razon nueva del servicio, cruda. */
    public String reasonLabel() {
        if (reason == null) {
            return "";
        }
        return switch (reason) {
            case "USER_NOT_FOUND" -> "El usuario no existe";
            case "USER_DISABLED" -> "Usuario desactivado";
            default -> reason;
        };
    }
}
