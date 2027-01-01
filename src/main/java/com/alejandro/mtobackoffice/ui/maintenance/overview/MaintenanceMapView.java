package com.alejandro.mtobackoffice.ui.maintenance.overview;

import com.alejandro.mtobackoffice.client.dto.maintenance.overview.MaintenanceMapDto;
import com.alejandro.mtobackoffice.client.dto.maintenance.overview.MaintenanceMapDto.Figures;
import com.alejandro.mtobackoffice.client.dto.maintenance.overview.MaintenanceMapDto.Track;
import com.alejandro.mtobackoffice.client.dto.maintenance.overview.MapQuery;
import com.alejandro.mtobackoffice.client.dto.master.TrackSchematicDto;
import com.alejandro.mtobackoffice.client.dto.master.TracksMapDto;
import com.alejandro.mtobackoffice.client.error.BackofficeApiException;
import com.alejandro.mtobackoffice.configuration.security.MaintenanceRoles;
import com.alejandro.mtobackoffice.configuration.vaadin.MapProperties;
import com.alejandro.mtobackoffice.ui.MainLayout;
import com.alejandro.mtobackoffice.ui.dashboard.DashboardTexts;
import com.alejandro.mtobackoffice.ui.dashboard.ReportDownloads;
import com.alejandro.mtobackoffice.ui.maintenance.MaintenanceClients;
import com.alejandro.mtobackoffice.ui.maintenance.MaintenanceNames;
import com.alejandro.mtobackoffice.ui.maintenance.MaintenanceRoutes;
import com.alejandro.mtobackoffice.ui.maintenance.overview.MapSelection.View;
import com.alejandro.mtobackoffice.ui.master.GeoMapOptions;
import com.alejandro.mtobackoffice.ui.master.GeoMapView;
import com.alejandro.mtobackoffice.ui.master.ProfileSheetDialog;
import com.alejandro.mtobackoffice.ui.master.RefItem;
import com.alejandro.mtobackoffice.ui.support.Formats;
import com.alejandro.mtobackoffice.ui.support.UiErrors;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.dependency.CssImport;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.Menu;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.security.AuthenticationContext;
import jakarta.annotation.security.RolesAllowed;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Optional;

/**
 * El mapa de mantenimiento, como {@code MaintenanceMapPage} de mto-frontend: el estado de cada poste, de cada seccionador y de
 * cada aislador, y sus defectos, sobre las vias. Por vias, una cinta por cada una y un trozo dibujado como en su esquema
 * ({@link MapTracksPanel}); en cartografico, lo mismo sobre el mapa de verdad ({@link MaintenanceGeoPanel}).
 *
 * <p>Todo sale de {@code GET /reports/map}, y lo que se mira y lo que se busca viaja en la URL ({@link MapSelection}). Sin
 * paquete en ella se abre por el primero, y «Todos los paquetes» se elige. Las vias y las coordenadas son de
 * mto-configuration: sin {@code config-read} el dibujo es mas sencillo y no hay cartografico.</p>
 */
@Route(value = MaintenanceRoutes.MAP, layout = MainLayout.class)
@PageTitle("Mapa de mantenimiento")
@Menu(title = "Mapa", order = 60.2, icon = "vaadin:map-marker")
@RolesAllowed(MaintenanceRoles.MAINTENANCE_READ)
@CssImport("./dashboard/dashboard.css")
@CssImport("./dashboard/controls.css")
@CssImport("./overview/overview.css")
@CssImport("./overview/controls.css")
public class MaintenanceMapView extends VerticalLayout implements BeforeEnterObserver {

    private static final Logger LOG = LoggerFactory.getLogger(MaintenanceMapView.class);

    private final MaintenanceClients clients;
    private final MaintenanceNames names;
    private final OverviewNames overviewNames;
    private final MapProperties mapProperties;
    private final MapScopeBar scope;
    private final MapFilterBar filters;
    private final ReportDownloads downloads = new ReportDownloads("map", "mapa-mantenimiento");
    private final Span summary = new Span();
    private final Div content = new Div();
    private MapSelection selection;

