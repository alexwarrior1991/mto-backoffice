package com.alejandro.mtobackoffice.ui.production;

import com.alejandro.mtobackoffice.client.dto.production.TrackProgressDto;
import com.alejandro.mtobackoffice.client.dto.production.WorkElementType;
import com.alejandro.mtobackoffice.client.dto.production.WorkUnit;
import com.alejandro.mtobackoffice.client.error.BackofficeApiException;
import com.alejandro.mtobackoffice.client.error.NotFoundApiException;
import com.alejandro.mtobackoffice.configuration.security.ProductionRoles;
import com.alejandro.mtobackoffice.ui.MainLayout;
import com.alejandro.mtobackoffice.ui.support.Screens;
import com.alejandro.mtobackoffice.ui.support.UiErrors;
import com.vaadin.flow.component.Svg;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.HasDynamicTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouteParameters;
import com.vaadin.flow.router.RouterLink;
import com.vaadin.flow.spring.security.AuthenticationContext;
import jakarta.annotation.security.RolesAllowed;

import java.util.List;

/**
 * El avance de una via, como en mto-frontend: sus elementos en el orden fisico que da el servicio con el
 * estado de cada actividad, una tira por tipo de elemento (perfiles, mensulas, seccionadores, aisladores), y
 * sus cantones con los metros de cada actividad. Aqui no se calcula nada: lo que hay, lo que cuenta y lo que
 * aplica lo dice mto-production. Se llega desde el panel y desde «Avance» en Infraestructura > Vias.
 */
@Route(value = ProductionRoutes.TRACKS + "/:" + TrackProgressView.TRACK_ID_PARAMETER, layout = MainLayout.class)
@RolesAllowed(ProductionRoles.PRODUCTION_READ)
public class TrackProgressView extends VerticalLayout implements BeforeEnterObserver, HasDynamicTitle {

    public static final String TRACK_ID_PARAMETER = "trackId";
    static final String LEGEND = "Verde: hecho · Amarillo: en un parte en borrador · Gris: pendiente · Sin celda: la actividad no le aplica";

    private final ProductionClients clients;
    private final ProductionNames names;
    private final H2 title = new H2();
    private final Span summary = new Span();
    private final VerticalLayout content = new VerticalLayout();
    private String trackName = "";
    private String trackId = "";
    private Long packageId;

    public TrackProgressView(ProductionClients clients, AuthenticationContext authentication) {
        this.clients = clients;
        this.names = ProductionNames.of(clients, authentication);
        setSizeFull();
        summary.setId("track-progress-summary");
        content.setPadding(false);
        Button back = new Button("Volver al avance", VaadinIcon.ARROW_LEFT.create(), click -> UI.getCurrent().navigate(ProgressView.class));
        back.setId("track-progress-back");
        // Como en mto-frontend: se vuelve a pedir a mano, sin sondeo.
        Button refresh = new Button("Actualizar", VaadinIcon.REFRESH.create(), click -> load(trackId));
        refresh.setId("track-progress-refresh");
        // El mapa de esta via, como en mto-frontend; su paquete lo pone el mapa al dibujarla.
        Button map = new Button("Ver en el mapa", VaadinIcon.MAP_MARKER.create(), click -> mapOf(trackId)
                .ifPresent(id -> UI.getCurrent().navigate(ProductionMapView.class, ProductionMapView.query(packageId, id))));
        map.setId("track-progress-map");
        Button mark = new Button("Marcar avance", VaadinIcon.CHECK_SQUARE_O.create(), click -> mapOf(trackId)
                .ifPresent(id -> UI.getCurrent().navigate(MarkProgressView.class, MarkProgressView.oneByOne(packageId, id))));
        mark.setId("track-progress-mark");
        mark.setVisible(authentication.hasAllRoles(ProductionRoles.PRODUCTION_SUPERVISE, ProductionRoles.PRODUCTION_WRITE));
        add(title, summary, new HorizontalLayout(back, refresh, map, mark), content);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        load(event.getRouteParameters().get(TRACK_ID_PARAMETER).orElse(""));
    }

    @Override
    public String getPageTitle() {
        return "Avance de " + trackName;
    }

    private void load(String id) {
        trackId = id;
        packageId = null;
        content.removeAll();
        Screens.clearLoadFailure(this);
        try {
            Long trackId = Long.valueOf(id);
            trackName = names.trackName(trackId);
            title.setText("Avance de " + trackName);
            show(clients.progress().track(trackId));
        } catch (NumberFormatException | NotFoundApiException missing) {
            title.setText("Avance de una via");
            summary.setText("No existe la via " + id + " en Produccion.");
        } catch (BackofficeApiException failure) {
            UiErrors.show(failure);
            Screens.showLoadFailure(this, "el avance de la via", failure, () -> UI.getCurrent().navigate(ProgressView.class), () -> load(id));
        }
    }

