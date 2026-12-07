package com.alejandro.mtobackoffice.ui.production;

import com.alejandro.mtobackoffice.client.dto.production.TrackMapDto;
import com.alejandro.mtobackoffice.client.dto.production.WireSystem;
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
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.combobox.MultiSelectComboBox;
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
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * El mapa de produccion, como en mto-frontend: se elige un paquete y una o varias de sus vias (la primera, si no
 * se dice otra) y se dibuja cada una con lo que lleva hecho, una debajo de otra y a la misma escala
 * ({@link ProductionMapDrawing}): las vias contiguas de una estacion o de una doble via se ven juntas. El paquete
 * la estacion, las vias y la alineacion viajan en la URL ({@code ?executionPackageId=4&stationId=2&trackId=7,8&align=kp}),
 * para que el enlace lleve al mismo mapa en las dos aplicaciones. Con una estacion elegida se dibujan todas las suyas, y
 * «Alinear por KP» las pone a escala y con el mismo origen.
 *
 * <p>Aqui no se calcula nada: que vias hay y cuanto llevan lo da {@code /progress/tracks}, y cada mapa,
 * {@code /tracks/{id}/map}; una via que falla no deja sin dibujo a las demas. «Actualizar» lo vuelve a pedir; no
 * se sondea.</p>
 */
@Route(value = ProductionRoutes.MAP, layout = MainLayout.class)
@PageTitle("Mapa de la obra")
@Menu(title = "Mapa", order = 79.05, icon = "vaadin:map-marker")
@RolesAllowed(ProductionRoles.PRODUCTION_READ)
public class ProductionMapView extends VerticalLayout implements BeforeEnterObserver {

    public static final String LEGEND = "Verde: hecho · Amarillo: en curso · Gris: pendiente · A trazos: vano sin canton. "
            + "De cada poste: su macizo, su mastil y sus mensulas, una a una. Pasa por encima para ver que falta.";
    /** Cuantas vias se dibujan juntas como mucho: cada una es su peticion y su dibujo. */
    public static final int MAX_TRACKS = 6;

    private final ProductionClients clients;
    private final ProductionNames names;
    private final ComboBox<RefItem> executionPackage;
    private final ComboBox<RefItem> station = new ComboBox<>("Estacion");
    private final MultiSelectComboBox<RefItem> tracks = new MultiSelectComboBox<>("Vias");
    private final Checkbox align = new Checkbox("Alinear por KP");
    private final Button all = new Button("Todas las del paquete", VaadinIcon.LINES.create());
    private final VerticalLayout content = new VerticalLayout();
    /** Mientras se ponen los valores que llegaron en la URL, los desplegables no navegan. */
    private boolean applying;
    private Long packageId;
    private Long stationId;
    private boolean byKp;
    /** Las vias que pidio la URL; vacio si se dibujan las de partida. */
    private List<Long> requested = List.of();
    private List<Long> trackIds = List.of();
    private List<Long> offered = List.of();

