package com.alejandro.mtobackoffice.ui.master;

import com.alejandro.mtobackoffice.client.configuration.BusinessEntityClient;
import com.alejandro.mtobackoffice.client.configuration.ExecutionPackageClient;
import com.alejandro.mtobackoffice.client.configuration.ProfileClient;
import com.alejandro.mtobackoffice.client.configuration.StationClient;
import com.alejandro.mtobackoffice.client.configuration.TrackClient;
import com.alejandro.mtobackoffice.client.dto.master.KpFormat;
import com.alejandro.mtobackoffice.client.dto.master.TrackAccessPointKind;
import com.alejandro.mtobackoffice.client.dto.master.TracksMapDto;
import com.alejandro.mtobackoffice.client.dto.production.MapState;
import com.alejandro.mtobackoffice.client.dto.production.TrackMapDto;
import com.alejandro.mtobackoffice.client.error.BackofficeApiException;
import com.alejandro.mtobackoffice.client.production.ProgressClient;
import com.alejandro.mtobackoffice.configuration.security.CurrentPrincipal;
import com.alejandro.mtobackoffice.configuration.security.ProductionRoles;
import com.alejandro.mtobackoffice.configuration.security.SecurityRoles;
import com.alejandro.mtobackoffice.configuration.vaadin.MapProperties;
import com.alejandro.mtobackoffice.ui.MainLayout;
import com.alejandro.mtobackoffice.ui.production.ProductionFormats;
import com.alejandro.mtobackoffice.ui.production.ProductionMapDrawing;
import com.alejandro.mtobackoffice.ui.production.ProductionMapView;
import com.alejandro.mtobackoffice.ui.production.ProductionRoutes;
import com.alejandro.mtobackoffice.ui.support.LimitedExecutor;
import com.alejandro.mtobackoffice.ui.support.Downloads;
import com.alejandro.mtobackoffice.ui.support.UiErrors;
import com.vaadin.flow.component.DetachEvent;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.UIDetachedException;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.combobox.MultiSelectComboBox;
import com.vaadin.flow.component.html.Aside;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.ListItem;
import com.vaadin.flow.component.html.NativeButton;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.html.UnorderedList;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.radiobutton.RadioButtonGroup;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.Menu;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.QueryParameters;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouterLink;
import com.vaadin.flow.spring.security.AuthenticationContext;
import jakarta.annotation.security.RolesAllowed;
import org.springframework.beans.factory.annotation.Qualifier;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.Executor;
import java.util.concurrent.RejectedExecutionException;
import java.util.stream.Collectors;

/**
 * El mapa cartografico de la catenaria, como {@code GeoMapPage} de mto-frontend: los postes que tienen coordenadas,
 * unidos via a via (el trayecto de la catenaria), de un paquete, de unas vias o de toda la obra, con un color por
 * via o con el estado de obra de mto-production («Avance», solo con {@code production-read}). Lo que hay, en que
 * orden y donde se corta la linea lo dice mto-configuration ({@code GET /tracks/map}); como esta cada poste y cada
 * vano, mto-production (el mapa de produccion de cada via). Aqui solo se dibuja, y el dibujo es el de mto-frontend
 * ({@link GeoMap}).
 *
 * <p>La seleccion viaja en la URL ({@code ?executionPackageId=4&trackId=7,8&color=progress}), para que «Abrir en
 * mto-frontend» lleve al mismo mapa. Cambiar de paquete olvida las vias elegidas; otro color no vuelve a pedir el
 * mapa. «Actualizar» lo vuelve a pedir; no se sondea.</p>
 *
 * <p>La lista de vias de la derecha es lo que llega con el teclado: su fila encuadra la via y, enfocada o con el
 * raton encima, la resalta; «Buscar un poste» lleva a uno y abre su popup, con su ficha y su mapa de produccion.
 * Los recuentos son los del servicio.</p>
 *
 * <p>Por avance, el mapa de produccion de cada via con algun poste situado se pide en un hilo de fondo, como mucho
 * {@link #MAX_PROGRESS_REQUESTS} a la vez ({@link LimitedExecutor}), con el principal de la persona
 * ({@code CurrentPrincipal.callAs}); cada via se repinta al llegar la suya ({@code UI.access()}), y la que falla se
 * queda «Sin datos de obra», sin aviso.</p>
 */
@Route(value = GeoMapView.ROUTE, layout = MainLayout.class)
@PageTitle("Mapa")
@Menu(title = "Mapa", order = 17, icon = "vaadin:globe")
@RolesAllowed(SecurityRoles.CONFIG_READ)
public class GeoMapView extends VerticalLayout implements BeforeEnterObserver {

    private static final org.slf4j.Logger LOG = org.slf4j.LoggerFactory.getLogger(GeoMapView.class);

