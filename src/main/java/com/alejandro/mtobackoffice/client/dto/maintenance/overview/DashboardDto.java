package com.alejandro.mtobackoffice.client.dto.maintenance.overview;

import com.alejandro.mtobackoffice.client.dto.maintenance.CatenaryAssetType;
import com.alejandro.mtobackoffice.client.dto.maintenance.DefectSeverity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.UUID;

/**
 * El panel de mantenimiento, ya contado por el servicio: como va la revision de un periodo, de todo, de un paquete o de una
 * via, y que pasa con sus defectos.
 *
 * @param byPackage  el avance de cada paquete
 * @param byTrack    el avance de cada via
 * @param openTracks las vias con defectos abiertos, la que mas tiene primero
 */
public record DashboardDto(LocalDate from, LocalDate to, Progress progress, List<GroupProgress> byPackage, List<GroupProgress> byTrack,
                           List<TypeProgress> byType, DefectFigures defects, List<SeverityFigures> bySeverity, List<MonthFigures> byMonth,
                           List<AgeFigures> byAge, List<TrackDefects> openTracks) {

    public DashboardDto {
        byPackage = orEmpty(byPackage);
        byTrack = orEmpty(byTrack);
        byType = orEmpty(byType);
        bySeverity = orEmpty(bySeverity);
        byMonth = orEmpty(byMonth);
        byAge = orEmpty(byAge);
        openTracks = orEmpty(openTracks);
    }

    /** Los criticos que siguen abiertos. */
    public long openCriticals() {
        return bySeverity.stream().filter(row -> row.severity() == DefectSeverity.CRITICAL).mapToLong(SeverityFigures::open).sum();
    }

    /** Como va la revision. {@code ratio}, la parte revisada; nula si no hay nada que revisar. */
    public record Progress(long total, long checked, long inProgress, long pending, BigDecimal ratio, BigDecimal coveredKm, BigDecimal totalKm) {
    }

    /** El avance de un paquete ({@code trackId} nulo) o de una via; sin nombre guardado, su id. */
    public record GroupProgress(Long executionPackageId, String executionPackageName, Long trackId, String trackName, Progress progress) {
    }

    public record TypeProgress(CatenaryAssetType assetType, Progress progress) {
    }

    /** Los defectos del periodo: lo que habia y lo detectado es lo resuelto y lo que queda abierto. */
    public record DefectFigures(long openAtStart, long detected, long resolved, long open, long beingRepaired, BigDecimal resolvedRatio,
                                BigDecimal averageResolutionDays, BigDecimal averageCriticalResolutionDays, OldestDefect oldestCritical) {
    }

    /** El critico que mas tiempo lleva abierto. */
    public record OldestDefect(UUID id, String code, long days) {
    }

    public record SeverityFigures(DefectSeverity severity, long detected, long resolved, long open) {
    }

    public record MonthFigures(YearMonth month, long detected, long resolved) {
    }

    public record AgeFigures(DefectAge age, long open) {
    }

    public record TrackDefects(Long executionPackageId, String executionPackageName, Long trackId, String trackName, long open, long low,
                               long medium, long high, long critical) {

        /** Los abiertos de una gravedad. */
        public long open(DefectSeverity severity) {
            return switch (severity) {
                case CRITICAL -> critical;
                case HIGH -> high;
                case MEDIUM -> medium;
                case LOW -> low;
                case UNKNOWN -> 0;
            };
        }
    }

    private static <T> List<T> orEmpty(List<T> rows) {
        return rows == null ? List.of() : List.copyOf(rows);
    }
}
