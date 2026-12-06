package com.alejandro.mtobackoffice.client.dto.production;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

/**
 * Lo que se hizo de una actividad: sobre varios elementos de una vez (una unidad cada uno, sin cantidad) o
 * unos metros sobre un canton, con el tramo entre dos KP si se dice.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ProgressEntriesRequest(String activityCode, List<UUID> elementIds, UUID wireRunId, BigDecimal quantity, String notes,
                                     BigDecimal fromKp, BigDecimal toKp) {

    public static ProgressEntriesRequest onElements(String activityCode, List<UUID> elementIds, String notes) {
        return new ProgressEntriesRequest(activityCode, List.copyOf(elementIds), null, null, blankToNull(notes), null, null);
    }

    public static ProgressEntriesRequest onWireRun(String activityCode, UUID wireRunId, BigDecimal metres, String notes) {
        return onWireRun(activityCode, wireRunId, metres, notes, null, null);
    }

    /**
     * Unos metros sobre un canton, diciendo entre que KP se tendieron (los dos o ninguno). Con el tramo y sin
     * metros, los metros los pone el servicio: son su distancia.
     */
    public static ProgressEntriesRequest onWireRun(String activityCode, UUID wireRunId, BigDecimal metres, String notes, BigDecimal fromKp,
                                                   BigDecimal toKp) {
        return new ProgressEntriesRequest(activityCode, null, wireRunId, metres, blankToNull(notes), fromKp, toKp);
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
