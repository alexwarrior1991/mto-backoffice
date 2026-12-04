package com.alejandro.mtobackoffice.client.dto.production;

import java.math.BigDecimal;
import java.util.UUID;

/** Algo que hay que construir, tal como llego de mto-configuration: un perfil, una mensula, un seccionador o un aislador. */
public record WorkElementDto(UUID id, WorkElementType type, String code, Long trackId, Long executionPackageId, BigDecimal kp,
                             Integer orderInTrack, Boolean enabled) {

    /** Su codigo y su kp, que es como se reconoce en la via. */
    public String label() {
        return kp == null ? String.valueOf(code) : code + " (kp " + kp.stripTrailingZeros().toPlainString() + ")";
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof WorkElementDto element && java.util.Objects.equals(id, element.id);
    }

    @Override
    public int hashCode() {
        return java.util.Objects.hashCode(id);
    }
}