    public ProductionMapView(ProductionClients clients, AuthenticationContext authentication) {
        this.clients = clients;
        this.names = ProductionNames.of(clients, authentication);
        setSizeFull();

        executionPackage = Pickers.reference("Paquete de ejecucion", names.packages());
        executionPackage.setId("map-package");
        executionPackage.setPlaceholder("Toda la obra");
        // Otro paquete olvida las vias: se dibuja la primera de las suyas.
        executionPackage.addValueChangeListener(change -> {
            if (!applying) {
                go(change.getValue() == null ? null : change.getValue().id(), null, List.of(), byKp);
            }
        });
        station.setId("map-station");
        station.setItemLabelGenerator(RefItem::label);
        station.setPlaceholder("Todas");
        station.setClearButtonVisible(true);
        // Con una estacion se dibujan todas sus vias: es para lo que se elige.
        station.addValueChangeListener(change -> {
            if (!applying) {
                go(packageId, change.getValue() == null ? null : change.getValue().id(), List.of(), byKp);
            }
        });
        align.setId("map-align");
        align.addValueChangeListener(change -> {
            if (!applying) {
                go(packageId, stationId, requested, Boolean.TRUE.equals(change.getValue()));
            }
        });
        tracks.setId("map-tracks");
        tracks.setItemLabelGenerator(RefItem::label);
        tracks.setPlaceholder("Elige una o varias vias");
        tracks.setHelperText("Hasta " + MAX_TRACKS + ", una debajo de otra");
        tracks.setWidth("28em");
        tracks.addValueChangeListener(change -> {
            if (!applying) {
                // En el orden en que estaban, y las nuevas detras; nunca mas del tope.
                List<Long> next = new ArrayList<>(trackIds.stream().filter(id -> change.getValue().stream().anyMatch(item -> id.equals(item.id()))).toList());
                change.getValue().stream().map(RefItem::id).filter(id -> !next.contains(id)).forEach(next::add);
                go(packageId, stationId, next.stream().limit(MAX_TRACKS).toList(), byKp);
            }
        });
        all.setId("map-all");
        all.addClickListener(click -> go(packageId, stationId, offered.stream().limit(MAX_TRACKS).toList(), byKp));
        Button refresh = new Button("Actualizar", VaadinIcon.REFRESH.create(), click -> show(packageId, stationId, requested, byKp));
        refresh.setId("map-refresh");
        HorizontalLayout toolbar = new HorizontalLayout(executionPackage, station, tracks, all, refresh, align);
        toolbar.setAlignItems(FlexComponent.Alignment.BASELINE);
        content.setPadding(false);
        add(new H2("Mapa de la obra"), toolbar, content);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        QueryParameters query = event.getLocation().getQueryParameters();
        show(idOf(query.getSingleParameter(ProductionRoutes.PACKAGE_PARAMETER).orElse(null)),
                idOf(query.getSingleParameter(ProductionRoutes.STATION_PARAMETER).orElse(null)),
                idsOf(query.getSingleParameter(ProductionRoutes.TRACK_PARAMETER).orElse(null)),
                ProductionRoutes.ALIGN_BY_KP.equals(query.getSingleParameter(ProductionRoutes.ALIGN_PARAMETER).orElse(null)));
    }

    /** La query del mapa de una via; lo que no se dice no viaja. */
    public static QueryParameters query(Long packageId, Long trackId) {
        return query(packageId, trackId == null ? List.of() : List.of(trackId));
    }

    /** La query del mapa de varias vias, que viajan juntas: {@code trackId=7,8}. */
    public static QueryParameters query(Long packageId, List<Long> trackIds) {
        return query(packageId, null, trackIds, false);
    }

    /** La query entera del mapa: el paquete, la estacion, las vias y si van alineadas por KP. */
    public static QueryParameters query(Long packageId, Long stationId, List<Long> trackIds, boolean byKp) {
        Map<String, String> parameters = new LinkedHashMap<>();
        if (packageId != null) {
            parameters.put(ProductionRoutes.PACKAGE_PARAMETER, String.valueOf(packageId));
        }
        if (stationId != null) {
            parameters.put(ProductionRoutes.STATION_PARAMETER, String.valueOf(stationId));
        }
        if (byKp) {
            parameters.put(ProductionRoutes.ALIGN_PARAMETER, ProductionRoutes.ALIGN_BY_KP);
        }
        if (!trackIds.isEmpty()) {
            parameters.put(ProductionRoutes.TRACK_PARAMETER, trackIds.stream().map(String::valueOf).collect(Collectors.joining(",")));
        }
        return QueryParameters.simple(parameters);
    }

    private void go(Long nextPackage, Long nextStation, List<Long> nextTracks, boolean nextByKp) {
        UI.getCurrent().navigate(ProductionMapView.class, query(nextPackage, nextStation, nextTracks, nextByKp));
    }

    /** Un id que llega en la URL: un entero de hasta 15 cifras (lo que la SPA guarda exacto), o nada. */
    private static Long idOf(String value) {
        return Optional.ofNullable(value).map(String::trim).filter(text -> text.matches("\\d{1,15}")).map(Long::valueOf).orElse(null);
    }

    /** Las vias de la URL, «7,8»: sin repetir, en su orden y sin pasar del tope. */
    private static List<Long> idsOf(String value) {
        Set<Long> ids = new LinkedHashSet<>();
        for (String part : value == null ? new String[0] : value.split(",")) {
            Long id = idOf(part);
            if (id != null) {
                ids.add(id);
            }
        }
        return ids.stream().limit(MAX_TRACKS).toList();
    }

