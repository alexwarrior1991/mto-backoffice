package com.alejandro.mtobackoffice.ui.production.dashboard;

import com.alejandro.mtobackoffice.client.dto.production.ActivitySituation;
import com.alejandro.mtobackoffice.client.dto.production.ProductionDashboardDto;
import com.alejandro.mtobackoffice.client.dto.production.ProductionDashboardDto.ActivityProgress;
import com.alejandro.mtobackoffice.client.dto.production.ProductionDashboardDto.PlaceProgress;
import com.alejandro.mtobackoffice.client.dto.production.ProductionDashboardDto.Progress;
import com.alejandro.mtobackoffice.client.dto.production.ProductionDashboardDto.ReportFigures;
import com.alejandro.mtobackoffice.client.dto.production.ReportStatus;
import com.alejandro.mtobackoffice.ui.dashboard.DashboardTexts;
import com.alejandro.mtobackoffice.ui.dashboard.PlaceNames;
import com.alejandro.mtobackoffice.ui.dashboard.chart.BarList;
import com.alejandro.mtobackoffice.ui.dashboard.chart.ChartCard;
import com.alejandro.mtobackoffice.ui.dashboard.chart.ChartCard.Width;
import com.alejandro.mtobackoffice.ui.dashboard.chart.ChartLegend;
import com.alejandro.mtobackoffice.ui.dashboard.chart.ChartLegend.Shape;
import com.alejandro.mtobackoffice.ui.dashboard.chart.CurveChart;
import com.alejandro.mtobackoffice.ui.dashboard.chart.DonutChart;
import com.alejandro.mtobackoffice.ui.dashboard.chart.Hint;
import com.alejandro.mtobackoffice.ui.dashboard.chart.Pick;
import com.alejandro.mtobackoffice.ui.dashboard.chart.ScaledBarList;
import com.alejandro.mtobackoffice.ui.dashboard.chart.ScaledBarList.Row;
import com.alejandro.mtobackoffice.ui.dashboard.chart.Series;
import com.alejandro.mtobackoffice.ui.dashboard.chart.Series.Slice;
import com.alejandro.mtobackoffice.ui.production.TargetsView;
import com.alejandro.mtobackoffice.ui.support.Formats;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.Text;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.router.RouterLink;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;

/** Las graficas del panel de la obra, cada una en su tarjeta. Aqui no se suma ni se promedia nada, y cada una lleva a lo suyo. */
class DashboardCards extends Div {

    /** Las actividades que caben en «Actividades mas atrasadas»: las primeras, que son las peores. */
    private static final int WORST_ACTIVITIES = 8;

    private static final Map<Series, ReportStatus> STATUS_OF = Map.of(DashboardSeries.APPROVED, ReportStatus.APPROVED,
            DashboardSeries.SUBMITTED, ReportStatus.SUBMITTED, DashboardSeries.DRAFT, ReportStatus.DRAFT);

    /** A donde llevan las graficas. */
    interface Destinations {

        /** El panel de un paquete, por vias. */
        void tracksOf(Long packageId);

        /** El mapa de la obra de una via. */
        void map(Long packageId, Long trackId);

        /** Los rendimientos de los equipos en lo que se mira. */
        void performance();
    }

    private final ProductionDashboardDto dashboard;
    private final Destinations destinations;

    DashboardCards(ProductionDashboardDto dashboard, ReportLinks reports, Destinations destinations) {
        this.dashboard = dashboard;
        this.destinations = destinations;
        addClassName("mto-ov-grid");
        boolean everything = dashboard.executionPackageId() == null && dashboard.trackId() == null;
        add(curve(), byStage(), everything ? byPackage() : byTrack(), situations(), new DoneByMonthCard(dashboard.activities()),
                reports(dashboard.reports(), reports), furthestBehind(), teams());
    }

    private Component curve() {
        List<CurveChart.Point> points = dashboard.curve().stream().map(point -> new CurveChart.Point(point.date(), point.ratio(), point.plannedRatio())).toList();
        return new ChartCard("Avance acumulado: real y previsto", null, Width.WIDE)
                .withHint(new Text("Lo previsto sale de "), new RouterLink("Planificacion", TargetsView.class)).with(
                new ChartLegend().add(DashboardSeries.ACTUAL_LINE, Shape.LINE).add(DashboardSeries.PLANNED_LINE, Shape.DASHED),
                new CurveChart("Avance acumulado", points, dashboard.asOf(), DashboardSeries.ACTUAL_LINE, DashboardSeries.PLANNED_LINE));
    }

    private Component byStage() {
        String hint = dashboard.progress().isPlanned() ? "La marca es lo que deberia llevar a " + Formats.date(dashboard.asOf()) : null;
        List<Row> rows = dashboard.byStage().stream().map(stage -> row(stage.stage().label(), stage.progress(), null)).toList();
        return new ChartCard("Avance por fase", hint, Width.NARROW).with(progressLegend(), new ScaledBarList("Avance por fase", "6.5rem", rows));
    }

