package com.alejandro.mtobackoffice.client.dto.production;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * El avance de la obra, o de un paquete: el total ponderado, cada actividad y, en {@code stages}, el de cada fase
 * con algo que hacer. {@code stages} es nulo de un servicio anterior, que no dice fases.
 */
public record ProgressSummaryDto(Long executionPackageId, LocalDate asOf, BigDecimal ratio, BigDecimal plannedRatio, ProgressStatus status,
                                 List<ActivityProgressDto> activities, List<StageProgressDto> stages) {

    public ProgressSummaryDto {
        activities = activities == null ? List.of() : List.copyOf(activities);
        stages = stages == null ? null : List.copyOf(stages);
    }

    /** El avance de un servicio que no dice fases. */
    public ProgressSummaryDto(Long executionPackageId, LocalDate asOf, BigDecimal ratio, BigDecimal plannedRatio, ProgressStatus status,
                              List<ActivityProgressDto> activities) {
        this(executionPackageId, asOf, ratio, plannedRatio, status, activities, null);
    }

    /** Una fase con sus actividades y su avance; {@code progress} es nulo si la fase no tiene nada que hacer. */
    public record StageGroup(WorkStage stage, StageProgressDto progress, List<ActivityProgressDto> activities) {
    }

    /**
     * Las actividades agrupadas por su fase, en el orden de la obra y con la que no se conoce al final. Vacio si
     * el servicio no dice fases (uno anterior): el panel se queda entonces en una lista.
     */
    public Optional<List<StageGroup>> byStage() {
        if (stages == null || activities.stream().anyMatch(activity -> activity.stage() == null)) {
            return Optional.empty();
        }
        List<StageGroup> groups = new ArrayList<>();
        for (WorkStage stage : WorkStage.values()) {
            List<ActivityProgressDto> own = activities.stream().filter(activity -> activity.stage() == stage).toList();
            if (!own.isEmpty()) {
                groups.add(new StageGroup(stage, stages.stream().filter(row -> row.stage() == stage).findFirst().orElse(null), own));
            }
        }
        return Optional.of(List.copyOf(groups));
    }
}
