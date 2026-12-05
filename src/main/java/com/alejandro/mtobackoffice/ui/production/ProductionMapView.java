package com.alejandro.mtobackoffice.ui.production;

import com.alejandro.mtobackoffice.client.dto.production.TrackMapDto;
import com.alejandro.mtobackoffice.client.dto.production.TrackProgressSummaryDto;
import com.alejandro.mtobackoffice.client.dto.production.WorkUnit;
import com.alejandro.mtobackoffice.client.error.BackofficeApiException;
import com.alejandro.mtobackoffice.configuration.security.ProductionRoles;
import com.alejandro.mtobackoffice.ui.MainLayout;
import com.alejandro.mtobackoffice.ui.master.Pickers;
import com.alejandro.mtobackoffice.ui.master.RefItem;
import com.alejandro.mtobackoffice.ui.support.UiErrors;
import com.vaadin.flow.component.Svg;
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
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.Menu;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.QueryParameters;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouteParameters;
import com.vaadin.flow.router.RouterLink;
import com.vaadin.flow.spring.security.AuthenticationContext;
import jakarta.annotation.security.RolesAllowed;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * El mapa de produccion, como en mto-frontend: se elige un paquete y una de sus vias (la primera, si no se dice
 * otra) y se dibuja la via con lo que lleva hecho, cada poste por partes, cada vano con su tendido y cada canton
 * con su avance ({@link ProductionMapDrawing}). El paquete y la via viajan en la URL
 * ({@code ?executionPackageId=&trackId=}), para que el enlace lleve al mismo mapa en las dos aplicaciones.
 *
 * <p>Aqui no se calcula nada: que vias hay y cuanto llevan lo da {@code /progress/tracks}, y el mapa,
 * {@code /tracks/{id}/map}. «Actualizar» lo vuelve a pedir; no se sondea.</p>
 */
@Route(value = ProductionRoutes.MAP, layout = MainLayout.class)
@PageTitle("Mapa de la obra")
@Menu(title = "Mapa", order = 79.05, icon = "vaadin:map-marker")
@RolesAllowed(ProductionRoles.PRODUCTION_READ)
public class ProductionMapView extends VerticalLayout implements BeforeEnterObserver {

    public static final String LEGEND = "Verde: hecho · Amarillo: en curso · Gris: pendiente · A trazos: vano sin canton. "
            + "De cada poste: su macizo, su mastil y su mensula. Pasa por encima para ver que falta.";

    private final ProductionClients clients;
    private final ProductionNames names;
    private final ComboBox<RefItem> executionPackage;
    private final ComboBox<RefItem> track = new ComboBox<>("Via");
    private final RouterLink detail = new RouterLink();
    private final VerticalLayout content = new VerticalLayout();
    /** Mientras se ponen los valores que llegaron en la URL, los desplegables no navegan. */
    private boolean applying;
    private Long packageId;
    private Long trackId;

    public ProductionMapView(ProductionClients clients, AuthenticationContext authentication) {
        this.clients = clients;
        this.names = ProductionNames.of(clients, authentication);
        setSizeFull();

        executionPackage = Pickers.reference("Paquete de ejecucion", names.packages());
        executionPackage.setId("map-package");
        executionPackage.setPlaceholder("Toda la obra");
        // Otro paquete olvida la via: se dibuja la primera de las suyas.
        executionPackage.addValueChangeListener(change -> {
            if (!applying) {
                go(change.getValue() == null ? null : change.getValue().id(), null);
            }
        });
        track.setId("map-track");
        track.setItemLabelGenerator(RefItem::label);
        track.setPlaceholder("Elige una via");
        track.setWidth("22em");
        track.addValueChangeListener(change -> {
            if (!applying) {
                go(packageId, change.getValue() == null ? null : change.getValue().id());
            }
        });
        Button refresh = new Button("Actualizar", VaadinIcon.REFRESH.create(), click -> show(packageId, trackId));
        refresh.setId("map-refresh");
        detail.setId("map-detail");
        detail.setText("Detalle por actividad");
        HorizontalLayout toolbar = new HorizontalLayout(executionPackage, track, refresh, detail);
        toolbar.setAlignItems(FlexComponent.Alignment.BASELINE);
        content.setPadding(false);
        add(new H2("Mapa de la obra"), toolbar, content);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        QueryParameters query = event.getLocation().getQueryParameters();
        show(idOf(query, ProductionRoutes.PACKAGE_PARAMETER), idOf(query, ProductionRoutes.TRACK_PARAMETER));
    }

    /** La query del mapa de una via; lo que no se dice no viaja. */
    public static QueryParameters query(Long packageId, Long trackId) {
        Map<String, String> parameters = new LinkedHashMap<>();
        if (packageId != null) {
            parameters.put(ProductionRoutes.PACKAGE_PARAMETER, String.valueOf(packageId));
        }
        if (trackId != null) {
            parameters.put(ProductionRoutes.TRACK_PARAMETER, String.valueOf(trackId));
        }
        return QueryParameters.simple(parameters);
    }

    private void go(Long nextPackage, Long nextTrack) {
        UI.getCurrent().navigate(ProductionMapView.class, query(nextPackage, nextTrack));
    }

    /** Un id que llega en la URL: un entero, o nada. */
    private static Long idOf(QueryParameters query, String name) {
        Optional<String> value = query.getSingleParameter(name);
        return value.filter(text -> text.matches("\\d{1,18}")).map(Long::valueOf).orElse(null);
    }

