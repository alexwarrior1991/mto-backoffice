package com.alejandro.mtobackoffice.client.dto.production;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Una linea de avance: una actividad sobre un elemento (una unidad) o sobre un canton (unos metros), uno de
 * los dos. {@code warning} solo viene al registrarla y es un aviso, no un rechazo: la linea esta guardada.
 */
public record ProgressEntryDto(UUID id, String activityCode, String activityName, WorkUnit unit, ElementRef element, WireRunRef wireRun,
                               BigDecimal quantity, String notes, String warning, BigDecimal fromKp, BigDecimal toKp) {

    /** Sin tramo: una linea sobre un elemento, o de un servicio anterior. */
    public ProgressEntryDto(UUID id, String activityCode, String activityName, WorkUnit unit, ElementRef element, WireRunRef wireRun,
                            BigDecimal quantity, String notes, String warning) {
        this(id, activityCode, activityName, unit, element, wireRun, quantity, notes, warning, null, null);
    }

    /** Si la linea dijo entre que KP se tendio. */
    public boolean hasStretch() {
        return fromKp != null && toKp != null;
    }

    public record ElementRef(UUID id, WorkElementType type, String code, Long trackId, BigDecimal kp, Boolean enabled) {
    }

    public record WireRunRef(UUID id, String code, Long trackId, BigDecimal lengthM) {
    }

    /** El codigo de aquello sobre lo que se registro. */
    public String targetCode() {
        return element != null ? element.code() : wireRun == null ? "" : wireRun.code();
    }

    public Long trackId() {
        return element != null ? element.trackId() : wireRun == null ? null : wireRun.trackId();
    }
}
