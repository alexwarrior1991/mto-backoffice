package com.alejandro.mtobackoffice.client.production;

import com.alejandro.mtobackoffice.client.dto.DashboardQuery;
import com.alejandro.mtobackoffice.client.dto.ReportFormat;
import com.alejandro.mtobackoffice.client.dto.production.ProductionDashboardDto;
import com.alejandro.mtobackoffice.client.dto.production.ProgressSummaryDto;
import com.alejandro.mtobackoffice.client.dto.production.TeamPerformanceDto;
import com.alejandro.mtobackoffice.client.dto.production.TrackMapDto;
import com.alejandro.mtobackoffice.client.dto.production.TrackProgressDto;
import com.alejandro.mtobackoffice.client.dto.production.TrackProgressSummaryDto;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.HttpExchange;

import java.time.LocalDate;
import java.util.List;

/**
 * El avance de la obra de mto-production ({@code production-read}). No se guarda: el servicio lo calcula al
 * pedirlo con los partes enviados y aprobados. Aqui no se suma nada.
 */
@HttpExchange("/api/production")
public interface ProgressClient {

    default ProductionDashboardDto dashboard(DashboardQuery query) {
        return dashboard(query.executionPackageId(), query.trackId(), query.from(), query.to());
    }

    default ResponseEntity<byte[]> dashboardFile(DashboardQuery query, ReportFormat format) {
        return dashboardFile(query.executionPackageId(), query.trackId(), query.from(), query.to(), format.parameter());
    }

    /** El panel de la obra; sin dias, la obra entera. */
    @GetExchange("/progress/dashboard")
    ProductionDashboardDto dashboard(@RequestParam(value = "executionPackageId", required = false) Long executionPackageId,
                                     @RequestParam(value = "trackId", required = false) Long trackId,
                                     @RequestParam(value = "from", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
                                     @RequestParam(value = "to", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to);

    /** El mismo panel como fichero, en ingles y con sus graficas. */
    @GetExchange("/progress/dashboard")
    ResponseEntity<byte[]> dashboardFile(@RequestParam(value = "executionPackageId", required = false) Long executionPackageId,
                                         @RequestParam(value = "trackId", required = false) Long trackId,
                                         @RequestParam(value = "from", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
                                         @RequestParam(value = "to", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
                                         @RequestParam("format") String format);

    /** El resumen por actividad; sin paquete, toda la obra. */
    @GetExchange("/progress")
    ProgressSummaryDto summary(@RequestParam(value = "executionPackageId", required = false) Long executionPackageId);

    @GetExchange("/progress/tracks")
    List<TrackProgressSummaryDto> byTrack(@RequestParam(value = "executionPackageId", required = false) Long executionPackageId);

    /** Las vias de una estacion (las que tienen en ella algun perfil), con su avance. */
    @GetExchange("/progress/tracks")
    List<TrackProgressSummaryDto> byTrackOfStation(@RequestParam(value = "executionPackageId", required = false) Long executionPackageId,
                                                   @RequestParam("stationId") Long stationId);

    /** La tira de una via: sus elementos en el orden fisico y sus cantones. */
    @GetExchange("/tracks/{trackId}/progress")
    TrackProgressDto track(@PathVariable("trackId") Long trackId);

    /** El mapa de produccion de una via, ya calculado: postes por partes, vanos, equipos y cantones. */
    @GetExchange("/tracks/{trackId}/map")
    TrackMapDto map(@PathVariable("trackId") Long trackId);

    /** Los rendimientos por equipo y actividad. Las fechas llevan {@code @DateTimeFormat}: sin el saldrian con el formato de la maquina. */
    @GetExchange("/progress/teams")
    List<TeamPerformanceDto> teams(@RequestParam(value = "executionPackageId", required = false) Long executionPackageId,
                                   @RequestParam(value = "from", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
                                   @RequestParam(value = "to", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to);
}
