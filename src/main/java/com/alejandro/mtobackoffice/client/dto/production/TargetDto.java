package com.alejandro.mtobackoffice.client.dto.production;

import java.time.LocalDate;
import java.util.UUID;

/** Lo previsto para una actividad en un paquete: cuando empieza y cuando acaba. */
public record TargetDto(UUID id, Long executionPackageId, String activityCode, String activityName, LocalDate plannedStart, LocalDate plannedEnd,
                        Long version) {
}
