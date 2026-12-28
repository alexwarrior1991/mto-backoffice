package com.alejandro.mtobackoffice.client.dto.production;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

/**
 * Lo que se marca o se desmarca a mano. Lo vacio no viaja: sin vias es todo el paquete, y sin elementos, cantones ni
 * tramo, todo lo que le falte a cada actividad.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record MarkingRequest(Long executionPackageId, List<Long> trackIds, List<String> activityCodes, List<UUID> elementIds,
                             List<UUID> wireRunIds, BigDecimal fromKp, BigDecimal toKp, String notes) {

    /** Lo que admite el servicio en una peticion. */
    public static final int MAX_ELEMENTS = 2000;
    public static final int MAX_WIRE_RUNS = 500;
    public static final int NOTES_LENGTH = 500;

    public MarkingRequest {
        trackIds = orNull(trackIds);
        activityCodes = List.copyOf(activityCodes);
        elementIds = orNull(elementIds);
        wireRunIds = orNull(wireRunIds);
        notes = notes == null || notes.isBlank() ? null : notes.trim();
    }

    /** Todo lo que les falta a esas actividades en esas vias. */
    public static MarkingRequest everything(Long executionPackageId, List<Long> trackIds, List<String> activityCodes, String notes) {
        return new MarkingRequest(executionPackageId, trackIds, activityCodes, null, null, null, null, notes);
    }

    /** Unos elementos de una via; un poste vale tambien para sus mensulas y sus seccionadores. */
    public static MarkingRequest onElements(Long executionPackageId, Long trackId, List<String> activityCodes, Collection<UUID> elementIds, String notes) {
        return new MarkingRequest(executionPackageId, List.of(trackId), activityCodes, List.copyOf(elementIds), null, null, null, notes);
    }

    /** Unos cantones de una via, enteros o entre dos KP; con el tramo, sin cantones es lo que cae en el. */
    public static MarkingRequest onWireRuns(Long executionPackageId, Long trackId, List<String> activityCodes, Collection<UUID> wireRunIds,
                                            BigDecimal fromKp, BigDecimal toKp, String notes) {
        return new MarkingRequest(executionPackageId, List.of(trackId), activityCodes, null, List.copyOf(wireRunIds), fromKp, toKp, notes);
    }

    private static <T> List<T> orNull(List<T> values) {
        return values == null || values.isEmpty() ? null : List.copyOf(values);
    }
}
