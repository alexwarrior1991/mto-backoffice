package com.alejandro.mtobackoffice.ui.maintenance.overview;

import com.alejandro.mtobackoffice.client.dto.maintenance.CatenaryAssetType;
import com.alejandro.mtobackoffice.client.dto.maintenance.overview.CheckState;
import com.alejandro.mtobackoffice.client.dto.maintenance.overview.MaintenanceMapDto;
import com.alejandro.mtobackoffice.client.dto.master.KpFormat;
import com.alejandro.mtobackoffice.client.dto.master.TracksMapDto;
import com.alejandro.mtobackoffice.configuration.vaadin.MapProperties;
import com.alejandro.mtobackoffice.ui.dashboard.DashboardTexts;
import com.alejandro.mtobackoffice.ui.dashboard.PlaceNames;
import com.alejandro.mtobackoffice.ui.maintenance.MaintenanceRoutes;
import com.alejandro.mtobackoffice.ui.master.GeoMap;
import com.alejandro.mtobackoffice.ui.master.GeoMapMaintenance;
import com.alejandro.mtobackoffice.ui.master.GeoMapOptions;
import com.alejandro.mtobackoffice.ui.master.GeoMapView;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.html.Aside;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.ListItem;
import com.vaadin.flow.component.html.NativeButton;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.html.UnorderedList;
import com.vaadin.flow.component.icon.VaadinIcon;

import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * El mantenimiento sobre el mapa de verdad: el mapa cartografico de Infraestructura (los postes con coordenadas de
 * mto-configuration, con el mismo nucleo de dibujo) con cada poste del color de su revision, sus equipos y sus defectos. La
 * lista de la derecha encuadra una via y, como alli, es lo que llega con el teclado.
 */
class MaintenanceGeoPanel extends Div {

    private static final Map<String, String> TEXTS = Map.ofEntries(
            Map.entry("state", "Revision"), Map.entry("lastChecked", "Ultima revision"), Map.entry("due", "Proxima"), Map.entry("never", "Nunca"),
            Map.entry("openDefects", "Defectos abiertos"), Map.entry("resolvedDefects", "Defectos resueltos"), Map.entry("none", "Ninguno"),
            Map.entry("open", "Abierto"), Map.entry("resolved", "Resuelto"), Map.entry("openDefect", "Defecto abierto"),
            Map.entry("resolvedDefect", "Defecto resuelto"), Map.entry("equipment", "Seccionador o aislador"),
            Map.entry("noState", "Sin datos de mantenimiento"));

    /** Un poste situado, para buscarlo. */
    record PoleItem(Long id, String label) {
    }

    private final MaintenanceMapDto maintenance;
    private final TracksMapDto coordinates;
    private final GeoMap map = new GeoMap();

    /**
     * @param coordinates lo que responde {@code GET /tracks/map} de mto-configuration, con algun poste situado
     * @param fitKey      la seleccion: cuando cambia, el mapa se vuelve a encuadrar
     * @param openSheet   abre la ficha de un perfil
     */
    MaintenanceGeoPanel(MaintenanceMapDto maintenance, TracksMapDto coordinates, String fitKey, MapProperties tiles, Consumer<Long> openSheet) {
        this.maintenance = maintenance;
        this.coordinates = coordinates;
        addClassNames("mto-geomap-layout", "mto-ov-geomap");
        // Dentro de este ambito, el elemento del mapa resalta la via de la fila por la que se pasa (mto-geo-map.js).
        getElement().setAttribute("data-geomap-scope", "");
        map.setId("map-geo");
        map.getElement().setAttribute("aria-label", "Mapa del mantenimiento");
        map.setResponse(coordinates);
        map.setOptions(new GeoMap.Options(GeoMap.COLOR_BY_PROGRESS, fitKey, GeoMapOptions.tiles(tiles), GeoMapOptions.TEXTS, null, null,
                GeoMapOptions.kpTexts(coordinates), GeoMapOptions.kindLabels(coordinates), null));
        map.setMaintenance(new GeoMapMaintenance(maintenance, states(), severities(), kinds(), MaintenanceRoutes.DEFECTS, TEXTS, "dia", "dias"));
        map.addOpenSheetListener(open -> {
            if (open.profileId() != null) {
                openSheet.accept(open.profileId());
            }
        });
        map.addFollowLinkListener(link -> UI.getCurrent().navigate(link.href()));
        add(map, aside());
    }

    private static Map<String, GeoMap.State> states() {
        return byName(CheckState.selectable(), state -> new GeoMap.State(state.label(), OverviewColors.of(state)));
    }

    private static Map<String, GeoMapMaintenance.Severity> severities() {
        return byName(MapFilters.SEVERITIES,
                severity -> new GeoMapMaintenance.Severity(severity.label(), OverviewColors.of(severity), OverviewColors.inkOn(severity)));
    }

