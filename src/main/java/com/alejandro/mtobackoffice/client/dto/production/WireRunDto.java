package com.alejandro.mtobackoffice.client.dto.production;

import java.math.BigDecimal;
import java.util.UUID;

/** Un canton: el tramo de hilo entre dos anclajes de una via. Sobre su longitud se miden los metros registrados. */
public record WireRunDto(UUID id, String code, Long trackId, Long executionPackageId, BigDecimal startKp, BigDecimal endKp, BigDecimal lengthM,
                         String notes, Boolean enabled, Long version) {

    public boolean isEnabled() {
        return !Boolean.FALSE.equals(enabled);
    }
}
