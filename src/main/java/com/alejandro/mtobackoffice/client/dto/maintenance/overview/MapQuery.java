package com.alejandro.mtobackoffice.client.dto.maintenance.overview;

import com.alejandro.mtobackoffice.client.dto.maintenance.CatenaryAssetType;
import com.alejandro.mtobackoffice.client.dto.maintenance.DefectSeverity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * De que se pide el mapa y lo que se busca en el. Los filtros no quitan nada: cada cosa vuelve diciendo si casa. Una lista
 * vacia es no buscar por eso.
 */
public record MapQuery(Long executionPackageId, List<Long> trackIds, LocalDate from, LocalDate to, Long stationId,
                       List<CatenaryAssetType> assetTypes, List<CheckState> states, List<DefectSeverity> severities,
                       DefectSituation defects, BigDecimal fromKp, BigDecimal toKp) {

    public MapQuery {
        trackIds = List.copyOf(trackIds);
        assetTypes = List.copyOf(assetTypes);
        states = List.copyOf(states);
        severities = List.copyOf(severities);
    }
}
