package com.alejandro.mtobackoffice.ui.production;

import com.alejandro.mtobackoffice.client.dto.production.ActivityProgressDto;
import com.alejandro.mtobackoffice.client.dto.production.ProgressStatus;
import com.alejandro.mtobackoffice.client.dto.production.ProgressSummaryDto;
import com.alejandro.mtobackoffice.client.dto.production.TrackProgressSummaryDto;
import com.alejandro.mtobackoffice.client.error.BackofficeApiException;
import com.alejandro.mtobackoffice.configuration.security.ProductionRoles;
import com.alejandro.mtobackoffice.ui.MainLayout;
import com.alejandro.mtobackoffice.ui.master.Pickers;
import com.alejandro.mtobackoffice.ui.master.RefItem;
import com.alejandro.mtobackoffice.ui.support.UiErrors;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.grid.Grid;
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
 * El panel de avance de la obra, como en mto-frontend: el total ponderado, cada actividad con lo hecho de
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
    private final Grid<ActivityProgressDto> activities = new Grid<>();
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
        HorizontalLayout toolbar = new HorizontalLayout(executionPackage, refresh);
        toolbar.setAlignItems(FlexComponent.Alignment.BASELINE);
        total.setId("progress-total");

        add(new H2("Avance de la obra"), toolbar, total, new H3("Por actividad"), buildActivities(), new H3("Por via"), buildTracks());
        refresh();
    }

    private Grid<ActivityProgressDto> buildActivities() {
        activities.setId("progress-activities-grid");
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
        return activities;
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
            activities.setItems(summary.activities());
            tracks.setItems(clients.progress().byTrack(packageId));
        } catch (BackofficeApiException failure) {
            UiErrors.show(failure);
            total.setText("");
            activities.setItems(List.of());
            tracks.setItems(List.of());
        }
    }
}