    public static final String ROUTE = MasterView.ROUTE_PREFIX + "/mapa";
    public static final String PACKAGE_PARAMETER = "executionPackageId";
    public static final String TRACK_PARAMETER = "trackId";
    public static final String COLOR_PARAMETER = "color";
    /** Cuantos mapas de produccion se piden a la vez como mucho. */
    public static final int MAX_PROGRESS_REQUESTS = 4;

    public static final String NO_COORDINATES_NOTICE = "Ningun poste de esta seleccion tiene coordenadas todavia. Se ponen en "
            + "Infraestructura > Perfiles (latitud y longitud) o al importar el maestro.";
    public static final String NO_TRACKS = "Ninguna via de esta seleccion tiene perfiles.";
    public static final String NO_PROGRESS = "Sin datos de obra";
    public static final String NO_COORDINATES = "Sin coordenadas";

    /** Por que no se ofrece el KML: lo dice el boton, deshabilitado. */
    public static final String NO_KML_HINT = "Sin postes con coordenadas: no hay nada que descargar";
    public static final String LOADING = "Cargando…";

    /**
     * Los diez colores de «Por via», por el orden de la via en la respuesta y en ciclo: los de {@code TRACK_PALETTE}
     * de {@code geoMapModel.js}, con los que el navegador pinta las lineas. Aqui pintan la muestra de cada fila.
     */
    public static final List<String> TRACK_PALETTE = List.of("#1b7f5c", "#1c7ed6", "#e8590c", "#9c36b5", "#e03131", "#0c8599", "#f08c00",
            "#5f3dc4", "#2b8a3e", "#c2255c");

    /** Lo que no casa con produccion: gris, a trazos y el poste hueco, con su borde mas oscuro. */
    static final GeoMap.State NO_STATE = new GeoMap.State(NO_PROGRESS, ProductionMapDrawing.NONE.stroke(), "#868e96");

    /** Los estados de obra con su nombre y su color: los del mapa de produccion (su trazo), en el orden de la leyenda. */
    static final Map<String, GeoMap.State> STATES = states();

    /** Lo que dice el mapa, sin tildes como el resto de esta aplicacion (el nucleo de mto-frontend las lleva). */
    static final Map<String, String> TEXTS = texts();

    private final TrackClient tracksClient;
    private final ProfileClient profiles;
    private final ProgressClient progressClient;
    private final ReferenceCatalog catalog;
    private final MapProperties mapProperties;
    private final boolean readsProduction;
    private final Executor background;

    private final ComboBox<RefItem> executionPackage;
    private final MultiSelectComboBox<RefItem> tracks;
    private final RadioButtonGroup<String> color = new RadioButtonGroup<>("Color");
    private final Checkbox accessPoints = new Checkbox("Accesos a via", true);
    private final Button fit = new Button("Ajustar", VaadinIcon.EXPAND_SQUARE.create());
    /** Donde va «Descargar KML»: el enlace, o el boton deshabilitado si no hay nada situado. */
    private final Span kml = new Span();
    private final VerticalLayout content = new VerticalLayout();
    private final UnorderedList rows = new UnorderedList();

    /** Mientras se ponen los valores que llegaron en la URL, los controles no navegan. */
    private boolean applying;
    private Long packageId;
    private List<Long> trackIds = List.of();
    private boolean byProgress;
    /** Lo leido para la seleccion de ahora; nulo si no se ha podido leer. */
    private TracksMapDto response;
    private GeoMap map;
    /** Por id de via, su mapa de produccion: pidiendose, leido o fallido. */
    private final Map<Long, GeoMap.Progress> progress = new LinkedHashMap<>();
    /** Por id de via, lo que cambia de su fila con el avance: se actualiza en su sitio, sin rehacer la lista. */
    private final Map<Long, RowParts> rowParts = new LinkedHashMap<>();
    /** Cambia con cada lectura del mapa y al salir: lo que llega de una anterior no se pinta. */
    private volatile int generation;

