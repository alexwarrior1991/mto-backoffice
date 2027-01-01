package com.alejandro.mtobackoffice.ui.maintenance.overview;

import com.alejandro.mtobackoffice.client.dto.maintenance.CatenaryAssetType;
import com.alejandro.mtobackoffice.client.dto.maintenance.DefectSeverity;
import com.alejandro.mtobackoffice.client.dto.maintenance.overview.CheckState;
import com.alejandro.mtobackoffice.client.dto.maintenance.overview.DefectSituation;
import com.alejandro.mtobackoffice.ui.support.QueryValues;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Lo que se busca en el mapa. Nada desaparece: lo que no casa se atenua. Una lista vacia, o algo nulo, es no buscar por eso.
 */
public record MapFilters(Long stationId, List<CatenaryAssetType> types, List<CheckState> states, List<DefectSeverity> severities,
                         DefectSituation defects, BigDecimal fromKp, BigDecimal toKp) {

    public static final MapFilters NONE = new MapFilters(null, List.of(), List.of(), List.of(), null, null, null);

    /** Lo que se revisa. Un tramo de via no: se revisan sus perfiles. */
    static final List<CatenaryAssetType> CHECKED_TYPES =
            List.of(CatenaryAssetType.PROFILE, CatenaryAssetType.DISCONNECTOR, CatenaryAssetType.SECTION_INSULATOR);
    /** De la mas grave a la mas leve, que es como se leen. */
    static final List<DefectSeverity> SEVERITIES = List.of(DefectSeverity.CRITICAL, DefectSeverity.HIGH, DefectSeverity.MEDIUM, DefectSeverity.LOW);

    private static final String STATION = "stationId";
    private static final String TYPE = "assetType";
    private static final String STATE = "state";
    private static final String SEVERITY = "severity";
    private static final String DEFECTS = "defects";
    private static final String FROM_KP = "fromKp";
    private static final String TO_KP = "toKp";

    public MapFilters {
        types = List.copyOf(types);
        states = List.copyOf(states);
        severities = List.copyOf(severities);
    }

    static MapFilters read(QueryValues query) {
        return new MapFilters(query.id(STATION).orElse(null), query.values(TYPE, CHECKED_TYPES), query.values(STATE, CheckState.selectable()),
                query.values(SEVERITY, SEVERITIES), query.values(DEFECTS, Arrays.asList(DefectSituation.values())).stream().findFirst().orElse(null),
                query.kp(FROM_KP).orElse(null), query.kp(TO_KP).orElse(null));
    }

    Map<String, Object> parameters() {
        Map<String, Object> values = new LinkedHashMap<>();
        values.put(STATION, stationId);
        values.put(TYPE, types);
        values.put(STATE, states);
        values.put(SEVERITY, severities);
        values.put(DEFECTS, defects);
        values.put(FROM_KP, fromKp);
        values.put(TO_KP, toKp);
        return values;
    }

    MapFilters atStation(Long next) {
        return new MapFilters(next, types, states, severities, defects, fromKp, toKp);
    }

    MapFilters ofTypes(List<CatenaryAssetType> next) {
        return new MapFilters(stationId, next, states, severities, defects, fromKp, toKp);
    }

    MapFilters inStates(List<CheckState> next) {
        return new MapFilters(stationId, types, next, severities, defects, fromKp, toKp);
    }

    MapFilters ofSeverities(List<DefectSeverity> next) {
        return new MapFilters(stationId, types, states, next, defects, fromKp, toKp);
    }

    MapFilters withDefects(DefectSituation next) {
        return new MapFilters(stationId, types, states, severities, next, fromKp, toKp);
    }

    MapFilters between(BigDecimal nextFrom, BigDecimal nextTo) {
        return new MapFilters(stationId, types, states, severities, defects, nextFrom, nextTo);
    }

    /** Si se busca algo: entonces lo que no casa se atenua, y se ofrece quitarlo todo. */
    boolean any() {
        return !equals(NONE);
    }
}