    private void show(Long requestedPackage, Long requestedStation, List<Long> requestedTracks, boolean requestedByKp) {
        packageId = requestedPackage;
        stationId = requestedStation;
        byKp = requestedByKp;
        requested = List.copyOf(requestedTracks);
        content.removeAll();
        List<TrackProgressSummaryDto> rows;
        try {
            rows = stationId == null ? clients.progress().byTrack(packageId) : clients.progress().byTrackOfStation(packageId, stationId);
        } catch (BackofficeApiException failure) {
            UiErrors.show(failure);
            rows = List.of();
            content.add(new Span("No se ha podido leer el avance por via: " + UiErrors.message(failure)));
        }
        offered = rows.stream().map(TrackProgressSummaryDto::trackId).toList();
        // Sin vias en la URL: la primera del paquete, o todas las de la estacion, que es para lo que se elige.
        trackIds = !requestedTracks.isEmpty() ? List.copyOf(requestedTracks) : offered.stream().limit(stationId == null ? 1 : MAX_TRACKS).toList();

        List<RefItem> options = new ArrayList<>();
        for (TrackProgressSummaryDto row : rows) {
            options.add(new RefItem(row.trackId(), ProductionFormats.join(names.trackName(row.trackId()), ProductionFormats.percent(row.ratio()))));
        }
        for (Long id : trackIds) {
            if (options.stream().noneMatch(option -> id.equals(option.id()))) {
                options.add(new RefItem(id, names.trackName(id)));
            }
        }
        applying = true;
        try {
            executionPackage.setValue(packageId == null ? null : names.packageRef(packageId));
            station.setItems(names.stations(packageId));
            station.setValue(stationId == null ? null : names.stationRef(stationId));
            align.setValue(byKp);
            tracks.setItems(options);
            tracks.setValue(options.stream().filter(option -> trackIds.contains(option.id())).collect(Collectors.toCollection(LinkedHashSet::new)));
        } finally {
            applying = false;
        }
        all.setText(stationId != null ? "Todas las de la estacion" : packageId == null ? "Ver todas juntas" : "Todas las del paquete");
        all.setVisible(offered.size() > 1);
        if (trackIds.isEmpty()) {
            if (content.getComponentCount() == 0) {
                Span empty = new Span("Todavia no hay nada que construir"
                        + (stationId != null ? " en esta estacion" : packageId == null ? "" : " en este paquete")
                        + ": republica los perfiles en Trabajos.");
                empty.setId("map-empty");
                content.add(empty);
            }
            return;
        }
        Span legend = new Span(LEGEND);
        legend.setId("map-legend");
        content.add(legend);
        // Primero se leen todas, y luego se dibujan: alineadas por KP comparten marco, el mismo origen y la misma escala.
        loaded.clear();
        failures.clear();
        for (Long trackId : trackIds) {
            read(trackId);
        }
        for (Long trackId : trackIds) {
            VerticalLayout section = new VerticalLayout();
            section.setPadding(false);
            section.setId("map-section-" + trackId);
            content.add(section);
            sections.put(trackId, section);
        }
        drawAll();
        content.add(new Span("Solo cuenta lo de un parte enviado o aprobado. El detalle, actividad por actividad, esta en la tira de cada via."));
    }

    private final Map<Long, TrackMapDto> loaded = new LinkedHashMap<>();
    private final Map<Long, BackofficeApiException> failures = new LinkedHashMap<>();
    private final Map<Long, VerticalLayout> sections = new LinkedHashMap<>();

    /** Lee el mapa de una via; una que falla se avisa y se apunta, sin dejar sin dibujo a las demas. */
    private void read(Long trackId) {
        try {
            loaded.put(trackId, clients.progress().map(trackId));
            failures.remove(trackId);
        } catch (BackofficeApiException failure) {
            // Como en mto-frontend: se avisa y se dice en su sitio, con «Reintentar».
            UiErrors.show(failure);
            loaded.remove(trackId);
            failures.put(trackId, failure);
        }
    }

