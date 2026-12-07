package com.alejandro.mtobackoffice.client.dto.production;

import java.math.BigDecimal;

/** Lo que se cambia de un canton, para un {@code MergePatch}: todo menos su via. */
public record WireRunUpdateRequest(String code, BigDecimal startKp, BigDecimal endKp, BigDecimal lengthM, String notes, Boolean enabled,
                                   WireSystem system) {

    public WireRunUpdateRequest(String code, BigDecimal startKp, BigDecimal endKp, BigDecimal lengthM, String notes, Boolean enabled) {
        this(code, startKp, endKp, lengthM, notes, enabled, null);
    }
}
