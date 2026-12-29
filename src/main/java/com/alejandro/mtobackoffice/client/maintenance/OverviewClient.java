package com.alejandro.mtobackoffice.client.maintenance;

import com.alejandro.mtobackoffice.client.dto.maintenance.CatenaryAssetType;
import com.alejandro.mtobackoffice.client.dto.maintenance.DefectSeverity;
import com.alejandro.mtobackoffice.client.dto.maintenance.ReportFormat;
import com.alejandro.mtobackoffice.client.dto.maintenance.overview.CheckState;
import com.alejandro.mtobackoffice.client.dto.maintenance.overview.DashboardDto;
import com.alejandro.mtobackoffice.client.dto.maintenance.overview.DashboardQuery;
import com.alejandro.mtobackoffice.client.dto.maintenance.overview.DefectSituation;
import com.alejandro.mtobackoffice.client.dto.maintenance.overview.MaintenanceMapDto;
import com.alejandro.mtobackoffice.client.dto.maintenance.overview.MapQuery;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.format.annotation.DateTimeFormat.ISO;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.HttpExchange;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * El panel y el mapa de mantenimiento: la misma lectura del servicio contada y situada. En JSON, que es lo que se pinta, o
 * como fichero ({@code format=xlsx|pdf}). Se llaman con su consulta ({@link DashboardQuery}, {@link MapQuery}); los metodos con
 * cada parametro son los de la ruta.
 */
@HttpExchange("/api/maintenance/reports")
public interface OverviewClient {

    default DashboardDto dashboard(DashboardQuery query) {
        return dashboard(query.executionPackageId(), query.trackId(), query.from(), query.to());
    }

    default ResponseEntity<byte[]> dashboardFile(DashboardQuery query, ReportFormat format) {
        return dashboardFile(query.executionPackageId(), query.trackId(), query.from(), query.to(), format.parameter());
    }

    default MaintenanceMapDto map(MapQuery query) {
        return map(query.executionPackageId(), query.trackIds(), query.from(), query.to(), query.stationId(), query.assetTypes(), query.states(),
                query.severities(), query.defects(), query.fromKp(), query.toKp());
    }

    default ResponseEntity<byte[]> mapFile(MapQuery query, ReportFormat format) {
        return mapFile(query.executionPackageId(), query.trackIds(), query.from(), query.to(), query.stationId(), query.assetTypes(), query.states(),
                query.severities(), query.defects(), query.fromKp(), query.toKp(), format.parameter());
    }

    @GetExchange("/dashboard")
    DashboardDto dashboard(@RequestParam(value = "executionPackageId", required = false) Long executionPackageId,
                           @RequestParam(value = "trackId", required = false) Long trackId,
                           @RequestParam(value = "from", required = false) @DateTimeFormat(iso = ISO.DATE) LocalDate from,
                           @RequestParam(value = "to", required = false) @DateTimeFormat(iso = ISO.DATE) LocalDate to);

    @GetExchange("/dashboard")
    ResponseEntity<byte[]> dashboardFile(@RequestParam(value = "executionPackageId", required = false) Long executionPackageId,
                                         @RequestParam(value = "trackId", required = false) Long trackId,
                                         @RequestParam(value = "from", required = false) @DateTimeFormat(iso = ISO.DATE) LocalDate from,
                                         @RequestParam(value = "to", required = false) @DateTimeFormat(iso = ISO.DATE) LocalDate to,
                                         @RequestParam("format") String format);

    @GetExchange("/map")
    MaintenanceMapDto map(@RequestParam(value = "executionPackageId", required = false) Long executionPackageId,
                          @RequestParam(value = "trackId", required = false) List<Long> trackIds,
                          @RequestParam(value = "from", required = false) @DateTimeFormat(iso = ISO.DATE) LocalDate from,
                          @RequestParam(value = "to", required = false) @DateTimeFormat(iso = ISO.DATE) LocalDate to,
                          @RequestParam(value = "stationId", required = false) Long stationId,
                          @RequestParam(value = "assetType", required = false) List<CatenaryAssetType> assetTypes,
                          @RequestParam(value = "state", required = false) List<CheckState> states,
                          @RequestParam(value = "severity", required = false) List<DefectSeverity> severities,
                          @RequestParam(value = "defects", required = false) DefectSituation defects,
                          @RequestParam(value = "fromKp", required = false) BigDecimal fromKp,
                          @RequestParam(value = "toKp", required = false) BigDecimal toKp);

    @GetExchange("/map")
    ResponseEntity<byte[]> mapFile(@RequestParam(value = "executionPackageId", required = false) Long executionPackageId,
                                   @RequestParam(value = "trackId", required = false) List<Long> trackIds,
                                   @RequestParam(value = "from", required = false) @DateTimeFormat(iso = ISO.DATE) LocalDate from,
                                   @RequestParam(value = "to", required = false) @DateTimeFormat(iso = ISO.DATE) LocalDate to,
                                   @RequestParam(value = "stationId", required = false) Long stationId,
                                   @RequestParam(value = "assetType", required = false) List<CatenaryAssetType> assetTypes,
                                   @RequestParam(value = "state", required = false) List<CheckState> states,
                                   @RequestParam(value = "severity", required = false) List<DefectSeverity> severities,
                                   @RequestParam(value = "defects", required = false) DefectSituation defects,
                                   @RequestParam(value = "fromKp", required = false) BigDecimal fromKp,
                                   @RequestParam(value = "toKp", required = false) BigDecimal toKp,
                                   @RequestParam("format") String format);
}
