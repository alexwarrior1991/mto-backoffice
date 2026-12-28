package com.alejandro.mtobackoffice.ui.production;

import com.alejandro.mtobackoffice.client.dto.production.ActivityProgressDto;
import com.alejandro.mtobackoffice.client.dto.production.ProgressStatus;
import com.alejandro.mtobackoffice.client.dto.production.ProgressSummaryDto;
import com.alejandro.mtobackoffice.client.dto.production.StageProgressDto;
import com.alejandro.mtobackoffice.client.dto.production.TrackProgressSummaryDto;
import com.alejandro.mtobackoffice.client.error.BackofficeApiException;
import com.alejandro.mtobackoffice.configuration.security.ProductionRoles;
import com.alejandro.mtobackoffice.ui.MainLayout;
import com.alejandro.mtobackoffice.ui.master.Pickers;
import com.alejandro.mtobackoffice.ui.master.RefItem;
import com.alejandro.mtobackoffice.ui.support.UiErrors;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.data.renderer.ComponentRenderer;
import com.vaadin.flow.router.Menu;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouteParameters;
import com.vaadin.flow.router.RouterLink;
import com.vaadin.flow.spring.security.AuthenticationContext;
import jakarta.annotation.security.RolesAllowed;

import java.util.List;

/**
 * El panel de avance de la obra, como en mto-frontend: el total ponderado, las actividades agrupadas por fase
 * (cimentacion, poste, mensulas, tendido y equipos), cada una con lo hecho de
 * lo aplicable, lo previsto a hoy y si va adelantada, en plazo o atrasada, y cada via con el enlace a su
 * tira. Todas las cifras son de mto-production, que las calcula al pedirlas con los partes enviados y
 * aprobados: aqui no se suma nada. «Actualizar» las vuelve a pedir; no se sondea. Es la entrada «Produccion»
 * del menu y a la vez el nodo del grupo, como las ordenes en Mantenimiento.
 */
@Route(value = ProductionRoutes.PREFIX, layout = MainLayout.class)
@PageTitle("Avance de la obra")
@Menu(title = "Produccion", order = 79, icon = "vaadin:factory")
@RolesAllowed(ProductionRoles.PRODUCTION_READ)
public class ProgressView extends VerticalLayout {

    private final ProductionClients clients;
    private final ProductionNames names;
    private final ComboBox<RefItem> executionPackage;
    private final Span total = new Span();
    /** Las actividades: una lista, o un bloque por fase si el servicio las dice. */
    private final Div activities = new Div();
    private final H3 activitiesTitle = new H3("Por actividad");
    private final Grid<TrackProgressSummaryDto> tracks = new Grid<>();

    public ProgressView(ProductionClients clients, AuthenticationContext authentication) {
        this.clients = clients;
        this.names = ProductionNames.of(clients, authentication);
        setSizeFull();

        executionPackage = Pickers.reference("Paquete de ejecucion", names.packages());
        executionPackage.setId("progress-package");
        executionPackage.setPlaceholder("Toda la obra");
        executionPackage.addValueChangeListener(change -> refresh());
        Button refresh = new Button("Actualizar", VaadinIcon.REFRESH.create(), click -> refresh());
        refresh.setId("progress-refresh");
        Button mark = new Button("Marcar avance", VaadinIcon.CHECK_SQUARE_O.create(), click -> UI.getCurrent().navigate(MarkProgressView.class,
                MarkProgressView.query(executionPackage.getValue() == null ? null : executionPackage.getValue().id(), List.of(),
                        MarkProgressView.Section.ACTIVITIES)));
        mark.setId("progress-mark");
        mark.setVisible(authentication.hasAllRoles(ProductionRoles.PRODUCTION_SUPERVISE, ProductionRoles.PRODUCTION_WRITE));
        HorizontalLayout toolbar = new HorizontalLayout(executionPackage, refresh, mark);
        toolbar.setAlignItems(FlexComponent.Alignment.BASELINE);
        total.setId("progress-total");

        activities.setId("progress-activities");
        activities.setWidthFull();
        add(new H2("Avance de la obra"), toolbar, total, activitiesTitle, activities, new H3("Por via"), buildTracks());
        refresh();
    }

    /** La tabla de unas actividades: todas, o las de una fase. */
    private static Grid<ActivityProgressDto> activityGrid(String id, List<ActivityProgressDto> rows) {
        Grid<ActivityProgressDto> activities = new Grid<>();
        activities.setId(id);
        activities.addColumn(ActivityProgressDto::activityName).setHeader("Actividad").setKey("activity").setAutoWidth(true);
        activities.addColumn(row -> row.scope() == null ? "" : row.scope().label()).setHeader("Se mide sobre").setKey("scope").setAutoWidth(true);
        activities.addColumn(row -> ProductionFormats.doneOfTotal(row.done(), row.total(), row.unit())).setHeader("Hecho").setKey("done")
                .setAutoWidth(true);
        activities.addColumn(row -> ProductionFormats.quantity(row.pending(), row.unit())).setHeader("Pendiente").setKey("pending").setAutoWidth(true);
        activities.addColumn(new ComponentRenderer<>(row -> bar(row.ratio()))).setHeader("Avance").setKey("progress").setWidth("220px")
                .setFlexGrow(0);
        activities.addColumn(row -> ProductionFormats.percent(row.plannedRatio())).setHeader("Previsto hoy").setKey("planned").setAutoWidth(true);
        activities.addColumn(row -> row.plannedStart() == null ? ""
                        : ProductionFormats.date(row.plannedStart()) + " - " + ProductionFormats.date(row.plannedEnd()))
                .setHeader("Plazo").setKey("dates").setAutoWidth(true);
        activities.addColumn(row -> status(row.status())).setHeader("Estado").setKey("status").setAutoWidth(true);
        activities.setAllRowsVisible(true);
        activities.setItems(rows);
        return activities;
    }