    private Component byPackage() {
        return places("Avance por paquete", "Pulsa un paquete para ver sus vias", dashboard.byPackage().stream()
                .map(place -> row(PlaceNames.packageText(place.executionPackageId(), place.executionPackageName()), place.progress(), toTracks(place))).toList());
    }

    private Component byTrack() {
        return places("Avance por via", "Pulsa una via para verla en el mapa de la obra", dashboard.byTrack().stream()
                .map(place -> row(PlaceNames.trackText(place.trackId(), place.trackName()), place.progress(), toMap(place))).toList());
    }

    private static Component places(String title, String hint, List<Row> rows) {
        return new ChartCard(title, hint, Width.WIDE).with(progressLegend(), new ScaledBarList(title, "11rem", rows));
    }

    private Pick toTracks(PlaceProgress place) {
        return place.executionPackageId() == null ? null : new Pick("Ver las vias de", () -> destinations.tracksOf(place.executionPackageId()));
    }

    /** Lo que no es de ninguna via no tiene mapa. */
    private Pick toMap(PlaceProgress place) {
        return place.trackId() == null ? null : new Pick("Ver en el mapa", () -> destinations.map(place.executionPackageId(), place.trackId()));
    }

    private static ChartLegend progressLegend() {
        return new ChartLegend(List.of(DashboardSeries.DONE, DashboardSeries.PENDING)).add(DashboardSeries.EXPECTED, Shape.TICK);
    }

    /** Lo hecho y, con algo previsto, su marca. */
    private static Row row(String name, Progress progress, Pick pick) {
        BigDecimal ratio = progress.ratio() == null ? BigDecimal.ZERO : progress.ratio();
        return new Row(name, DashboardTexts.percent(progress.ratio()), List.of(DashboardSeries.DONE.of(ratio)), progress.plannedRatio(), detail(name, progress), pick);
    }

    private static String detail(String name, Progress progress) {
        String done = name + ": " + DashboardTexts.percent(progress.ratio()) + " hecho";
        return progress.isPlanned() ? done + ", " + DashboardTexts.percent(progress.plannedRatio()) + " previsto" : done;
    }

    private Component situations() {
        int total = dashboard.activities().size();
        List<Slice> slices = dashboard.situations().stream().filter(row -> row.situation() != ActivitySituation.UNPLANNED || row.activities() > 0)
                .map(row -> DashboardSeries.of(row.situation()).of(row.activities())).toList();
        return new ChartCard("Actividades por situacion", null, Width.NARROW).with(
                new DonutChart("Actividades por situacion", String.valueOf(total), total == 1 ? "actividad" : "actividades", slices));
    }

    private static Component reports(ReportFigures figures, ReportLinks links) {
        List<Slice> slices = List.of(DashboardSeries.APPROVED.of(figures.approved()), DashboardSeries.SUBMITTED.of(figures.submitted()),
                DashboardSeries.DRAFT.of(figures.draft()));
        return new ChartCard("Partes del periodo", links.available() ? "Pulsa un estado para ver sus partes" : null, Width.NARROW).with(
                new DonutChart("Partes del periodo", DashboardTexts.grouped(figures.total()), figures.total() == 1 ? "parte" : "partes", slices, slice -> {
                    String name = slice.series().label();
                    return links.available() ? links.to(name, STATUS_OF.get(slice.series())) : new Span(name);
                }));
    }

    private Component furthestBehind() {
        List<Row> rows = ActivityOrder.furthestBehind(dashboard.activities()).stream().limit(WORST_ACTIVITIES).map(DashboardCards::behind).toList();
        return new ChartCard("Actividades mas atrasadas", "Lo hecho y lo que le falta para lo previsto", Width.HALF).with(
                new ChartLegend(List.of(DashboardSeries.DONE, DashboardSeries.DELAY)),
                rows.isEmpty() ? new Hint("Ninguna va por detras de lo previsto")
                        : new ScaledBarList("Actividades mas atrasadas", "13rem", rows).withValueWidth("7.5rem"));
    }

    private static Row behind(ActivityProgress activity) {
        Progress progress = activity.progress();
        return new Row(activity.name(), DashboardTexts.percent(progress.ratio()) + " de " + DashboardTexts.percent(progress.plannedRatio()),
                List.of(DashboardSeries.DONE.of(progress.ratio()), DashboardSeries.DELAY.of(progress.gap().negate())), null, detail(activity.name(), progress), null);
    }

    private Component teams() {
        Pick performance = new Pick("Ver los rendimientos de", destinations::performance);
        List<BarList.Row> rows = dashboard.teams().stream().map(team -> new BarList.Row(team.label(),
                DashboardTexts.grouped(team.personHours()) + " h · " + DashboardTexts.count(team.reports(), "parte", "partes"),
                List.of(DashboardSeries.HOURS.of(team.personHours().setScale(0, RoundingMode.HALF_UP).longValueExact())), performance)).toList();
        return new ChartCard("Equipos", "Horas de persona y partes. Pulsa uno para ver los rendimientos", Width.HALF).with(
                rows.isEmpty() ? new Hint("Ningun parte enviado en el periodo") : new BarList("Equipos", "13rem", rows).withValueWidth("9rem"));
    }
}