    /** El id de la via si es un numero: una ruta con otra cosa no tiene mapa que abrir. */
    private static java.util.Optional<Long> mapOf(String id) {
        return id != null && id.matches("\\d{1,18}") ? java.util.Optional.of(Long.valueOf(id)) : java.util.Optional.empty();
    }

    private void show(TrackProgressDto progress) {
        packageId = progress.executionPackageId();
        summary.setText(ProductionFormats.join("Avance: " + ProductionFormats.percent(progress.ratio()),
                progress.executionPackageId() == null ? null : "Paquete: " + names.packageName(progress.executionPackageId())));
        if (progress.elements().isEmpty() && progress.wireRuns().isEmpty()) {
            content.add(new Span("Esta via no tiene elementos ni cantones en Produccion: republica sus perfiles desde Trabajos."));
            return;
        }
        content.add(activities(progress));
        Span legend = new Span(LEGEND);
        legend.setId("track-progress-legend");
        content.add(legend);
        for (WorkElementType type : WorkElementType.selectable()) {
            List<TrackProgressDto.Element> elements = progress.elementsOf(type);
            List<TrackProgressDto.Activity> activities = progress.activitiesOn(type);
            if (elements.isEmpty() || activities.isEmpty()) {
                continue;
            }
            content.add(new H3(type.label() + " (" + elements.size() + ")"));
            Div holder = new Div(new Svg(ProgressStripDrawing.svg("Tira de avance: " + type.label(), elements, activities)));
            holder.setId("track-progress-strip-" + type.name());
            holder.getStyle().set("overflow-x", "auto").set("max-width", "100%");
            content.add(holder);
        }
        List<TrackProgressDto.ReportRef> reports = progress.reports();
        if (!reports.isEmpty()) {
            // Una celda de la tira no se puede pulsar (es SVG volcado tal cual): sus partes, como enlaces.
            HorizontalLayout links = new HorizontalLayout();
            links.setId("track-progress-reports");
            links.getStyle().set("flex-wrap", "wrap");
            for (TrackProgressDto.ReportRef report : reports) {
                RouterLink link = new RouterLink(ProductionFormats.join(report.code(), ProductionFormats.date(report.date())),
                        DailyReportDetailView.class, new RouteParameters(DailyReportDetailView.REPORT_ID_PARAMETER, report.id().toString()));
                link.setId("track-progress-report-" + report.id());
                links.add(link);
            }
            content.add(new H3("Partes con avance en sus elementos"), links);
        }
        content.add(new H3("Cantones"), wireRuns(progress));
    }

    /** El avance de la via por actividad, con las cifras del servicio. */
    private Grid<TrackProgressDto.Activity> activities(TrackProgressDto progress) {
        Grid<TrackProgressDto.Activity> grid = new Grid<>();
        grid.setId("track-progress-activities-grid");
        grid.addColumn(TrackProgressDto.Activity::name).setHeader("Actividad").setKey("activity").setAutoWidth(true);
        grid.addColumn(activity -> ProductionFormats.doneOfTotal(activity.done(), activity.total(), activity.unit())).setHeader("Hecho")
                .setKey("done").setAutoWidth(true);
        grid.addColumn(activity -> ProductionFormats.percent(activity.ratio())).setHeader("Avance").setKey("progress").setAutoWidth(true);
        grid.setItems(progress.activities());
        grid.setAllRowsVisible(true);
        return grid;
    }

    /** Los cantones con los metros de cada actividad que se mide sobre ellos: los que cuentan y, aparte, los de un borrador. */
    private Grid<TrackProgressDto.WireRun> wireRuns(TrackProgressDto progress) {
        Grid<TrackProgressDto.WireRun> grid = new Grid<>();
        grid.setId("track-progress-wire-runs-grid");
        grid.addColumn(TrackProgressDto.WireRun::code).setHeader("Canton").setKey("code").setAutoWidth(true);
        grid.addColumn(run -> ProductionFormats.number(run.startKp()) + " - " + ProductionFormats.number(run.endKp())).setHeader("KP")
                .setKey("kp").setAutoWidth(true);
        grid.addColumn(run -> ProductionFormats.quantity(run.lengthM(), WorkUnit.METRE)).setHeader("Longitud").setKey("length").setAutoWidth(true);
        for (TrackProgressDto.Activity activity : progress.wireRunActivities()) {
            grid.addColumn(run -> metres(run.metres().get(activity.code()))).setHeader(activity.name()).setKey(activity.code()).setAutoWidth(true);
        }
        grid.setItems(progress.wireRuns());
        grid.setAllRowsVisible(true);
        return grid;
    }

    static String metres(TrackProgressDto.Metres metres) {
        if (metres == null) {
            return "";
        }
        String done = ProductionFormats.quantity(metres.done() == null ? java.math.BigDecimal.ZERO : metres.done(), WorkUnit.METRE);
        return metres.draft() == null || metres.draft().signum() == 0 ? done
                : done + " (+" + ProductionFormats.number(metres.draft()) + " en borrador)";
    }
}
