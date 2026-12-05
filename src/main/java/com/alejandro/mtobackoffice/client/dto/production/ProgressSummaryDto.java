package com.alejandro.mtobackoffice.client.dto.production;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/** El avance de la obra, o de un paquete: el total ponderado y cada actividad. */
public record ProgressSummaryDto(Long executionPackageId, LocalDate asOf, BigDecimal ratio, BigDecimal plannedRatio, ProgressStatus status,
                                 List<ActivityProgressDto> activities) {

    public ProgressSummaryDto {
        activities = activities == null ? List.of() : List.copyOf(activities);
    }
}
