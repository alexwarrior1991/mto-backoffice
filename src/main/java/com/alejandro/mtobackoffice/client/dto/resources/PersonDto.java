package com.alejandro.mtobackoffice.client.dto.resources;

import java.util.UUID;

/**
 * Una persona de mto-resources, solo con lo que usan las pantallas. {@code version} vuelve como se
 * leyo en la modificacion: si otra persona guardo antes, el servicio responde 409 {@code CON-001}.
 * {@code userEnabled} y {@code keycloakUserId} dicen como esta su usuario en Keycloak (el id es el de su
 * ficha en Usuarios); son solo de salida.
 */
public record PersonDto(UUID id, String code, String employeeNumber, String firstName, String lastName, String fullName,
                        String username, PersonCategory category, PersonEmployer employer, String company, String phone,
                        Boolean active, Long version, Boolean userEnabled, String keycloakUserId) {

    /** Sin lo de su usuario, que un servicio anterior no manda. */
    public PersonDto(UUID id, String code, String employeeNumber, String firstName, String lastName, String fullName,
                     String username, PersonCategory category, PersonEmployer employer, String company, String phone,
                     Boolean active, Long version) {
        this(id, code, employeeNumber, firstName, lastName, fullName, username, category, employer, company, phone, active, version, null, null);
    }

    public boolean hasUsername() {
        return username != null && !username.isBlank();
    }

    /**
     * Su usuario de Keycloak esta desactivado: solo cuando el servicio lo dice con {@code userEnabled: false}.
     * Sin la clave (un servicio anterior, o una persona sin usuario) no se sabe, y no se marca nada.
     */
    public boolean isUserDisabled() {
        return hasUsername() && Boolean.FALSE.equals(userEnabled);
    }

    /** {@code PER-000003 · Yossi Cohen}, como se nombra en los titulos y las confirmaciones. */
    public String label() {
        return fullName == null || fullName.isBlank() ? code : code + " · " + fullName;
    }

    public boolean isActive() {
        return Boolean.TRUE.equals(active);
    }
}
