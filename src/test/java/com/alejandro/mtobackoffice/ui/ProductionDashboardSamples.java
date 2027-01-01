package com.alejandro.mtobackoffice.ui;

import com.alejandro.mtobackoffice.client.dto.production.ActivitySituation;
import com.alejandro.mtobackoffice.client.dto.production.ProductionDashboardDto;
import com.alejandro.mtobackoffice.client.dto.production.ProductionDashboardDto.ActivityProgress;
import com.alejandro.mtobackoffice.client.dto.production.ProductionDashboardDto.CurvePoint;
import com.alejandro.mtobackoffice.client.dto.production.ProductionDashboardDto.MonthlyWork;
import com.alejandro.mtobackoffice.client.dto.production.ProductionDashboardDto.Pace;
import com.alejandro.mtobackoffice.client.dto.production.ProductionDashboardDto.PlaceProgress;
import com.alejandro.mtobackoffice.client.dto.production.ProductionDashboardDto.Progress;
import com.alejandro.mtobackoffice.client.dto.production.ProductionDashboardDto.ReportFigures;
import com.alejandro.mtobackoffice.client.dto.production.ProductionDashboardDto.SituationCount;
import com.alejandro.mtobackoffice.client.dto.production.ProductionDashboardDto.StageProgress;
import com.alejandro.mtobackoffice.client.dto.production.ProductionDashboardDto.TeamWork;
import com.alejandro.mtobackoffice.client.dto.production.ProgressStatus;
import com.alejandro.mtobackoffice.client.dto.production.WorkStage;
import com.alejandro.mtobackoffice.client.dto.production.WorkUnit;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.UUID;
import java.util.stream.IntStream;

/** El panel de la obra como lo calcula mto-production: los mismos datos que en los tests de mto-frontend. */
final class ProductionDashboardSamples {

    static final LocalDate FROM = LocalDate.of(2026, 10, 1);
    static final LocalDate TO = LocalDate.of(2027, 1, 31);
    private static final LocalDate AS_OF = LocalDate.of(2026, 12, 30);

    private ProductionDashboardSamples() {
    }

    /** Dos paquetes y dos vias, con una fase que esta aplicacion no conoce y una actividad sin fechas en Planificacion. */
    static ProductionDashboardDto dashboard() {
        return of(null, null, null, null);
    }

    /** El mismo, de un paquete o de una via. */
    static ProductionDashboardDto of(Long packageId, String packageName, Long trackId, String trackName) {
        return new ProductionDashboardDto(FROM, TO, AS_OF, packageId, packageName, trackId, trackName, progress("0.3913", "0.4726"),
                new Pace(new BigDecimal("0.0622"), 90, LocalDate.of(2027, 10, 20)), TO, curve(),
                List.of(new StageProgress(WorkStage.FOUNDATION, progress("0.98", "1")), new StageProgress(WorkStage.POLE, progress("0.37", "0.62")),
                        new StageProgress(WorkStage.UNKNOWN, progress("0", null))),
                List.of(new PlaceProgress(4L, "EP 4", null, null, progress("0.45", "0.5")), new PlaceProgress(5L, "EP 5", null, null, progress("0.12", "0.38"))),
                List.of(new PlaceProgress(4L, "EP 4", 7L, "VIA 1", progress("0.45", "0.5")), new PlaceProgress(5L, "EP 5", 8L, "VIA 2", progress("0.12", "0.38")),
                        new PlaceProgress(5L, "EP 5", null, null, progress("0.05", null))),
                activities(), List.of(new SituationCount(ActivitySituation.FINISHED, 1), new SituationCount(ActivitySituation.AHEAD, 0),
                        new SituationCount(ActivitySituation.ON_TRACK, 0), new SituationCount(ActivitySituation.BEHIND, 3),
                        new SituationCount(ActivitySituation.NOT_DUE, 0), new SituationCount(ActivitySituation.UNPLANNED, 1),
                        new SituationCount(ActivitySituation.UNKNOWN, 1)),
                new ReportFigures(167, 4, 6, 157, new BigDecimal("6980.50")),
                List.of(new TeamWork(new UUID(0, 1), "EC-01", "Cimentaciones Norte", 61, new BigDecimal("2840.00")),
                        new TeamWork(new UUID(0, 2), "EC-02", "Izado", 1, new BigDecimal("310.25"))));
    }

