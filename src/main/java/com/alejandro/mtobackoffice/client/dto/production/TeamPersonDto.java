package com.alejandro.mtobackoffice.client.dto.production;

import java.util.UUID;

/** Una persona de un equipo de construccion, tal como la cuenta mto-resources. */
public record TeamPersonDto(UUID personId, String code, String fullName, String username, String category) {

    public String label() {
        return code == null || code.isBlank() ? String.valueOf(fullName) : code + " · " + fullName;
    }
}
