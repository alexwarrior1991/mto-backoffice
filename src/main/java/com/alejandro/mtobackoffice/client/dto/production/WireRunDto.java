package com.alejandro.mtobackoffice.client.dto.production;

import java.math.BigDecimal;
import java.util.UUID;

/** Un canton: el tramo de hilo entre dos anclajes de una via. Sobre su longitud se miden los metros registrados. */
public record WireRunDto(UUID id, String code, Long trackId, Long executionPackageId, BigDecimal startKp, BigDecimal endKp, BigDecimal lengthM,
                         String notes, Boolean enabled, Long version, WireSystem system) {

    /** Un canton de un servicio que no dice su sistema. */
    public WireRunDto(UUID id, String code, Long trackId, Long executionPackageId, BigDecimal startKp, BigDecimal endKp, BigDecimal lengthM,
                      String notes, Boolean enabled, Long version) {
        this(id, code, trackId, executionPackageId, startKp, endKp, lengthM, notes, enabled, version, null);
    }

    /** Su sistema, con el de siempre (catenaria flexible) si el servicio no lo dice. */
    public WireSystem systemOrDefault() {
        return WireSystem.orDefault(system);
    }

    public boolean isEnabled() {
        return !Boolean.FALSE.equals(enabled);
    }
}