    public GeoMapView(TrackClient tracksClient, ProfileClient profiles, ExecutionPackageClient packages, StationClient stations,
                      BusinessEntityClient companies, ProgressClient progressClient, AuthenticationContext authentication,
                      MapProperties mapProperties, @Qualifier("applicationTaskExecutor") Executor taskExecutor) {
        this.tracksClient = tracksClient;
        this.profiles = profiles;
        this.progressClient = progressClient;
        this.catalog = new ReferenceCatalog(packages, stations, tracksClient, companies);
        this.mapProperties = mapProperties;
        this.readsProduction = authentication.hasRole(ProductionRoles.PRODUCTION_READ);
        this.background = new LimitedExecutor(taskExecutor, MAX_PROGRESS_REQUESTS);
        setSizeFull();

        executionPackage = Pickers.reference("Paquete", catalog.packages());
        executionPackage.setId("geo-map-package");
        executionPackage.setPlaceholder("Toda la obra");
        // Otro paquete olvida las vias elegidas.
        executionPackage.addValueChangeListener(change -> {
            if (!applying) {
                go(change.getValue() == null ? null : change.getValue().id(), List.of(), byProgress);
            }
        });
        tracks = Pickers.references("Vias", List.of());
        tracks.setId("geo-map-tracks");
        tracks.setPlaceholder("Todas");
        tracks.setWidth("16em");
        tracks.addValueChangeListener(change -> {
            if (!applying) {
                // En el orden en que estaban, y las nuevas detras.
                List<Long> next = new ArrayList<>(trackIds.stream().filter(id -> change.getValue().stream().anyMatch(item -> id.equals(item.id()))).toList());
                change.getValue().stream().map(RefItem::id).filter(id -> !next.contains(id)).forEach(next::add);
                go(packageId, next, byProgress);
            }
        });
        color.setId("geo-map-color");
        color.setItems(GeoMap.COLOR_BY_TRACK, GeoMap.COLOR_BY_PROGRESS);
        color.setItemLabelGenerator(value -> GeoMap.COLOR_BY_PROGRESS.equals(value) ? "Avance" : "Por via");
        color.setValue(GeoMap.COLOR_BY_TRACK);
        color.addValueChangeListener(change -> {
            if (!applying && change.getValue() != null) {
                go(packageId, trackIds, GeoMap.COLOR_BY_PROGRESS.equals(change.getValue()));
            }
        });
        accessPoints.setId("geo-map-access-points");
        accessPoints.addValueChangeListener(change -> {
            if (map != null) {
                map.setShowAccessPoints(Boolean.TRUE.equals(change.getValue()));
            }
        });
        fit.setId("geo-map-fit");
        fit.setTooltipText("Encuadrar todos los postes");
        fit.addClickListener(click -> {
            if (map != null) {
                map.fitAll();
            }
        });
        Button refresh = new Button("Actualizar", VaadinIcon.REFRESH.create(), click -> load());
        refresh.setId("geo-map-refresh");

        HorizontalLayout toolbar = new HorizontalLayout(executionPackage, tracks);
        // «Avance» es de mto-production: sin production-read no existe.
        if (readsProduction) {
            toolbar.add(color);
        }
        toolbar.add(accessPoints, fit, refresh, kml);
        offerKml();
        toolbar.setAlignItems(FlexComponent.Alignment.BASELINE);
        toolbar.getStyle().set("flex-wrap", "wrap");
        content.setPadding(false);
        content.setWidthFull();
        rows.addClassName("mto-geomap-tracks");
        rows.setId("geo-map-track-list");
        rows.getElement().setAttribute("aria-label", "Vias");
        add(new H2("Mapa"), toolbar, content);
        // El mapa llena lo que queda de pantalla bajo los filtros (styles.css, .mto-geomap-layout).
        setFlexGrow(1, content);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        QueryParameters query = event.getLocation().getQueryParameters();
        Long requestedPackage = idOf(query.getSingleParameter(PACKAGE_PARAMETER).orElse(null));
        List<Long> requestedTracks = idsOf(query.getSingleParameter(TRACK_PARAMETER).orElse(null));
        boolean sameSelection = response != null && Objects.equals(requestedPackage, packageId) && requestedTracks.equals(trackIds);
        packageId = requestedPackage;
        trackIds = requestedTracks;
        // Sin production-read, color=progress no hace nada.
        byProgress = readsProduction && GeoMap.COLOR_BY_PROGRESS.equals(query.getSingleParameter(COLOR_PARAMETER).orElse(null));
        applyControls();
        if (sameSelection) {
            // Solo cambio el color: el mapa es el mismo y no se vuelve a pedir.
            recolor();
        } else {
            load();
        }
    }

    /** La query del mapa; lo que no se elige no viaja, y el color, solo si es el avance. */
    public static QueryParameters query(Long packageId, List<Long> trackIds, boolean byProgress) {
        Map<String, String> parameters = new LinkedHashMap<>();
        if (packageId != null) {
            parameters.put(PACKAGE_PARAMETER, String.valueOf(packageId));
        }
        if (!trackIds.isEmpty()) {
            parameters.put(TRACK_PARAMETER, trackIds.stream().map(String::valueOf).collect(Collectors.joining(",")));
        }
        if (byProgress) {
            parameters.put(COLOR_PARAMETER, GeoMap.COLOR_BY_PROGRESS);
        }
        return QueryParameters.simple(parameters);
    }

    private void go(Long nextPackage, List<Long> nextTracks, boolean nextByProgress) {
        UI.getCurrent().navigate(GeoMapView.class, query(nextPackage, nextTracks, nextByProgress));
    }