    /**
     * Pinta las actividades agrupadas por su fase, en el orden de la obra, cada fase con el avance, el previsto y
     * el estado que da el servicio; una sin nada que hacer lo dice. De un servicio anterior, que no dice fases,
     * una sola tabla, como antes.
     */
    private void showActivities(ProgressSummaryDto summary) {
        activities.removeAll();
        List<ProgressSummaryDto.StageGroup> groups = summary == null ? null : summary.byStage().orElse(null);
        if (groups == null) {
            activitiesTitle.setText("Por actividad");
            activities.add(activityGrid("progress-activities-grid", summary == null ? List.of() : summary.activities()));
            return;
        }
        activitiesTitle.setText("Por fase");
        for (ProgressSummaryDto.StageGroup group : groups) {
            StageProgressDto progress = group.progress();
            Span summaryOfStage = new Span(ProductionFormats.join(group.stage().label(),
                    progress == null ? "Nada que hacer" : ProductionFormats.percent(progress.ratio()),
                    progress == null || progress.plannedRatio() == null ? null : "Previsto hoy: " + ProductionFormats.percent(progress.plannedRatio()),
                    progress == null || progress.status() == null ? null : progress.status().label(),
                    group.activities().size() == 1 ? "1 actividad" : group.activities().size() + " actividades"));
            summaryOfStage.setId("progress-stage-summary-" + group.stage().name());
            summaryOfStage.getStyle().set("font-weight", "600");
            HorizontalLayout header = new HorizontalLayout(summaryOfStage);
            if (progress != null) {
                header.add(bar(progress.ratio()));
            }
            header.setAlignItems(FlexComponent.Alignment.CENTER);
            Div section = new Div(header, activityGrid("progress-stage-grid-" + group.stage().name(), group.activities()));
            section.setId("progress-stage-" + group.stage().name());
            section.setWidthFull();
            activities.add(section);
        }
    }

    private Grid<TrackProgressSummaryDto> buildTracks() {
        tracks.setId("progress-tracks-grid");
        tracks.addColumn(new ComponentRenderer<>(row -> {
            RouterLink link = new RouterLink(names.trackName(row.trackId()), TrackProgressView.class,
                    new RouteParameters(TrackProgressView.TRACK_ID_PARAMETER, String.valueOf(row.trackId())));
            link.setId("progress-track-" + row.trackId());
            return link;
        })).setHeader("Via").setKey("track").setAutoWidth(true);
        tracks.addColumn(row -> row.executionPackageId() == null ? "" : names.packageName(row.executionPackageId())).setHeader("Paquete")
                .setKey("package").setAutoWidth(true);
        tracks.addColumn(new ComponentRenderer<>(row -> bar(row.ratio()))).setHeader("Avance").setKey("progress").setWidth("220px").setFlexGrow(0);
        tracks.addColumn(new ComponentRenderer<>(row -> {
            RouterLink link = new RouterLink("Ver mapa", ProductionMapView.class);
            link.setQueryParameters(ProductionMapView.query(row.executionPackageId(), row.trackId()));
            link.setId("progress-map-" + row.trackId());
            return link;
        })).setHeader("Mapa").setKey("map").setAutoWidth(true);
        tracks.setAllRowsVisible(true);
        return tracks;
    }

    /** Una barra con su porcentaje al lado; la fraccion es la del servicio. */
    static Component bar(java.math.BigDecimal ratio) {
        ProgressBar bar = new ProgressBar(0, 1, ProductionFormats.fraction(ratio));
        bar.setWidth("120px");
        HorizontalLayout layout = new HorizontalLayout(bar, new Span(ProductionFormats.percent(ratio == null ? java.math.BigDecimal.ZERO : ratio)));
        layout.setAlignItems(FlexComponent.Alignment.CENTER);
        return layout;
    }

    static String status(ProgressStatus status) {
        return status == null ? "" : status.label();
    }

    void refresh() {
        Long packageId = executionPackage.getValue() == null ? null : executionPackage.getValue().id();
        try {
            ProgressSummaryDto summary = clients.progress().summary(packageId);
            total.setText(ProductionFormats.join("Avance total: " + ProductionFormats.percent(summary.ratio()),
                    summary.plannedRatio() == null ? null : "Previsto hoy: " + ProductionFormats.percent(summary.plannedRatio()),
                    summary.status() == null ? null : summary.status().label()));
            showActivities(summary);
            tracks.setItems(clients.progress().byTrack(packageId));
        } catch (BackofficeApiException failure) {
            UiErrors.show(failure);
            total.setText("");
            showActivities(null);
            tracks.setItems(List.of());
        }
    }
}
