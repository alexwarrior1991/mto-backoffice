package com.alejandro.mtobackoffice.ui.maintenance.overview;

import com.alejandro.mtobackoffice.client.dto.maintenance.overview.DashboardQuery;
import com.vaadin.flow.router.QueryParameters;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

/** Lo que se mira en el panel: toda la obra, un paquete o una via, y en que periodo. Viaja en la URL, igual en las dos aplicaciones. */
public record DashboardSelection(Long packageId, Long trackId, OverviewPeriod period) {

    static final String PACKAGE_PARAMETER = "executionPackageId";
    static final String TRACK_PARAMETER = "trackId";

    /** De que se mira. Sale de lo elegido: no viaja. */
    public enum Scope {
        EVERYTHING("Global"), PACKAGE("Por paquete"), TRACK("Por via");

        private final String label;

        Scope(String label) {
            this.label = label;
        }

        public String label() {
            return label;
        }
    }

    static DashboardSelection read(QueryParameters parameters) {
        QueryValues query = new QueryValues(parameters);
        return new DashboardSelection(query.id(PACKAGE_PARAMETER).orElse(null), query.id(TRACK_PARAMETER).orElse(null), OverviewPeriod.read(query));
    }

    public QueryParameters parameters() {
        Map<String, Object> values = new LinkedHashMap<>();
        values.put(PACKAGE_PARAMETER, packageId);
        values.put(TRACK_PARAMETER, trackId);
        values.putAll(period.parameters());
        return QueryValues.of(values);
    }

    Scope scope() {
        if (trackId != null) {
            return Scope.TRACK;
        }
        return packageId != null ? Scope.PACKAGE : Scope.EVERYTHING;
    }

    DashboardSelection of(Long nextPackage, Long nextTrack) {
        return new DashboardSelection(nextPackage, nextTrack, period);
    }

    DashboardSelection in(OverviewPeriod nextPeriod) {
        return new DashboardSelection(packageId, trackId, nextPeriod);
    }

    /** Lo que se pide al servicio, siendo hoy ese dia. */
    DashboardQuery query(LocalDate today) {
        OverviewPeriod days = period.on(today);
        return new DashboardQuery(packageId, trackId, days.from(), days.to());
    }
}