    /** Un id que llega en la URL: un entero de hasta 15 cifras (lo que la SPA guarda exacto), o nada. */
    private static Long idOf(String value) {
        return Optional.ofNullable(value).map(String::trim).filter(text -> text.matches("\\d{1,15}")).map(Long::valueOf).orElse(null);
    }

    /** Las vias de la URL, «7,8»: sin repetir y en su orden. */
    private static List<Long> idsOf(String value) {
        Set<Long> ids = new LinkedHashSet<>();
        for (String part : value == null ? new String[0] : value.split(",")) {
            Long id = idOf(part);
            if (id != null) {
                ids.add(id);
            }
        }
        return List.copyOf(ids);
    }

    /** Pone en los controles la seleccion de la URL, sin que naveguen. */
    private void applyControls() {
        List<RefItem> options = new ArrayList<>(packageId == null ? catalog.tracks() : catalog.tracksIn(packageId));
        for (Long id : trackIds) {
            if (options.stream().noneMatch(option -> id.equals(option.id()))) {
                options.add(new RefItem(id, catalog.trackName(id)));
            }
        }
        applying = true;
        try {
            // Nunca se lee como vacio un paquete que no se sabe nombrar: se quedaria fuera de la URL siguiente.
            RefItem chosen = packageId == null ? null : catalog.packageRef(packageId).orElse(new RefItem(packageId, "#" + packageId));
            if (chosen != null && catalog.packageRef(packageId).isEmpty()) {
                List<RefItem> packages = new ArrayList<>(catalog.packages());
                packages.add(chosen);
                executionPackage.setItems(packages);
            }
            executionPackage.setValue(chosen);
            tracks.setItems(options);
            tracks.setValue(options.stream().filter(option -> trackIds.contains(option.id())).collect(Collectors.toCollection(LinkedHashSet::new)));
            color.setValue(byProgress ? GeoMap.COLOR_BY_PROGRESS : GeoMap.COLOR_BY_TRACK);
        } finally {
            applying = false;
        }
    }

    /** Pide el mapa de la seleccion y lo pinta; si no llega, se avisa y se dice en su sitio, con «Reintentar». */
    /**
     * «Descargar KML»: el fichero de la seleccion leida, para Google Earth, servido a traves de esta aplicacion
     * como cualquier otro. Solo lleva postes con coordenadas: mientras no hay mapa, o si ninguno esta situado, en
     * su sitio queda el boton deshabilitado, que dice por que.
     */
    private void offerKml() {
        kml.removeAll();
        if (located().isEmpty()) {
            Button disabled = new Button("Descargar KML", VaadinIcon.DOWNLOAD.create());
            disabled.setId("geo-map-kml");
            disabled.setEnabled(false);
            disabled.setTooltipText(NO_KML_HINT);
            kml.add(disabled);
            return;
        }
        Long ofPackage = packageId;
        List<Long> ofTracks = trackIds.isEmpty() ? null : List.copyOf(trackIds);
        kml.add(Downloads.link("geo-map-kml", "Descargar KML", "catenaria.kml", () -> tracksClient.mapKml(ofPackage, ofTracks)));
    }

    private void load() {
        generation++;
        progress.clear();
        map = null;
        content.removeAll();
        fit.setEnabled(false);
        response = null;
        offerKml();
        try {
            TracksMapDto read = tracksClient.map(packageId, trackIds.isEmpty() ? null : trackIds);
            // Un 200 sin cuerpo es un mapa sin nada: se dice «sin vias», no se rompe.
            response = read != null ? read : new TracksMapDto(null, null, null, null);
        } catch (BackofficeApiException failure) {
            response = null;
            UiErrors.show(failure);
            Span message = new Span("No se ha podido leer el mapa: " + UiErrors.message(failure));
            message.setId("geo-map-failure");
            message.getElement().setAttribute("role", "alert");
            Button retry = new Button("Reintentar", VaadinIcon.REFRESH.create(), click -> load());
            retry.setId("geo-map-retry");
            content.add(message, retry);
            return;
        }
        offerKml();
        build();
    }

