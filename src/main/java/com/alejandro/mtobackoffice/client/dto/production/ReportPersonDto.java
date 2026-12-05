package com.alejandro.mtobackoffice.client.dto.production;

import java.math.BigDecimal;
import java.util.UUID;

/** Una persona de un parte, tal como era ese dia. */
public record ReportPersonDto(UUID personId, String code, String fullName, String username, ReportPersonRole role, BigDecimal hours) {

    public String label() {
        return code == null || code.isBlank() ? String.valueOf(fullName) : code + " · " + fullName;
    }
}
