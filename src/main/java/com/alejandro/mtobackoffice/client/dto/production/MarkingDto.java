package com.alejandro.mtobackoffice.client.dto.production;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/** Una vez que se marco avance a mano: que, donde, quien y cuando, cuanto sigue puesto de ella y quien la deshizo. */
public record MarkingDto(UUID id, Long executionPackageId, List<Long> trackIds, List<Activity> activities, String notes, BigDecimal elements,
                         BigDecimal metres, BigDecimal remainingElements, BigDecimal remainingMetres, Instant markedAt, String markedBy,
                         Instant undoneAt, String undoneBy) {

    public MarkingDto {
        trackIds = trackIds == null ? List.of() : List.copyOf(trackIds);
        activities = activities == null ? List.of() : List.copyOf(activities);
    }

    public record Activity(String code, String name) {
    }

    public boolean isUndone() {
        return undoneAt != null;
    }
}