    /** El mapa (o el aviso de que no hay nada que dibujar) y, a su derecha, la lista de vias. */
    private void build() {
        Div layout = new Div();
        layout.addClassName("mto-geomap-layout");
        // Dentro de este ambito, el elemento del mapa resalta la via de la fila por la que se pasa (mto-geo-map.js).
        layout.getElement().setAttribute("data-geomap-scope", "");
        boolean empty = located().isEmpty();
        if (empty) {
            Div notice = new Div();
            notice.setId("geo-map-empty");
            notice.addClassName("mto-geomap-empty");
            notice.getElement().setAttribute("role", "note");
            Span title = new Span(NO_COORDINATES);
            title.addClassName("mto-geomap-empty-title");
            notice.add(title, new Span(NO_COORDINATES_NOTICE));
            layout.add(notice);
        } else {
            map = new GeoMap();
            map.setId("geo-map");
            map.setShowAccessPoints(Boolean.TRUE.equals(accessPoints.getValue()));
            map.setResponse(response);
            map.setOptions(options());
            map.addOpenSheetListener(open -> openSheet(open.profileId()));
            map.addOpenProductionMapListener(open -> {
                if (readsProduction && open.trackId() != null) {
                    UI.getCurrent().navigate(ProductionMapView.class, ProductionMapView.query(open.executionPackageId(), open.trackId()));
                }
            });
            layout.add(map);
        }
        fit.setEnabled(!empty);

        Aside aside = new Aside();
        aside.addClassName("mto-geomap-aside");
        aside.getElement().setAttribute("aria-label", "Vias del mapa");
        Span summary = new Span(summary(response));
        summary.setId("geo-map-summary");
        summary.addClassName("mto-geomap-summary");
        summary.getElement().setAttribute("aria-label", "Resumen del mapa");
        aside.add(summary);
        if (!empty) {
            aside.add(search());
        }
        aside.add(rows);
        if (response.tracks().isEmpty()) {
            Span none = new Span(NO_TRACKS);
            none.setId("geo-map-no-tracks");
            none.addClassName("mto-geomap-note");
            aside.add(none);
        }
        layout.add(aside);
        content.add(layout);
        renderRows();
        if (byProgress) {
            requestProgress();
        }
    }

    /** Otro color sobre el mismo mapa: cambian sus opciones y la lista, y por avance se pide lo que falte. */
    private void recolor() {
        if (map != null) {
            map.setOptions(options());
        }
        renderRows();
        if (byProgress) {
            requestProgress();
        }
    }

    /** «Buscar un poste»: lo lleva al mapa y abre su popup. Se vacia al elegir, para buscar otro. */
    private ComboBox<PoleItem> search() {
        ComboBox<PoleItem> search = new ComboBox<>();
        search.setId("geo-map-search");
        search.setAriaLabel("Buscar un poste");
        search.setPlaceholder("Buscar un poste…");
        search.setClearButtonVisible(true);
        search.setWidthFull();
        search.setItemLabelGenerator(PoleItem::label);
        search.setItems(poleItems());
        search.addValueChangeListener(change -> {
            if (change.getValue() != null) {
                if (map != null) {
                    map.openPole(change.getValue().id());
                }
                search.clear();
            }
        });
        return search;
    }

    /** Un poste situado en el desplegable: «P-01 · 17+525 · TRACK 1», lo mismo que dice su tooltip en el mapa. */
    public record PoleItem(Long id, String label) {
    }

    private List<PoleItem> poleItems() {
        List<PoleItem> items = new ArrayList<>();
        for (TracksMapDto.Track track : located()) {
            for (TracksMapDto.Pole pole : track.poles()) {
                if (pole.hasCoordinates()) {
                    String code = pole.code() == null ? "#" + pole.id() : pole.code();
                    items.add(new PoleItem(pole.id(), ProductionFormats.join(code, KpFormat.format(pole.kp()), nameOf(track))));
                }
            }
        }
        return items;
    }

    private void openSheet(Long profileId) {
        if (profileId != null) {
            new ProfileSheetDialog(profiles, catalog, profileId).open();
        }
    }

    // --- La lista de vias ---------------------------------------------------------------------------------

    /** Las vias con algun poste situado, en el orden de la respuesta. */
    private List<TracksMapDto.Track> located() {
        return response == null ? List.of() : response.tracks().stream().filter(track -> locatedIn(track) > 0).toList();
    }

    private static int locatedIn(TracksMapDto.Track track) {
        return (int) track.poles().stream().filter(TracksMapDto.Pole::hasCoordinates).count();
    }

    private static String nameOf(TracksMapDto.Track track) {
        return track.name() == null ? "#" + track.id() : track.name();
    }

    /**
     * Una fila por via: las que no tienen ningun poste situado, al final y atenuadas. Rehace la lista entera: al
     * leer el mapa y al cambiar de color; el avance de una via que llega solo toca su fila ({@link #updateRow}).
     */
    private void renderRows() {
        rows.removeAll();
        rowParts.clear();
        if (response == null) {
            return;
        }
        List<TracksMapDto.Track> all = response.tracks();
        for (int index = 0; index < all.size(); index++) {
            if (locatedIn(all.get(index)) > 0) {
                rows.add(row(all.get(index), index));
            }
        }
        for (int index = 0; index < all.size(); index++) {
            if (locatedIn(all.get(index)) == 0) {
                rows.add(row(all.get(index), index));
            }
        }
    }

