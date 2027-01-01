package com.alejandro.mtobackoffice.ui.maintenance.overview;

import com.alejandro.mtobackoffice.client.dto.maintenance.overview.MapQuery;
import com.alejandro.mtobackoffice.ui.dashboard.DashboardPeriod;
import com.alejandro.mtobackoffice.ui.dashboard.PeriodOptions;
import com.alejandro.mtobackoffice.ui.support.QueryValues;
import com.vaadin.flow.router.QueryParameters;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Lo que se mira en el mapa: de que paquete y de que vias, en que periodo, con que vista y lo que se busca en el. Viaja en la
 * URL, igual en las dos aplicaciones.
 *
 * @param packages de que paquete; sin decirlo en la URL, el mapa se abre por el primero
 */
public record MapSelection(PackageChoice packages, List<Long> trackIds, View view, DashboardPeriod period, MapFilters filters) {

    static final String PACKAGE_PARAMETER = "executionPackageId";
    static final String TRACK_PARAMETER = "trackId";
    static final String VIEW_PARAMETER = "view";
    /** «Todos los paquetes» en la URL. */
    static final String ALL_PACKAGES = "all";
    static final String GEO_VIEW = "geo";
    /** Los del panel de mantenimiento: el enlace de uno a otro lleva el mismo. */
    static final PeriodOptions PERIODS = PeriodOptions.YEARLY;

    public enum View {
        TRACKS("Vias"), GEO("Cartografico");

        private final String label;

        View(String label) {
            this.label = label;
        }

        public String label() {
            return label;
        }
    }

    /** Uno, todos, o el que toque. */
    public sealed interface PackageChoice {

        /** El de la URL sin paquete: se elige el primero. */
        record Unsaid() implements PackageChoice {
        }

        record All() implements PackageChoice {
        }

        record One(Long id) implements PackageChoice {
        }

        static PackageChoice of(Long id) {
            return id == null ? new All() : new One(id);
        }

        /** El id que se pide al servicio; nulo, todos. */
        default Long id() {
            return this instanceof One(Long id) ? id : null;
        }
    }

    public MapSelection {
        trackIds = List.copyOf(trackIds);
    }

    static MapSelection read(QueryParameters parameters) {
        QueryValues query = new QueryValues(parameters);
        PackageChoice packages = query.text(PACKAGE_PARAMETER).filter(ALL_PACKAGES::equals).<PackageChoice>map(all -> new PackageChoice.All())
                .or(() -> query.id(PACKAGE_PARAMETER).map(PackageChoice.One::new)).orElseGet(PackageChoice.Unsaid::new);
        View view = query.text(VIEW_PARAMETER).filter(GEO_VIEW::equals).map(geo -> View.GEO).orElse(View.TRACKS);
        return new MapSelection(packages, query.ids(TRACK_PARAMETER), view, DashboardPeriod.read(query, PERIODS), MapFilters.read(query));
    }

    /** El mapa de un paquete, o de una via, sin buscar nada: para enlazarlo desde el panel con su mismo periodo. */
    static MapSelection of(Long packageId, Long trackId, DashboardPeriod period) {
        return new MapSelection(packageId == null ? new PackageChoice.Unsaid() : new PackageChoice.One(packageId),
                trackId == null ? List.of() : List.of(trackId), View.TRACKS, period, MapFilters.NONE);
    }

    public QueryParameters parameters() {
        Map<String, Object> values = new LinkedHashMap<>();
        values.put(PACKAGE_PARAMETER, switch (packages) {
            case PackageChoice.Unsaid unsaid -> null;
            case PackageChoice.All all -> ALL_PACKAGES;
            case PackageChoice.One(Long id) -> id;
        });
        values.put(TRACK_PARAMETER, trackIds);
        values.put(VIEW_PARAMETER, view == View.GEO ? GEO_VIEW : null);
        values.putAll(filters.parameters());
        values.putAll(period.parameters(PERIODS));
        return QueryValues.of(values);
    }

    /** La misma, con su paquete ya decidido: unas vias sin paquete son de cualquiera, y sin nada, el primero. */
    MapSelection openingAt(Long firstPackage) {
        if (!(packages instanceof PackageChoice.Unsaid)) {
            return this;
        }
        return new MapSelection(PackageChoice.of(trackIds.isEmpty() ? firstPackage : null), trackIds, view, period, filters);
    }

    /** Otro paquete olvida sus vias y su estacion. */
    MapSelection of(PackageChoice next) {
        return new MapSelection(next, List.of(), view, period, filters.atStation(null));
    }

    MapSelection onTracks(List<Long> next) {
        return new MapSelection(packages, next, view, period, filters);
    }

    MapSelection as(View next) {
        return new MapSelection(packages, trackIds, next, period, filters);
    }

    MapSelection in(DashboardPeriod next) {
        return new MapSelection(packages, trackIds, view, next, filters);
    }

    MapSelection looking(MapFilters next) {
        return new MapSelection(packages, trackIds, view, period, next);
    }

    /** Lo que se pide al servicio, siendo hoy ese dia. */
    MapQuery query(LocalDate today) {
        DashboardPeriod days = period.on(today);
        return new MapQuery(packages.id(), trackIds, days.from(), days.to(), filters.stationId(), filters.types(), filters.states(),
                filters.severities(), filters.defects(), filters.fromKp(), filters.toKp());
    }
}
