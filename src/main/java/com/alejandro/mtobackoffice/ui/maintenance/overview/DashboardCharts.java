package com.alejandro.mtobackoffice.ui.maintenance.overview;

import com.alejandro.mtobackoffice.client.dto.maintenance.overview.DashboardDto;
import com.alejandro.mtobackoffice.client.dto.maintenance.overview.DashboardDto.DefectFigures;
import com.alejandro.mtobackoffice.client.dto.maintenance.overview.DashboardDto.GroupProgress;
import com.alejandro.mtobackoffice.client.dto.maintenance.overview.DashboardDto.OldestDefect;
import com.alejandro.mtobackoffice.client.dto.maintenance.overview.DashboardDto.Progress;
import com.alejandro.mtobackoffice.client.dto.maintenance.overview.DashboardDto.TrackDefects;
import com.alejandro.mtobackoffice.ui.maintenance.DefectDetailView;
import com.alejandro.mtobackoffice.ui.maintenance.overview.chart.BarList;
import com.alejandro.mtobackoffice.ui.maintenance.overview.chart.BarList.Pick;
import com.alejandro.mtobackoffice.ui.maintenance.overview.chart.BarList.Row;
import com.alejandro.mtobackoffice.ui.maintenance.overview.chart.ChartCard;
import com.alejandro.mtobackoffice.ui.maintenance.overview.chart.ChartCard.Width;
import com.alejandro.mtobackoffice.ui.maintenance.overview.chart.ChartLegend;
import com.alejandro.mtobackoffice.ui.maintenance.overview.chart.ColumnChart;
import com.alejandro.mtobackoffice.ui.maintenance.overview.chart.DonutChart;
import com.alejandro.mtobackoffice.ui.maintenance.overview.chart.Series;
import com.alejandro.mtobackoffice.ui.maintenance.overview.chart.StatTile;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.Text;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.router.RouterLink;

import java.math.BigDecimal;
import java.util.List;

/**
 * Lo que ensena el panel de mantenimiento: seis cifras y sus graficas. Todas son de {@code GET /reports/dashboard}; aqui no se
 * suma nada. Cada grafica lleva a lo suyo ({@link Destinations}).
 */
class DashboardCharts extends Div {

    /** Las vias que caben en «Vias con mas defectos abiertos»: las primeras, que son las peores. */
    private static final int WORST_TRACKS = 10;

    /** A donde llevan las graficas. */
    interface Destinations {

        /** El panel de un paquete, por vias. */
        void tracksOf(Long packageId);

        /** El mapa de un paquete o de una via. */
        void map(Long packageId, Long trackId);
    }

    private final DashboardDto dashboard;
    private final Destinations destinations;

    DashboardCharts(DashboardDto dashboard, boolean everything, Destinations destinations) {
        this.dashboard = dashboard;
        this.destinations = destinations;
        addClassName("mto-ov-page");
        Div charts = new Div(everything ? progressByPackage() : progressByTrack(), progressByType(), defectsByMonth(), openBySeverity(), worstTracks(),
                solvedBySeverity(), openByAge());
        charts.addClassName("mto-ov-grid");
        add(tiles(), charts);
    }

    private Component tiles() {
        Progress progress = dashboard.progress();
        DefectFigures defects = dashboard.defects();
        Div tiles = new Div(
                new StatTile("Avance", OverviewTexts.percent(progress.ratio()),
                        new Text(progress.checked() + " de " + OverviewTexts.count(progress.total(), "activo", "activos"))).withMeter(progress.ratio()),
                new StatTile("Km revisados", OverviewTexts.decimal(progress.coveredKm()), new Text("de " + OverviewTexts.decimal(progress.totalKm()) + " km"))
                        .withUnit("km"),
                new StatTile("Defectos abiertos", String.valueOf(defects.open()),
                        new Text(defects.openAtStart() + " al empezar · " + defects.beingRepaired() + " en reparacion")),
                new StatTile("Criticos abiertos", String.valueOf(dashboard.openCriticals()), oldest(defects.oldestCritical()))
                        .alertingIf(dashboard.openCriticals() > 0),
                new StatTile("Defectos resueltos", OverviewTexts.percent(defects.resolvedRatio()),
                        new Text(defects.resolved() + " de " + (defects.resolved() + defects.open()) + " en el periodo")).withMeter(defects.resolvedRatio()),
                timeToResolve(defects));
        tiles.addClassName("mto-ov-tiles");
        return tiles;
    }

    private static StatTile timeToResolve(DefectFigures defects) {
        BigDecimal days = defects.averageResolutionDays();
        StatTile tile = new StatTile("Tiempo en resolver", OverviewTexts.decimal(days),
                new Text("Criticos: " + OverviewTexts.days(defects.averageCriticalResolutionDays())));
        return days == null ? tile : tile.withUnit(OverviewTexts.daysUnit(days));
    }

    /** El critico que mas tiempo lleva, con su enlace. */
    private static Component[] oldest(OldestDefect defect) {
        if (defect == null) {
            return new Component[]{new Text("Ninguno")};
        }
        RouterLink link = new RouterLink(defect.code(), DefectDetailView.class, DefectDetailView.parametersOf(defect.id()));
        return new Component[]{new Text("El mas antiguo, "), link, new Text(": " + OverviewTexts.days(defect.days()))};
    }