    /**
     * Una via en la lista: su muestra de color, su nombre, su paquete, cuantos postes tiene situados y, por avance,
     * su porcentaje. Pulsarla encuadra la via; pasar por ella o enfocarla la resalta (lo hace el elemento del mapa,
     * por {@code data-geomap-track}). La que no tiene ningun poste situado va atenuada y no hace nada.
     */
    private ListItem row(TracksMapDto.Track track, int index) {
        int located = locatedIn(track);
        boolean hasCoordinates = located > 0;

        Span swatch = new Span();
        swatch.addClassName("mto-geomap-track-swatch");
        swatch.getElement().setAttribute("aria-hidden", "true");
        Span text = new Span();
        text.addClassName("mto-geomap-track-text");
        Span name = new Span(nameOf(track));
        name.addClassName("mto-geomap-track-name");
        text.add(name);
        if (track.executionPackageName() != null) {
            Span packageName = new Span(track.executionPackageName());
            packageName.addClassName("mto-geomap-track-package");
            text.add(packageName);
        }
        Span count = new Span(hasCoordinates ? polesOf(located, track.profiles() == null ? located : track.profiles()) : NO_COORDINATES);
        count.addClassName("mto-geomap-track-count");
        text.add(count);

        ListItem item = new ListItem();
        item.setId("geo-map-track-" + track.id());
        item.addClassName("mto-geomap-track");
        item.getElement().setAttribute("data-located", String.valueOf(hasCoordinates));
        if (!hasCoordinates) {
            swatch.getStyle().set("background", "transparent");
            item.add(swatch, text);
            return item;
        }
        NativeButton button = new NativeButton();
        button.setId("geo-map-fit-" + track.id());
        button.addClassName("mto-geomap-track-button");
        button.getElement().setAttribute("type", "button");
        button.getElement().setAttribute("title", "Encuadrar esta via en el mapa");
        button.getElement().setAttribute("data-geomap-track", String.valueOf(track.id()));
        button.add(swatch, text);
        RowParts parts = new RowParts(index, swatch, text, button);
        rowParts.put(track.id(), parts);
        paintProgress(track.id(), parts);
        button.addClickListener(click -> {
            if (map != null) {
                map.fitTrack(track.id());
            }
        });
        item.add(button);
        if (readsProduction) {
            RouterLink production = new RouterLink(ProductionMapView.class);
            production.setQueryParameters(ProductionMapView.query(track.executionPackageId(), track.id()));
            production.setId("geo-map-production-" + track.id());
            production.addClassName("mto-geomap-track-link");
            production.getElement().setAttribute("aria-label", "Mapa de produccion de " + nameOf(track));
            production.getElement().setAttribute("title", "Mapa de produccion");
            production.add(VaadinIcon.MAP_MARKER.create());
            item.add(production);
        }
        return item;
    }

    /** Lo que el avance cambia en la fila de una via con postes situados, y donde va. */
    private static final class RowParts {
        private final int index;
        private final Span swatch;
        private final Span text;
        private final NativeButton button;
        /** El porcentaje o la nota («Cargando…», «Sin datos de obra») que la fila ensena ahora, si ensena algo. */
        private Span shown;

        private RowParts(int index, Span swatch, Span text, NativeButton button) {
            this.index = index;
            this.swatch = swatch;
            this.text = text;
            this.button = button;
        }
    }

    /** El avance de una via que llega: solo cambia su fila, y las demas (y el foco que tengan) se quedan como estan. */
    private void updateRow(Long trackId) {
        RowParts parts = rowParts.get(trackId);
        if (parts != null) {
            paintProgress(trackId, parts);
        }
    }

    /** La muestra y el avance de una fila: por via, su color; por avance, su porcentaje o lo que se dice mientras no lo hay. */
    private void paintProgress(Long trackId, RowParts parts) {
        GeoMap.Progress state = byProgress ? progress.getOrDefault(trackId, GeoMap.Progress.LOADING) : null;
        BigDecimal ratio = state != null && state.map() != null ? state.map().ratio() : null;
        parts.swatch.getStyle().set("background", state == null ? trackColor(parts.index) : progressColor(ratio));
        if (parts.shown != null) {
            parts.shown.removeFromParent();
            parts.shown = null;
        }
        if (state == null) {
            return;
        }
        // El porcentaje va a la derecha; mientras llega, o si no hay datos de obra, se dice debajo.
        if (ratio != null) {
            parts.shown = new Span(ProductionFormats.percent(ratio));
            parts.shown.addClassName("mto-geomap-track-progress");
            parts.button.add(parts.shown);
        } else {
            parts.shown = new Span(GeoMap.PROGRESS_LOADING.equals(state.status()) ? LOADING : NO_PROGRESS);
            parts.shown.addClassName("mto-geomap-track-note");
            parts.text.add(parts.shown);
        }
    }

