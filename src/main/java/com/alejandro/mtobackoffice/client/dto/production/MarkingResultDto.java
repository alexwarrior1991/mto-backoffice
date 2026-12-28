package com.alejandro.mtobackoffice.client.dto.production;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

/**
 * Lo que hizo marcar o desmarcar, actividad por actividad. Sin {@code markingId} no se marco nada. {@code changed}, lo
 * marcado o lo quitado; {@code alreadyDone}, lo que ya estaba (al desmarcar, lo que se queda porque es de un parte);
 * {@code draft}, lo que esta en un parte en borrador.
 */
public record MarkingResultDto(UUID markingId, List<Line> lines) {

    public MarkingResultDto {
        lines = lines == null ? List.of() : List.copyOf(lines);
    }

    public record Line(String activityCode, String activityName, WorkUnit unit, BigDecimal changed, BigDecimal alreadyDone, BigDecimal draft) {
    }
}
