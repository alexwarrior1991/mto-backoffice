package com.alejandro.mtobackoffice.client.dto.production;

import java.math.BigDecimal;
import java.util.List;

/**
 * Como esta cada actividad en unas vias para marcarla a mano: solo las que tienen algo que hacer en ellas. Las vias sin
 * cantones van aparte, porque sin ellos no hay sobre que medir el tendido.
 */
public record MarkingStatusDto(Long executionPackageId, List<Long> trackIds, List<Activity> activities, List<Long> tracksWithoutWireRuns) {

    public MarkingStatusDto {
        trackIds = trackIds == null ? List.of() : List.copyOf(trackIds);
        activities = activities == null ? List.of() : List.copyOf(activities);
        tracksWithoutWireRuns = tracksWithoutWireRuns == null ? List.of() : List.copyOf(tracksWithoutWireRuns);
    }

    /** {@code draft}, lo que hay en partes en borrador, que no se toca; {@code manual}, de lo hecho, lo puesto a mano. */
    public record Activity(String code, String name, WorkStage stage, WorkScope scope, WorkUnit unit, BigDecimal total, BigDecimal done,
                           BigDecimal draft, BigDecimal manual, BigDecimal pending, BigDecimal ratio) {

        public boolean isPending() {
            return pending != null && pending.signum() > 0;
        }
    }
}