    /** El color de una via por su puesto en la respuesta. */
    public static String trackColor(int index) {
        return TRACK_PALETTE.get(Math.floorMod(index, TRACK_PALETTE.size()));
    }

    /** La muestra de una via por avance: gris mientras no hay datos, y despues el color del estado de la via entera. */
    private static String progressColor(BigDecimal ratio) {
        if (ratio == null) {
            return NO_STATE.color();
        }
        MapState state = ratio.compareTo(BigDecimal.ONE) >= 0 ? MapState.DONE : ratio.signum() > 0 ? MapState.IN_PROGRESS : MapState.PENDING;
        return STATES.get(state.name()).color();
    }

    /** «118 de 120 postes». */
    public static String polesOf(int located, int profiles) {
        return thousands(located) + " de " + thousands(profiles) + (profiles == 1 ? " poste" : " postes");
    }

    /** «12 vias · 873 de 2.400 postes situados»: los recuentos del servicio y, si no los dice, lo que trae. */
    public static String summary(TracksMapDto response) {
        int tracks = response.tracks().size();
        int located = response.located() != null ? response.located() : response.tracks().stream().mapToInt(GeoMapView::locatedIn).sum();
        int profiles = response.profiles() != null ? response.profiles()
                : response.tracks().stream().mapToInt(track -> track.profiles() == null ? locatedIn(track) : track.profiles()).sum();
        return thousands(tracks) + (tracks == 1 ? " via" : " vias") + " · " + thousands(located) + " de " + thousands(profiles)
                + (profiles == 1 ? " poste situado" : " postes situados");
    }

    /** «2.400»: los miles con punto, tambien en un numero de cuatro cifras. */
    static String thousands(int value) {
        return String.valueOf(value).replaceAll("\\B(?=(\\d{3})+(?!\\d))", ".");
    }

    // --- El avance ----------------------------------------------------------------------------------------

    /**
     * Pide el mapa de produccion de cada via con algun poste situado que aun no lo tenga, en hilos de fondo y como
     * mucho {@link #MAX_PROGRESS_REQUESTS} a la vez. Cada una se pinta cuando llega.
     */
    private void requestProgress() {
        UI ui = UI.getCurrent();
        String principal = CurrentPrincipal.name().orElse(null);
        int requestedFor = generation;
        for (TracksMapDto.Track track : located()) {
            Long trackId = track.id();
            GeoMap.Progress known = progress.get(trackId);
            if (known != null && !GeoMap.PROGRESS_ERROR.equals(known.status())) {
                continue;
            }
            progress.put(trackId, GeoMap.Progress.LOADING);
            if (map != null) {
                map.setTrackProgress(trackId, GeoMap.Progress.LOADING);
            }
            try {
                background.execute(() -> fetchProgress(ui, principal, trackId, requestedFor));
            } catch (RejectedExecutionException rejected) {
                // No se ha podido ni pedir (el executor ya no admite tareas): la via se queda «Sin datos de obra»,
                // y se vuelve a pedir la proxima vez, en vez de «Cargando…» para siempre.
                LOG.debug("No se ha podido pedir el mapa de produccion de la via {}", trackId, rejected);
                progress.put(trackId, GeoMap.Progress.ERROR);
                if (map != null) {
                    map.setTrackProgress(trackId, GeoMap.Progress.ERROR);
                }
            }
        }
        renderRows();
    }

    /** En su hilo de fondo: pide el mapa de produccion de una via y lo lleva a la pantalla, si sigue siendo la misma lectura. */
    private void fetchProgress(UI ui, String principal, Long trackId, int requestedFor) {
        // Otra lectura del mapa, o la pantalla cerrada: lo que esperaba su turno ya no se pide.
        if (requestedFor != generation) {
            return;
        }
        GeoMap.Progress read = readProgress(principal, trackId);
        try {
            ui.access(() -> {
                if (requestedFor == generation) {
                    showProgress(trackId, read);
                }
            });
        } catch (UIDetachedException closed) {
            // La pantalla se cerro mientras se pedia: nada que pintar.
        }
    }

    /** El mapa de produccion de una via, en nombre de la persona; si falla, la via se queda sin datos y no se avisa. */
    private GeoMap.Progress readProgress(String principal, Long trackId) {
        try {
            TrackMapDto read = principal == null ? progressClient.map(trackId) : CurrentPrincipal.callAs(principal, () -> progressClient.map(trackId));
            return read == null ? GeoMap.Progress.ERROR : GeoMap.Progress.ready(productionMap(read));
        } catch (RuntimeException failure) {
            // No se avisa (la via se queda «Sin datos de obra»), pero se apunta: el fallo de la API ya lo dice su
            // cliente, y uno de lectura (una respuesta que no se sabe leer) solo se veria aqui.
            LOG.debug("No se ha podido leer el mapa de produccion de la via {}", trackId, failure);
            return GeoMap.Progress.ERROR;
        }
    }

