package com.alejandro.mtobackoffice.client.dto.production;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Una actividad de obra del catalogo. Su codigo, su fase, sobre que se mide y a que aplica no cambian nunca: lo ya
 * registrado se mide con ellos.
 */
public record ActivityDto(UUID id, String code, String name, Integer sortOrder, WorkScope scope, WorkApplicability applicability, WorkUnit unit,
                          BigDecimal weight, Boolean active, Long version, WorkStage stage) {

    /** Una actividad de un servicio que no dice su fase. */
    public ActivityDto(UUID id, String code, String name, Integer sortOrder, WorkScope scope, WorkApplicability applicability, WorkUnit unit,
                       BigDecimal weight, Boolean active, Long version) {
        this(id, code, name, sortOrder, scope, applicability, unit, weight, active, version, null);
    }

    public boolean isActive() {
        return Boolean.TRUE.equals(active);
    }

    public boolean isMeasuredOnWireRuns() {
        return scope == WorkScope.WIRE_RUN;
    }
}