    private Component progressByPackage() {
        return progressCard("Avance por paquete", "Pulsa un paquete para ver sus vias", dashboard.byPackage().stream()
                .map(group -> row(group, OverviewTexts.packageName(group.executionPackageId(), group.executionPackageName()),
                        group.executionPackageId() == null ? null
                                : new Pick("Ver las vias de", () -> destinations.tracksOf(group.executionPackageId())))).toList());
    }

    private Component progressByTrack() {
        return progressCard("Avance por via", "Pulsa una via para verla en el mapa", dashboard.byTrack().stream()
                .map(group -> row(group, OverviewTexts.trackName(group.trackId(), group.trackName()), toMap(group.executionPackageId(), group.trackId()))).toList());
    }

    private static Component progressCard(String title, String hint, List<Row> rows) {
        ChartCard card = new ChartCard(title, hint, Width.WIDE).with(new ChartLegend(OverviewSeries.STATES));
        return card.with(rows.isEmpty() ? nothing("No hay nada que revisar aqui") : new BarList(title, "8rem", rows));
    }

    private static Row row(GroupProgress group, String name, Pick pick) {
        return new Row(name, OverviewTexts.percent(group.progress().ratio()), OverviewSeries.of(group.progress()), pick);
    }

    private Component progressByType() {
        List<Row> rows = dashboard.byType().stream().map(type -> new Row(type.assetType().label(), OverviewTexts.percent(type.progress().ratio()),
                OverviewSeries.of(type.progress()))).toList();
        return new ChartCard("Avance por tipo de activo", null, Width.NARROW).with(
                new DonutChart("Activos por estado", OverviewTexts.percent(dashboard.progress().ratio()), "revisado", OverviewSeries.of(dashboard.progress())),
                new BarList("Avance por tipo de activo", "10rem", rows));
    }

    private Component defectsByMonth() {
        boolean manyYears = dashboard.byMonth().stream().map(month -> month.month().getYear()).distinct().count() > 1;
        List<ColumnChart.Group> months = dashboard.byMonth().stream().map(month -> new ColumnChart.Group(OverviewTexts.month(month.month(), manyYears),
                List.of(OverviewSeries.DETECTED.of(month.detected()), OverviewSeries.RESOLVED.of(month.resolved())))).toList();
        return new ChartCard("Defectos detectados y resueltos por mes", null, Width.WIDE).with(
                new ChartLegend(List.of(OverviewSeries.DETECTED, OverviewSeries.RESOLVED)), new ColumnChart("Defectos por mes", months));
    }

    private Component openBySeverity() {
        long open = dashboard.defects().open();
        return new ChartCard("Defectos abiertos por gravedad", null, Width.NARROW).with(
                new DonutChart("Defectos abiertos por gravedad", String.valueOf(open), open == 1 ? "abierto" : "abiertos",
                        dashboard.bySeverity().stream().map(row -> OverviewSeries.of(row.severity()).of(row.open())).toList()));
    }

    private Component worstTracks() {
        List<Row> rows = dashboard.openTracks().stream().limit(WORST_TRACKS).map(this::row).toList();
        return new ChartCard("Vias con mas defectos abiertos", "Pulsa una para verla en el mapa", Width.THIRD).with(new ChartLegend(OverviewSeries.SEVERITIES),
                rows.isEmpty() ? nothing("No queda ningun defecto abierto") : new BarList("Vias con mas defectos abiertos", "9rem", rows));
    }

    private Row row(TrackDefects track) {
        return new Row(OverviewTexts.trackOfPackage(track.executionPackageId(), track.executionPackageName(), track.trackId(), track.trackName()),
                String.valueOf(track.open()), MapFilters.SEVERITIES.stream().map(severity -> OverviewSeries.of(severity).of(track.open(severity))).toList(),
                toMap(track.executionPackageId(), track.trackId()));
    }

    private Component solvedBySeverity() {
        List<Row> rows = dashboard.bySeverity().stream().map(row -> new Row(row.severity().label(), row.resolved() + "/" + (row.resolved() + row.open()),
                List.of(OverviewSeries.RESOLVED.of(row.resolved()), OverviewSeries.OPEN.of(row.open())))).toList();
        return new ChartCard("Abiertos y resueltos por gravedad", null, Width.THIRD).with(
                new ChartLegend(List.of(OverviewSeries.RESOLVED, OverviewSeries.OPEN)), new BarList("Abiertos y resueltos por gravedad", "4.5rem", rows));
    }

    private Component openByAge() {
        List<Row> rows = dashboard.byAge().stream().map(row -> new Row(row.age().label(), String.valueOf(row.open()),
                List.of(new Series("Abiertos", OverviewColors.of(row.age())).of(row.open())))).toList();
        return new ChartCard("Antiguedad de los abiertos", null, Width.THIRD).with(new BarList("Antiguedad de los abiertos", "8rem", rows));
    }

    private Pick toMap(Long packageId, Long trackId) {
        return new Pick("Ver en el mapa", () -> destinations.map(packageId, trackId));
    }

    private static Component nothing(String text) {
        Paragraph paragraph = new Paragraph(text);
        paragraph.addClassName("mto-ov-hint");
        return paragraph;
    }
}
