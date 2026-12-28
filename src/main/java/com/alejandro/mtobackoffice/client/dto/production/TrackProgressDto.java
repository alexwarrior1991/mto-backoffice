package com.alejandro.mtobackoffice.client.dto.production;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * La tira de una via: sus actividades (las filas), sus elementos en el orden fisico con el estado de cada
 * actividad (una que no le aplica no esta en el mapa) y sus cantones con los metros de cada una.
 */
public record TrackProgressDto(Long trackId, Long executionPackageId, BigDecimal ratio, List<Activity> activities, List<Element> elements,
                               List<WireRun> wireRuns) {

    public TrackProgressDto {
        activities = activities == null ? List.of() : List.copyOf(activities);
        elements = elements == null ? List.of() : List.copyOf(elements);
        wireRuns = wireRuns == null ? List.of() : List.copyOf(wireRuns);
    }

    public record Activity(String code, String name, WorkScope scope, WorkUnit unit, BigDecimal total, BigDecimal done, BigDecimal ratio) {
    }

    /** Un parte que aparece en alguna celda de la via. */
    public record ReportRef(UUID id, String code, LocalDate date) {
    }

    /** Los partes de las celdas de la via, cada uno una vez y el mas reciente primero: lo que se ofrece como enlace bajo las tiras. */
    public List<ReportRef> reports() {
        Map<UUID, ReportRef> found = new java.util.LinkedHashMap<>();
        for (Element element : elements) {
            for (Cell cell : element.cells().values()) {
                if (cell != null && cell.reportId() != null) {
                    found.putIfAbsent(cell.reportId(), new ReportRef(cell.reportId(), cell.reportCode(), cell.reportDate()));
                }
            }
        }
        return found.values().stream()
                .sorted(java.util.Comparator.comparing(ReportRef::date, java.util.Comparator.nullsLast(java.util.Comparator.reverseOrder()))
                        .thenComparing(ReportRef::code, java.util.Comparator.nullsLast(java.util.Comparator.reverseOrder())))
                .toList();
    }

    /** Lo que hay registrado en una celda; pendiente, sin parte. La puesta a mano esta hecha, sin parte y con su {@code markingId}. */
    public record Cell(CellState state, UUID reportId, String reportCode, LocalDate reportDate, UUID markingId) {

        /** Una que no se puso a mano. */
        public Cell(CellState state, UUID reportId, String reportCode, LocalDate reportDate) {
            this(state, reportId, reportCode, reportDate, null);
        }
    }

    /** {@code parentSourceId}, el {@code sourceEntityId} del poste del que cuelga una mensula o un seccionador. */
    public record Element(UUID id, WorkElementType type, String code, BigDecimal kp, Integer orderInTrack, Long parentSourceId, Long sourceEntityId,
                          Boolean enabled, Map<String, Cell> cells) {

        public Element {
            cells = cells == null ? Map.of() : Map.copyOf(cells);
        }

        public Element(UUID id, WorkElementType type, String code, BigDecimal kp, Integer orderInTrack, Boolean enabled, Map<String, Cell> cells) {
            this(id, type, code, kp, orderInTrack, null, null, enabled, cells);
        }

        public boolean isEnabled() {
            return !Boolean.FALSE.equals(enabled);
        }
    }

    /** {@code manual}: de los que cuentan ({@code done}), los que se pusieron a mano. */
    public record Metres(BigDecimal done, BigDecimal draft, BigDecimal manual) {

        public Metres(BigDecimal done, BigDecimal draft) {
            this(done, draft, null);
        }
    }

    public record WireRun(UUID id, String code, BigDecimal startKp, BigDecimal endKp, BigDecimal lengthM, Boolean enabled, Map<String, Metres> metres,
                          WireSystem system) {

        public WireRun {
            metres = metres == null ? Map.of() : Map.copyOf(metres);
        }

        public WireRun(UUID id, String code, BigDecimal startKp, BigDecimal endKp, BigDecimal lengthM, Boolean enabled, Map<String, Metres> metres) {
            this(id, code, startKp, endKp, lengthM, enabled, metres, null);
        }

        public boolean isEnabled() {
            return !Boolean.FALSE.equals(enabled);
        }
    }

    /** Los elementos de un tipo, en el orden del servicio. */
    public List<Element> elementsOf(WorkElementType type) {
        return elements.stream().filter(element -> element.type() == type).toList();
    }

    /** Las actividades que se miden sobre ese tipo de elemento. */
    public List<Activity> activitiesOn(WorkElementType type) {
        return activities.stream().filter(activity -> activity.scope() != null && activity.scope().name().equals(type.name())).toList();
    }

    /** Las que se miden en metros sobre los cantones. */
    public List<Activity> wireRunActivities() {
        return activities.stream().filter(activity -> activity.scope() == WorkScope.WIRE_RUN).toList();
    }
}