    private static Map<String, String> kinds() {
        return byName(Arrays.asList(CatenaryAssetType.values()), CatenaryAssetType::label);
    }

    /** En su orden, que es el de la leyenda. */
    private static <E extends Enum<E>, T> Map<String, T> byName(Collection<E> values, Function<E, T> shown) {
        return values.stream().collect(Collectors.toMap(Enum::name, shown, (first, repeated) -> first, LinkedHashMap::new));
    }

    // --- La lista de vias ---------------------------------------------------------------------------------

    private Component aside() {
        Span summary = new Span(GeoMapView.summary(coordinates));
        summary.setId("map-geo-summary");
        summary.addClassName("mto-geomap-summary");
        Button fit = new Button("Ajustar", VaadinIcon.EXPAND_SQUARE.create(), click -> map.fitAll());
        fit.setId("map-geo-fit");
        fit.addThemeVariants(ButtonVariant.LUMO_SMALL);
        Div head = new Div(summary, fit);
        head.addClassName("mto-ov-heading");
        Aside aside = new Aside(head, search(), rows());
        aside.addClassName("mto-geomap-aside");
        aside.getElement().setAttribute("aria-label", "Vias del mapa");
        return aside;
    }

    private ComboBox<PoleItem> search() {
        ComboBox<PoleItem> search = new ComboBox<>();
        search.setId("map-geo-search");
        search.setAriaLabel("Buscar un poste");
        search.setPlaceholder("Buscar un poste…");
        search.setWidthFull();
        search.setItemLabelGenerator(PoleItem::label);
        search.setItems(coordinates.tracks().stream().flatMap(track -> track.poles().stream().filter(TracksMapDto.Pole::hasCoordinates)
                .map(pole -> new PoleItem(pole.id(), String.join(" · ", pole.code() == null ? "#" + pole.id() : pole.code(), KpFormat.format(pole.kp()),
                        PlaceNames.trackText(track.id(), track.name()))))).toList());
        search.addValueChangeListener(change -> {
            if (change.getValue() != null) {
                map.openPole(change.getValue().id());
                search.clear();
            }
        });
        return search;
    }

    /** Las vias con algun poste situado y, detras y atenuadas, las demas. */
    private UnorderedList rows() {
        Map<Long, MaintenanceMapDto.Track> checked = maintenance.tracks().stream().filter(track -> track.trackId() != null)
                .collect(Collectors.toMap(MaintenanceMapDto.Track::trackId, Function.identity(), (first, repeated) -> first));
        UnorderedList rows = new UnorderedList();
        rows.addClassName("mto-geomap-tracks");
        rows.getElement().setAttribute("aria-label", "Vias");
        coordinates.tracks().stream().sorted(Comparator.comparing(track -> !isLocated(track))).map(track -> row(track, checked.get(track.id())))
                .forEach(rows::add);
        return rows;
    }

    private static boolean isLocated(TracksMapDto.Track track) {
        return track.poles().stream().anyMatch(TracksMapDto.Pole::hasCoordinates);
    }

    /** Una via: cuanto lleva revisado y sus defectos abiertos. Sin postes situados, atenuada y sin hacer nada. */
    private ListItem row(TracksMapDto.Track track, MaintenanceMapDto.Track checked) {
        boolean located = isLocated(track);
        Span text = new Span(styled(PlaceNames.trackText(track.id(), track.name()), "mto-geomap-track-name"));
        text.addClassName("mto-geomap-track-text");
        if (track.executionPackageName() != null) {
            text.add(styled(track.executionPackageName(), "mto-geomap-track-package"));
        }
        long open = checked == null ? 0 : checked.figures().openDefects();
        text.add(styled(located ? DashboardTexts.count(open, "defecto abierto", "defectos abiertos") : GeoMapView.NO_COORDINATES, "mto-geomap-track-count"));
        ListItem item = new ListItem();
        item.addClassName("mto-geomap-track");
        item.getElement().setAttribute("data-located", String.valueOf(located));
        if (!located) {
            item.add(text);
            return item;
        }
        NativeButton fit = new NativeButton();
        fit.setId("map-geo-fit-" + track.id());
        fit.addClassName("mto-geomap-track-button");
        fit.getElement().setAttribute("type", "button");
        fit.getElement().setAttribute("title", "Encuadrar esta via en el mapa");
        fit.getElement().setAttribute("data-geomap-track", String.valueOf(track.id()));
        fit.add(text, styled(DashboardTexts.percent(checked == null ? null : checked.ratio()), "mto-geomap-track-progress"));
        fit.addClickListener(click -> map.fitTrack(track.id()));
        item.add(fit);
        return item;
    }

    private static Span styled(String text, String className) {
        Span span = new Span(text);
        span.addClassName(className);
        return span;
    }
}