    /** Pinta cada seccion con lo leido: su titulo con el enlace a su tira y, debajo, su dibujo o por que no lo hay. */
    private void drawAll() {
        ProductionMapDrawing.Frame frame = byKp ? ProductionMapDrawing.Frame.of(List.copyOf(loaded.values())) : null;
        for (Long trackId : trackIds) {
            VerticalLayout section = sections.get(trackId);
            section.removeAll();
            RouterLink detail = new RouterLink("Detalle por actividad", TrackProgressView.class,
                    new RouteParameters(TrackProgressView.TRACK_ID_PARAMETER, String.valueOf(trackId)));
            detail.setId("map-detail-" + trackId);
            HorizontalLayout heading = new HorizontalLayout(new H3(names.trackName(trackId)), detail);
            heading.setAlignItems(FlexComponent.Alignment.BASELINE);
            section.add(heading);
            if (loaded.containsKey(trackId)) {
                draw(section, trackId, loaded.get(trackId), frame);
            } else if (failures.containsKey(trackId)) {
                Span message = new Span("No se ha podido leer el mapa de la via: " + UiErrors.message(failures.get(trackId)));
                message.setId("map-failure-" + trackId);
                Button retry = new Button("Reintentar", VaadinIcon.REFRESH.create(), click -> {
                    read(trackId);
                    // Otra via leida puede mover el marco comun: se repintan todas.
                    drawAll();
                });
                retry.setId("map-retry-" + trackId);
                section.add(message, retry);
            }
        }
    }

    private void draw(VerticalLayout section, Long trackId, TrackMapDto map, ProductionMapDrawing.Frame frame) {
        String trackName = names.trackName(trackId);
        Span summary = new Span(ProductionFormats.join(
                map.executionPackageId() == null ? null : "Paquete: " + names.packageName(map.executionPackageId()),
                count(map.poles().size(), "poste", "postes"), count(map.spans().size(), "vano", "vanos"),
                count(map.wireRuns().size(), "canton", "cantones"), map.devices().isEmpty() ? null : count(map.devices().size(), "equipo", "equipos")));
        summary.setId("map-summary-" + trackId);
        HorizontalLayout stages = new HorizontalLayout();
        stages.setId("map-stages-" + trackId);
        stages.getStyle().set("flex-wrap", "wrap");
        Span total = new Span("Avance de la via: " + (map.ratio() == null ? "—" : ProductionFormats.percent(map.ratio())));
        total.setId("map-total-" + trackId);
        total.getStyle().set("font-weight", "600");
        stages.add(box(total, map.ratio()));
        for (TrackMapDto.Stage stage : map.stages()) {
            Span label = new Span(stage.stage() == null ? "" : stage.stage().label());
            label.getStyle().set("font-weight", "500");
            stages.add(box(label, stage.ratio()));
        }
        section.add(summary, stages);
        if (map.poles().isEmpty() && map.wireRuns().isEmpty()) {
            section.add(new Span("Esta via no tiene postes ni cantones que dibujar."));
        } else {
            Div holder = new Div(new Svg(ProductionMapDrawing.svg("Mapa de produccion de " + trackName, map, "production-map-sleepers-" + trackId, frame)));
            holder.setId("map-drawing-" + trackId);
            holder.getStyle().set("overflow-x", "auto").set("max-width", "100%").set("border", "1px solid var(--lumo-contrast-20pct)")
                    .set("border-radius", "8px").set("padding", "8px").set("box-sizing", "border-box");
            section.add(holder);
        }
        section.add(wireRuns(trackId, map));
    }

    private static VerticalLayout box(Span label, java.math.BigDecimal ratio) {
        VerticalLayout box = new VerticalLayout(label, ProgressView.bar(ratio));
        box.setPadding(false);
        box.setSpacing(false);
        box.setWidth(null);
        return box;
    }

    /** Los cantones del mapa con las cifras del servicio: su avance, como esta y las actividades de tendido que le faltan. */
    private static Grid<TrackMapDto.WireRun> wireRuns(Long trackId, TrackMapDto map) {
        Grid<TrackMapDto.WireRun> grid = new Grid<>();
        grid.setId("map-wire-runs-grid-" + trackId);
        grid.addColumn(TrackMapDto.WireRun::code).setHeader("Canton").setKey("code").setAutoWidth(true);
        grid.addColumn(run -> WireSystem.orDefault(run.system()).label()).setHeader("Sistema").setKey("system").setAutoWidth(true);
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
