package com.alejandro.mtobackoffice.ui.maintenance.overview;

import com.alejandro.mtobackoffice.client.dto.maintenance.DefectSeverity;
import com.alejandro.mtobackoffice.client.dto.maintenance.overview.CheckState;
import com.alejandro.mtobackoffice.client.dto.maintenance.overview.DashboardDto.Progress;
import com.alejandro.mtobackoffice.ui.maintenance.overview.chart.Series;
import com.alejandro.mtobackoffice.ui.maintenance.overview.chart.Series.Slice;

import java.util.List;

/** Las partes de las graficas de mantenimiento, con su nombre y su color, en el orden en que se leen. */
final class OverviewSeries {

    static final Series DETECTED = new Series("Detectados", OverviewColors.DETECTED);
    static final Series RESOLVED = new Series("Resueltos", OverviewColors.RESOLVED);
    static final Series OPEN = new Series("Abiertos", OverviewColors.DETECTED);

    static final List<Series> STATES = CheckState.selectable().stream().map(OverviewSeries::of).toList();
    static final List<Series> SEVERITIES = MapFilters.SEVERITIES.stream().map(OverviewSeries::of).toList();

    private OverviewSeries() {
    }

    static Series of(CheckState state) {
        return new Series(state.label(), OverviewColors.of(state));
    }

    static Series of(DefectSeverity severity) {
        return new Series(severity.label(), OverviewColors.of(severity));
    }

    /** Lo revisado, lo que esta en curso y lo pendiente. */
    static List<Slice> of(Progress progress) {
        return List.of(of(CheckState.CHECKED).of(progress.checked()), of(CheckState.IN_PROGRESS).of(progress.inProgress()),
                of(CheckState.PENDING).of(progress.pending()));
    }
}
