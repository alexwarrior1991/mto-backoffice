package com.alejandro.mtobackoffice.client.dto.production;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

/**
 * Lo que se hizo de una actividad: sobre varios elementos de una vez (una unidad cada uno, sin cantidad) o
 * unos metros sobre un canton.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ProgressEntriesRequest(String activityCode, List<UUID> elementIds, UUID wireRunId, BigDecimal quantity, String notes) {

    public static ProgressEntriesRequest onElements(String activityCode, List<UUID> elementIds, String notes) {
        return new ProgressEntriesRequest(activityCode, List.copyOf(elementIds), null, null, blankToNull(notes));
    }

    public static ProgressEntriesRequest onWireRun(String activityCode, UUID wireRunId, BigDecimal metres, String notes) {
        return new ProgressEntriesRequest(activityCode, null, wireRunId, metres, blankToNull(notes));
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