    /** El de un paquete con elementos, pero sin nada hecho, sin fechas y sin partes. */
    static ProductionDashboardDto untouched() {
        Progress nothing = progress("0", null);
        return new ProductionDashboardDto(AS_OF, AS_OF, AS_OF, null, null, null, null, nothing, null, null,
                List.of(new CurvePoint(AS_OF.minusDays(1), BigDecimal.ZERO, null), new CurvePoint(AS_OF, BigDecimal.ZERO, null)),
                List.of(new StageProgress(WorkStage.POLE, nothing)), List.of(new PlaceProgress(4L, "EP 4", null, null, nothing)), List.of(),
                List.of(activity("Izado de poste", WorkUnit.UNIT, "0", "0", null, ActivitySituation.UNPLANNED, "0", "0", "0")),
                List.of(new SituationCount(ActivitySituation.UNPLANNED, 1)), new ReportFigures(0, 0, 0, 0, BigDecimal.ZERO), List.of());
    }

    /** El de un paquete al que todavia no le ha llegado nada. */
    static ProductionDashboardDto empty() {
        Progress nothing = new Progress(null, null, null, null);
        return new ProductionDashboardDto(AS_OF, AS_OF, AS_OF, null, null, null, null, nothing, null, null, null, null, null, null, null, null,
                new ReportFigures(0, 0, 0, 0, BigDecimal.ZERO), null);
    }

    private static List<CurvePoint> curve() {
        return List.of(point("2026-09-30", "0.1", "0.12"), point("2026-10-31", "0.2", "0.24"), point("2026-11-30", "0.3", "0.36"),
                point("2026-12-30", "0.3913", "0.4726"), point("2026-12-31", null, "0.48"), point("2027-01-31", null, "1"));
    }

    private static CurvePoint point(String day, String ratio, String planned) {
        return new CurvePoint(LocalDate.parse(day), ratio == null ? null : new BigDecimal(ratio), new BigDecimal(planned));
    }

    private static List<ActivityProgress> activities() {
        return List.of(activity("Replanteo", WorkUnit.UNIT, "0", "1", "1", ActivitySituation.FINISHED, "200", "20", "0"),
                activity("Hormigonado de macizo", WorkUnit.UNIT, "0", "0.95", "1", ActivitySituation.BEHIND, "30", "20", "10"),
                activity("Izado de poste", WorkUnit.UNIT, "240", "0.5597", "0.78", ActivitySituation.BEHIND, "12", "60", "35"),
                activity("Portico", WorkUnit.UNIT, "0", "0", "0.9", ActivitySituation.BEHIND, "0", "0", "0"),
                activity("Tendido de hilo de contacto", WorkUnit.METRE, "0", "0.1", null, ActivitySituation.UNPLANNED, "0", "0", "3621.05"),
                activity("Entrega", WorkUnit.UNIT, "0", "0", "0", ActivitySituation.UNKNOWN, "0", "0", "0"));
    }

    private static ActivityProgress activity(String name, WorkUnit unit, String undated, String ratio, String planned, ActivitySituation situation, String... done) {
        List<MonthlyWork> months = IntStream.range(0, done.length).mapToObj(index -> new MonthlyWork(YearMonth.of(2026, 10 + index), new BigDecimal(done[index]),
                planned == null ? null : new BigDecimal("40"))).toList();
        return new ActivityProgress(name.toUpperCase(), name, WorkStage.POLE, unit, new BigDecimal(undated), progress(ratio, planned), situation, months);
    }

    private static Progress progress(String ratio, String planned) {
        BigDecimal actual = new BigDecimal(ratio);
        if (planned == null) {
            return new Progress(actual, null, null, null);
        }
        BigDecimal gap = actual.subtract(new BigDecimal(planned));
        BigDecimal margin = new BigDecimal("0.02");
        ProgressStatus status = gap.abs().compareTo(margin) <= 0 ? ProgressStatus.ON_TRACK : gap.signum() > 0 ? ProgressStatus.AHEAD : ProgressStatus.BEHIND;
        return new Progress(actual, new BigDecimal(planned), gap, status);
    }
}