    public MaintenanceMapView(MaintenanceClients clients, AuthenticationContext authentication, MapProperties mapProperties) {
        this.clients = clients;
        this.names = MaintenanceNames.of(clients, authentication);
        this.overviewNames = new OverviewNames(names);
        this.mapProperties = mapProperties;
        this.scope = new MapScopeBar(names, MaintenanceMapView::go);
        this.filters = new MapFilterBar(names, next -> go(selection.looking(next)));
        Button refresh = new Button("Actualizar", VaadinIcon.REFRESH.create(), click -> load());
        refresh.setId("map-refresh");
        summary.setId("map-summary");
        summary.addClassName("mto-ov-summary");
        Div actions = new Div(downloads, refresh);
        actions.addClassName("mto-ov-actions");
        Div toolbar = new Div(new Div(new H2("Mapa de mantenimiento"), summary), actions);
        toolbar.addClassName("mto-ov-toolbar");
        content.setId("map-content");
        content.setWidthFull();
        addClassName("mto-ov-page");
        add(toolbar, scope, filters, content);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        Long firstPackage = names.packages().stream().map(RefItem::id).findFirst().orElse(null);
        selection = MapSelection.read(event.getLocation().getQueryParameters()).openingAt(firstPackage);
        scope.show(selection);
        filters.show(selection.filters(), selection.packages().id());
        load();
    }

    private static void go(MapSelection next) {
        UI.getCurrent().navigate(MaintenanceMapView.class, next.parameters());
    }

    private void load() {
        MapQuery query = selection.query(Formats.today());
        content.removeAll();
        downloads.removeAll();
        summary.setText("");
        try {
            MaintenanceMapDto map = overviewNames.complete(clients.overview().map(query));
            summary.setText(summary(map));
            downloads.offer(format -> clients.overview().mapFile(query, format));
            content.add(drawing(map));
        } catch (BackofficeApiException failure) {
            content.add(failure("No se ha podido leer el mapa: ", failure));
        }
    }

    private Component drawing(MaintenanceMapDto map) {
        if (map.tracks().isEmpty()) {
            return note("map-empty", "No hay nada que revisar aqui: los activos llegan de Infraestructura.");
        }
        return selection.view() == View.GEO ? geographic(map) : new MapTracksPanel(map.tracks(), this::schematic);
    }

    /** El esquema de una via; si no se puede leer, el dibujo sale igual, mas sencillo: no se avisa y se apunta. */
    private Optional<TrackSchematicDto> schematic(Track track) {
        if (track.trackId() == null || !names.readsConfiguration()) {
            return Optional.empty();
        }
        try {
            return Optional.ofNullable(clients.tracks().schematic(track.trackId()));
        } catch (BackofficeApiException failure) {
            LOG.debug("No se ha podido leer el esquema de la via {}", track.trackId(), failure);
            return Optional.empty();
        }
    }

    private Component geographic(MaintenanceMapDto map) {
        if (!names.readsConfiguration()) {
            return note("map-geo-forbidden", "Las coordenadas de los postes son de Infraestructura, y no tienes permiso para leerla.");
        }
        Long packageId = selection.packages().id();
        TracksMapDto coordinates;
        try {
            coordinates = clients.tracks().map(packageId, selection.trackIds().isEmpty() ? null : selection.trackIds());
        } catch (BackofficeApiException failure) {
            return failure("No se han podido leer las coordenadas de los postes: ", failure);
        }
        if (coordinates.tracks().stream().flatMap(track -> track.poles().stream()).noneMatch(TracksMapDto.Pole::hasCoordinates)) {
            return note("map-geo-empty", GeoMapView.NO_COORDINATES_NOTICE);
        }
        return new MaintenanceGeoPanel(map, coordinates, GeoMapOptions.fitKey(packageId, selection.trackIds()), mapProperties, this::openSheet);
    }

    private void openSheet(Long profileId) {
        names.configuration().ifPresent(catalog -> new ProfileSheetDialog(clients.profiles(), catalog, profileId).open());
    }

    private static Component failure(String what, BackofficeApiException failure) {
        UiErrors.show(failure);
        Span message = note("map-failure", what + UiErrors.message(failure));
        message.getElement().setAttribute("role", "alert");
        return message;
    }

    private static Span note(String id, String text) {
        Span note = new Span(text);
        note.setId(id);
        return note;
    }

    /** «120 de 480 activos · 12 revisados · 3 defectos abiertos · 1 resuelto · del 01/01/2026 al 29/12/2026». */
    private String summary(MaintenanceMapDto map) {
        Figures matching = map.matching();
        String assets = DashboardTexts.count(map.total().assets(), "activo", "activos");
        return String.join(" · ", selection.filters().any() ? matching.assets() + " de " + assets : assets,
                DashboardTexts.count(matching.checked(), "revisado", "revisados"),
                DashboardTexts.count(matching.openDefects(), "defecto abierto", "defectos abiertos"),
                DashboardTexts.count(matching.resolvedDefects(), "resuelto", "resueltos"), DashboardTexts.period(map.from(), map.to()));
    }
}
