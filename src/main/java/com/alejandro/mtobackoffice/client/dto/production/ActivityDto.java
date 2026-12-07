package com.alejandro.mtobackoffice.client.dto.production;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

/**
 * Una actividad de obra del catalogo. Su codigo, su fase, sobre que se mide y a que aplica no cambian nunca: lo ya
 * registrado se mide con ellos.
 */
public record ActivityDto(UUID id, String code, String name, Integer sortOrder, WorkScope scope, WorkApplicability applicability, WorkUnit unit,
                          BigDecimal weight, Boolean active, Long version, WorkStage stage, List<WireSystem> wireSystems) {

    public ActivityDto {
        wireSystems = wireSystems == null ? List.of() : List.copyOf(wireSystems);
    }

    /** Una actividad de un servicio que no dice a que sistemas de tendido aplica. */
    public ActivityDto(UUID id, String code, String name, Integer sortOrder, WorkScope scope, WorkApplicability applicability, WorkUnit unit,
                       BigDecimal weight, Boolean active, Long version, WorkStage stage) {
        this(id, code, name, sortOrder, scope, applicability, unit, weight, active, version, stage, null);
    }

    /**
     * Si se hace sobre ese tramo: la que no dice sus sistemas (un servicio anterior) vale para todos, y decide el
     * servicio.
     */
    public boolean appliesTo(WireRunDto run) {
        return wireSystems.isEmpty() || wireSystems.contains(run.systemOrDefault());
    }

    /** A que aplica: una de tendido, a sus sistemas; las demas, a lo que dice su aplicabilidad. */
    public String appliesToLabel() {
        if (!wireSystems.isEmpty()) {
            return wireSystems.stream().map(WireSystem::label).collect(java.util.stream.Collectors.joining(", "));
        }
        return applicability == null ? "" : applicability.label();
    }

    /** Una actividad de un servicio que no dice su fase. */
    public ActivityDto(UUID id, String code, String name, Integer sortOrder, WorkScope scope, WorkApplicability applicability, WorkUnit unit,
                       BigDecimal weight, Boolean active, Long version) {
        this(id, code, name, sortOrder, scope, applicability, unit, weight, active, version, null, null);
    }

    public boolean isActive() {
        return Boolean.TRUE.equals(active);
    }

    public boolean isMeasuredOnWireRuns() {
        return scope == WorkScope.WIRE_RUN;
    }
}