    private void show(Long requestedPackage, Long requestedTrack) {
        packageId = requestedPackage;
        content.removeAll();
        List<TrackProgressSummaryDto> rows;
        try {
            rows = clients.progress().byTrack(packageId);
        } catch (BackofficeApiException failure) {
            UiErrors.show(failure);
            rows = List.of();
            content.add(new Span("No se ha podido leer el avance por via: " + UiErrors.message(failure)));
        }
        // Sin via en la URL, la primera del paquete: el mapa nunca abre vacio si hay algo que ensenar.
        trackId = requestedTrack != null ? requestedTrack : rows.isEmpty() ? null : rows.getFirst().trackId();

        List<RefItem> options = new ArrayList<>();
        for (TrackProgressSummaryDto row : rows) {
            options.add(new RefItem(row.trackId(), ProductionFormats.join(names.trackName(row.trackId()), ProductionFormats.percent(row.ratio()))));
        }
        if (trackId != null && options.stream().noneMatch(option -> trackId.equals(option.id()))) {
            options.addFirst(new RefItem(trackId, names.trackName(trackId)));
        }
        applying = true;
        try {
            executionPackage.setValue(packageId == null ? null : names.packageRef(packageId));
            track.setItems(options);
            track.setValue(options.stream().filter(option -> Objects.equals(option.id(), trackId)).findFirst().orElse(null));
        } finally {
            applying = false;
        }
        detail.setVisible(trackId != null);
        if (trackId == null) {
            if (content.getComponentCount() == 0) {
                Span empty = new Span("Todavia no hay nada que construir" + (packageId == null ? "" : " en este paquete")
                        + ": republica los perfiles en Trabajos.");
                empty.setId("map-empty");
                content.add(empty);
            }
            return;
        }
        detail.setRoute(TrackProgressView.class, new RouteParameters(TrackProgressView.TRACK_ID_PARAMETER, String.valueOf(trackId)));
        try {
            draw(clients.progress().map(trackId));
        } catch (BackofficeApiException failure) {
            // Como en mto-frontend: se avisa y se dice en su sitio, con «Reintentar».
            UiErrors.show(failure);
            Span message = new Span("No se ha podido leer el mapa de la via: " + UiErrors.message(failure));
            message.setId("map-failure");
            Button retry = new Button("Reintentar", VaadinIcon.REFRESH.create(), click -> show(packageId, trackId));
            retry.setId("map-retry");
            content.add(message, retry);
        }
    }

    private void draw(TrackMapDto map) {
        String trackName = names.trackName(trackId);
        Span summary = new Span(ProductionFormats.join(trackName,
                map.executionPackageId() == null ? null : "Paquete: " + names.packageName(map.executionPackageId()),
                count(map.poles().size(), "poste", "postes"), count(map.spans().size(), "vano", "vanos"),
                count(map.wireRuns().size(), "canton", "cantones"), map.devices().isEmpty() ? null : count(map.devices().size(), "equipo", "equipos")));
        summary.setId("map-summary");
        Span total = new Span("Avance de la via: " + (map.ratio() == null ? "—" : ProductionFormats.percent(map.ratio())));
        total.setId("map-total");
        HorizontalLayout stages = new HorizontalLayout();
        stages.setId("map-stages");
        stages.getStyle().set("flex-wrap", "wrap");
        for (TrackMapDto.Stage stage : map.stages()) {
            Span label = new Span(stage.stage() == null ? "" : stage.stage().label());
            label.getStyle().set("font-weight", "500");
            VerticalLayout box = new VerticalLayout(label, ProgressView.bar(stage.ratio()));
            box.setPadding(false);
            box.setSpacing(false);
            box.setWidth(null);
            stages.add(box);
        }
        content.add(summary, total, stages);
        if (map.poles().isEmpty()) {
            content.add(new Span("Esta via no tiene postes que dibujar."));
        } else {
            Span legend = new Span(LEGEND);
            legend.setId("map-legend");
            Div holder = new Div(new Svg(ProductionMapDrawing.svg("Mapa de produccion de " + trackName, map)));
            holder.setId("map-drawing");
            holder.getStyle().set("overflow-x", "auto").set("max-width", "100%").set("border", "1px solid var(--lumo-contrast-20pct)")
                    .set("border-radius", "8px").set("padding", "8px").set("box-sizing", "border-box");
            content.add(legend, holder);
        }
        content.add(new H3("Cantones"), wireRuns(map),
                new Span("Solo cuenta lo de un parte enviado o aprobado. El detalle, actividad por actividad, esta en la tira de la via."));
    }

    /** Los cantones del mapa con las cifras del servicio: su avance, como esta y las actividades de tendido que le faltan. */
    private static Grid<TrackMapDto.WireRun> wireRuns(TrackMapDto map) {
        Grid<TrackMapDto.WireRun> grid = new Grid<>();
        grid.setId("map-wire-runs-grid");
        grid.addColumn(TrackMapDto.WireRun::code).setHeader("Canton").setKey("code").setAutoWidth(true);
        grid.addColumn(run -> ProductionFormats.number(run.startKp()) + " - " + ProductionFormats.number(run.endKp())).setHeader("KP").setKey("kp")
                .setAutoWidth(true);
        grid.addColumn(run -> ProductionFormats.quantity(run.lengthM(), WorkUnit.METRE)).setHeader("Longitud").setKey("length").setAutoWidth(true);
        grid.addColumn(run -> ProductionFormats.percent(run.ratio())).setHeader("Avance").setKey("progress").setAutoWidth(true);
        grid.addColumn(run -> run.state() == null ? "" : run.state().label()).setHeader("Estado").setKey("state").setAutoWidth(true);
        grid.addColumn(run -> String.join(", ", run.pending())).setHeader("Falta").setKey("pending").setAutoWidth(true);
        grid.setItems(map.wireRuns());
        grid.setAllRowsVisible(true);
        return grid;
    }

    private static String count(int count, String singular, String plural) {
        return count + " " + (count == 1 ? singular : plural);
    }
}