    private void showProgress(Long trackId, GeoMap.Progress read) {
        progress.put(trackId, read);
        if (map != null) {
            map.setTrackProgress(trackId, read);
        }
        updateRow(trackId);
    }

    /** Del mapa de produccion, lo que hace falta para colorear: el codigo, el KP y el estado de cada poste, y el de cada vano. */
    static GeoMap.ProductionMap productionMap(TrackMapDto read) {
        return new GeoMap.ProductionMap(read.ratio(),
                read.poles().stream().map(pole -> new GeoMap.ProductionPole(pole.code(), pole.kp(), stateOf(pole.state()))).toList(),
                read.spans().stream().map(span -> new GeoMap.ProductionSpan(span.index(), stateOf(span.state()))).toList());
    }

    /** Un estado que esta aplicacion no conoce no viaja: se pinta como «sin datos». */
    private static String stateOf(MapState state) {
        return state == null || state == MapState.UNKNOWN ? null : state.name();
    }

    /** Para los tests: como va el mapa de produccion de cada via. */
    public Map<Long, GeoMap.Progress> progress() {
        return Map.copyOf(progress);
    }

    @Override
    protected void onDetach(DetachEvent detachEvent) {
        // Lo que aun espera su turno no se pide, y lo que llegue ya no se pinta.
        generation++;
        progress.entrySet().removeIf(entry -> GeoMap.PROGRESS_LOADING.equals(entry.getValue().status()));
        super.onDetach(detachEvent);
    }

    // --- Lo que se le pasa al elemento --------------------------------------------------------------------

    private GeoMap.Options options() {
        Map<String, String> kpTexts = new LinkedHashMap<>();
        Map<String, String> kindLabels = new LinkedHashMap<>();
        for (TracksMapDto.Track track : response.tracks()) {
            for (TracksMapDto.Pole pole : track.poles()) {
                if (pole.kp() != null) {
                    kpTexts.putIfAbsent(pole.kp(), KpFormat.format(pole.kp()));
                }
            }
        }
        for (TracksMapDto.AccessPoint point : response.accessPoints()) {
            if (point.kind() != null) {
                kindLabels.putIfAbsent(point.kind(), TrackAccessPointKind.labelOf(point.kind()));
            }
            if (point.kp() != null) {
                kpTexts.putIfAbsent(point.kp(), KpFormat.format(point.kp()));
            }
        }
        String fitKey = (packageId == null ? "" : packageId) + "|" + trackIds.stream().map(String::valueOf).collect(Collectors.joining(","));
        return new GeoMap.Options(byProgress ? GeoMap.COLOR_BY_PROGRESS : GeoMap.COLOR_BY_TRACK, fitKey,
                new GeoMap.Tiles(mapProperties.tiles().orElse(null), mapProperties.attribution().orElse(null)), TEXTS, STATES, NO_STATE,
                kpTexts, kindLabels, readsProduction ? ProductionRoutes.MAP : null);
    }

    private static Map<String, GeoMap.State> states() {
        Map<String, GeoMap.State> states = new LinkedHashMap<>();
        states.put(MapState.DONE.name(), new GeoMap.State(MapState.DONE.label(), ProductionMapDrawing.DONE.stroke()));
        states.put(MapState.IN_PROGRESS.name(), new GeoMap.State(MapState.IN_PROGRESS.label(), ProductionMapDrawing.IN_PROGRESS.stroke()));
        states.put(MapState.PENDING.name(), new GeoMap.State(MapState.PENDING.label(), ProductionMapDrawing.PENDING.stroke()));
        return java.util.Collections.unmodifiableMap(states);
    }

    private static Map<String, String> texts() {
        Map<String, String> texts = new LinkedHashMap<>();
        texts.put("catenary", "Catenaria (un color por via)");
        texts.put("pole", "Poste");
        texts.put("accessPoint", "Acceso a via");
        texts.put("noProgress", NO_PROGRESS);
        texts.put("noCoordinates", NO_COORDINATES);
        texts.put("loading", LOADING);
        texts.put("code", "Codigo");
        texts.put("kp", "KP");
        texts.put("track", "Via");
        texts.put("executionPackage", "Paquete");
        texts.put("poleType", "Tipo de poste");
        texts.put("latitude", "Latitud");
        texts.put("longitude", "Longitud");
        texts.put("progress", "Estado de obra");
        texts.put("disabled", "Desactivado en el maestro");
        texts.put("sheet", "Ficha");
        texts.put("productionMap", "Mapa de produccion");
        texts.put("legend", "Leyenda");
        texts.put("zoomIn", "Acercar");
        texts.put("zoomOut", "Alejar");
        texts.put("close", "Cerrar");
        return java.util.Collections.unmodifiableMap(texts);
    }
}
