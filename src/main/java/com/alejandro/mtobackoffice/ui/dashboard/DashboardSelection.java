package com.alejandro.mtobackoffice.ui.dashboard;

import com.alejandro.mtobackoffice.client.dto.DashboardQuery;
import com.alejandro.mtobackoffice.ui.support.QueryValues;
import com.vaadin.flow.router.QueryParameters;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Lo que se mira en un panel: todo, un paquete o una via, y en que periodo. Viaja en la URL, igual en las dos aplicaciones
 * ({@code ui/dashboard/selection.js} de mto-frontend).
 */
public record DashboardSelection(Long packageId, Long trackId, DashboardPeriod period) {

    public static final String PACKAGE_PARAMETER = "executionPackageId";
    public static final String TRACK_PARAMETER = "trackId";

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

    /** Todo, en el periodo de partida. */
    public static DashboardSelection initial(PeriodOptions options) {
        return new DashboardSelection(null, null, options.initial());
    }

    public static DashboardSelection read(QueryParameters parameters, PeriodOptions options) {
        QueryValues query = new QueryValues(parameters);
        return new DashboardSelection(query.id(PACKAGE_PARAMETER).orElse(null), query.id(TRACK_PARAMETER).orElse(null),
                DashboardPeriod.read(query, options));
    }

    public QueryParameters parameters(PeriodOptions options) {
        Map<String, Object> values = new LinkedHashMap<>();
        values.put(PACKAGE_PARAMETER, packageId);
        values.put(TRACK_PARAMETER, trackId);
        values.putAll(period.parameters(options));
        return QueryValues.of(values);
    }

    public Scope scope() {
        if (trackId != null) {
            return Scope.TRACK;
        }
        return packageId != null ? Scope.PACKAGE : Scope.EVERYTHING;
    }

    public DashboardSelection of(Long nextPackage, Long nextTrack) {
        return new DashboardSelection(nextPackage, nextTrack, period);
    }

    public DashboardSelection in(DashboardPeriod nextPeriod) {
        return new DashboardSelection(packageId, trackId, nextPeriod);
    }

    /** Lo que se pide al servicio, siendo hoy ese dia. */
    public DashboardQuery query(LocalDate today) {
        DashboardPeriod days = period.on(today);
        return new DashboardQuery(packageId, trackId, days.from(), days.to());
    }
}
