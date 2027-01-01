package com.alejandro.mtobackoffice.client.dto.production;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.UUID;
import java.util.function.UnaryOperator;

/**
 * El panel de la obra, ya calculado por el servicio: como va, de toda ella, de un paquete o de una via. Un nombre que el servicio
 * no sabe es nulo.
 *
 * @param asOf       hasta que dia se cuenta lo hecho: el ultimo del periodo, u hoy si acaba despues
 * @param pace       lo que avanza ultimamente; nulo sin ningun parte
 * @param plannedEnd cuando acaba lo planificado; nulo sin nada planificado
 * @param curve      el avance acumulado, del primer dia al ultimo
 */
public record ProductionDashboardDto(LocalDate from, LocalDate to, LocalDate asOf, Long executionPackageId, String executionPackageName, Long trackId,
                                     String trackName, Progress progress, Pace pace, LocalDate plannedEnd, List<CurvePoint> curve, List<StageProgress> byStage,
                                     List<PlaceProgress> byPackage, List<PlaceProgress> byTrack, List<ActivityProgress> activities,
                                     List<SituationCount> situations, ReportFigures reports, List<TeamWork> teams) {

    public ProductionDashboardDto {
        curve = orEmpty(curve);
        byStage = orEmpty(byStage);
        byPackage = orEmpty(byPackage);
        byTrack = orEmpty(byTrack);
        activities = orEmpty(activities);
        situations = orEmpty(situations);
        teams = orEmpty(teams);
    }

    /** El mismo panel con los nombres de su paquete, de su via y de sus filas. */
    public ProductionDashboardDto named(String packageName, String nameOfTrack, UnaryOperator<PlaceProgress> naming) {
        return new ProductionDashboardDto(from, to, asOf, executionPackageId, packageName, trackId, nameOfTrack, progress, pace, plannedEnd, curve, byStage,
                byPackage.stream().map(naming).toList(), byTrack.stream().map(naming).toList(), activities, situations, reports, teams);
    }

    /**
     * El avance, de 0 a 1.
     *
     * @param ratio        nulo si no hay nada que hacer
     * @param plannedRatio lo que deberia llevar; nulo sin nada planificado
     * @param gap          lo que va por delante o por detras de lo previsto
     */
    public record Progress(BigDecimal ratio, BigDecimal plannedRatio, BigDecimal gap, ProgressStatus status) {

        public boolean isPlanned() {
            return plannedRatio != null;
        }

        public boolean isFinished() {
            return ratio != null && ratio.compareTo(BigDecimal.ONE) >= 0;
        }
    }

    /** @param expectedEnd cuando acabaria a ese ritmo; nulo si asi no acaba */
    public record Pace(BigDecimal ratioPerMonth, int days, LocalDate expectedEnd) {
    }

    /** @param ratio nulo en los dias que no han llegado */
    public record CurvePoint(LocalDate date, BigDecimal ratio, BigDecimal plannedRatio) {
    }

    public record StageProgress(WorkStage stage, Progress progress) {
    }

    /** El avance de un paquete ({@code trackId} nulo) o de una via. */
    public record PlaceProgress(Long executionPackageId, String executionPackageName, Long trackId, String trackName, Progress progress) {

        public PlaceProgress named(String packageName, String nameOfTrack) {
            return new PlaceProgress(executionPackageId, packageName, trackId, nameOfTrack, progress);
        }
    }

    /**
     * Una actividad.
     *
     * @param undated lo marcado a mano, que no dice que dia se hizo: cuenta en el avance y no sale en ningun mes
     */
    public record ActivityProgress(String code, String name, WorkStage stage, WorkUnit unit, BigDecimal undated, Progress progress,
                                   ActivitySituation situation, List<MonthlyWork> months) {

        public ActivityProgress {
            months = orEmpty(months);
        }

        /** Si algo de lo hecho en el periodo dice que dia se hizo. */
        public boolean isDated() {
            return months.stream().anyMatch(month -> month.done() != null && month.done().signum() > 0);
        }
    }

    /** Lo hecho en un mes, en la unidad de su actividad; {@code planned}, nulo si no esta planificada. */
    public record MonthlyWork(YearMonth month, BigDecimal done, BigDecimal planned) {
    }

    public record SituationCount(ActivitySituation situation, long activities) {
    }

    public record ReportFigures(long total, long draft, long submitted, long approved, BigDecimal personHours) {
    }

    public record TeamWork(UUID teamId, String code, String name, long reports, BigDecimal personHours) {

        public String label() {
            return name == null ? code : code + " · " + name;
        }
    }

    private static <T> List<T> orEmpty(List<T> rows) {
        return rows == null ? List.of() : List.copyOf(rows);
    }
}
