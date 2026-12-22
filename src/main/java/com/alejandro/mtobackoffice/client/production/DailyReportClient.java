package com.alejandro.mtobackoffice.client.production;

import com.alejandro.mtobackoffice.client.dto.production.ReportVehiclesRequest;
import com.alejandro.mtobackoffice.client.configuration.MasterFilters;
import com.alejandro.mtobackoffice.client.dto.MergePatch;
import com.alejandro.mtobackoffice.client.dto.PageResponse;
import com.alejandro.mtobackoffice.client.dto.RevisionDto;
import com.alejandro.mtobackoffice.client.dto.production.DailyReportDto;
import com.alejandro.mtobackoffice.client.dto.production.DailyReportRequest;
import com.alejandro.mtobackoffice.client.dto.production.DailyReportSummaryDto;
import com.alejandro.mtobackoffice.client.dto.production.DailyReportUpdateRequest;
import com.alejandro.mtobackoffice.client.dto.production.MaterialUsageDto;
import com.alejandro.mtobackoffice.client.dto.production.MaterialUsageRequest;
import com.alejandro.mtobackoffice.client.dto.production.ProgressEntriesRequest;
import com.alejandro.mtobackoffice.client.dto.production.ProgressEntryDto;
import com.alejandro.mtobackoffice.client.dto.production.RejectRequest;
import com.alejandro.mtobackoffice.client.dto.production.ReportFilter;
import com.alejandro.mtobackoffice.client.dto.production.ReportPeopleRequest;
import com.alejandro.mtobackoffice.client.dto.production.ReportStatus;
import com.alejandro.mtobackoffice.client.dto.production.WorkShift;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.service.annotation.DeleteExchange;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.HttpExchange;
import org.springframework.web.service.annotation.PatchExchange;
import org.springframework.web.service.annotation.PostExchange;
import org.springframework.web.service.annotation.PutExchange;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * Los partes diarios de mto-production. Solo un borrador se edita ({@code production-write}); un parte por
 * equipo, fecha y turno (409 {@code RPT-001}); un elemento se hace una vez por actividad y los metros de un
 * canton no pasan de su longitud (409 {@code PRG-001}); quien figura en un equipo solo escribe los partes de
 * los suyos (403 {@code SCP-403}). Aprobar y rechazar piden ademas {@code production-supervise}. El material
 * gastado sale de mto-stock al enviar el parte; lo que falle queda en su linea y se reintenta con {@code sync}.
 */
@HttpExchange("/api/production/daily-reports")
public interface DailyReportClient {

    List<String> NEWEST_FIRST = List.of("reportDate,desc");
    String BY_ID_DESC = "id,desc";

    @GetExchange
    PageResponse<DailyReportSummaryDto> search(@RequestParam(value = "search", required = false) String search,
                                               @RequestParam(value = "teamId", required = false) UUID teamId,
                                               @RequestParam(value = "executionPackageId", required = false) Long executionPackageId,
                                               @RequestParam(value = "status", required = false) ReportStatus status,
                                               @RequestParam(value = "shift", required = false) WorkShift shift,
                                               @RequestParam(value = "from", required = false)
                                               @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
                                               @RequestParam(value = "to", required = false)
                                               @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
                                               @RequestParam("page") int page, @RequestParam("size") int size,
                                               @RequestParam("sort") List<String> sort);

    /** El mas reciente primero si no se pide otro orden, y el id para desempatar al final. */
    default PageResponse<DailyReportSummaryDto> search(ReportFilter filter, int page, int size, List<String> sort) {
        return search(filter.search(), filter.teamId(), filter.executionPackageId(), filter.status(), filter.shift(), filter.from(), filter.to(),
                page, size, MasterFilters.withTieBreak(sort == null || sort.isEmpty() ? NEWEST_FIRST : sort, BY_ID_DESC));
    }

    @GetExchange("/{id}")
    DailyReportDto findById(@PathVariable("id") UUID id);

    /** 201; 409 {@code RPT-001} si el equipo ya tiene uno de esa fecha y ese turno. */
    @PostExchange
    DailyReportDto create(@RequestBody DailyReportRequest request);

    @PatchExchange(value = "/{id}", contentType = MergePatch.MEDIA_TYPE)
    DailyReportDto update(@PathVariable("id") UUID id, @RequestBody MergePatch<DailyReportUpdateRequest> patch);

    /** Borra un borrador con sus personas y sus lineas ({@code production-delete}): 204. */
    @DeleteExchange("/{id}")
    void delete(@PathVariable("id") UUID id);

    /** Quien trabajo: la lista entera. Devuelve el parte. */
    @PutExchange("/{id}/people")
    DailyReportDto replacePeople(@PathVariable("id") UUID id, @RequestBody ReportPeopleRequest request);

    /** 201 con las lineas creadas, cada una con su {@code warning} si lo hay. */
    /**
     * Los vehiculos con los que se trabajo, la lista entera (puede ir vacia; 20 como mucho). Solo en un
     * borrador (409 {@code RPT-001}); uno repetido, desconocido o retirado es un 400. Devuelve el parte.
     */
    @PutExchange("/{id}/vehicles")
    DailyReportDto replaceVehicles(@PathVariable("id") UUID id, @RequestBody ReportVehiclesRequest request);

    default DailyReportDto replaceVehicles(UUID id, List<UUID> vehicleIds) {
        return replaceVehicles(id, new ReportVehiclesRequest(vehicleIds));
    }

    @PostExchange("/{id}/entries")
    List<ProgressEntryDto> addEntries(@PathVariable("id") UUID id, @RequestBody ProgressEntriesRequest request);

    /** Quitar una linea es {@code production-write}, no {@code production-delete}. */
    @DeleteExchange("/{id}/entries/{entryId}")
    void removeEntry(@PathVariable("id") UUID id, @PathVariable("entryId") UUID entryId);

    /** Apunta en un borrador el material gastado: 201. Nada sale del almacen hasta enviar el parte. */
    @PostExchange("/{id}/materials")
    MaterialUsageDto addMaterial(@PathVariable("id") UUID id, @RequestBody MaterialUsageRequest request);

    /** Quita una linea de material de un borrador; 409 {@code RPT-001} si su material ya salio del almacen. */
    @DeleteExchange("/{id}/materials/{lineId}")
    void removeMaterial(@PathVariable("id") UUID id, @PathVariable("lineId") UUID lineId);

    /** Vuelve a pedir al almacen la salida de una linea. Siempre 200: la linea dice como fue. */
    @PostExchange("/{id}/materials/{lineId}/sync")
    MaterialUsageDto syncMaterial(@PathVariable("id") UUID id, @PathVariable("lineId") UUID lineId);

    @PostExchange("/{id}/submit")
    DailyReportDto submit(@PathVariable("id") UUID id);

    @PostExchange("/{id}/approve")
    DailyReportDto approve(@PathVariable("id") UUID id);

    @PostExchange("/{id}/reject")
    DailyReportDto reject(@PathVariable("id") UUID id, @RequestBody RejectRequest request);

    @GetExchange("/{id}/revisions")
    PageResponse<RevisionDto<DailyReportDto>> revisions(@PathVariable("id") UUID id, @RequestParam("page") int page, @RequestParam("size") int size);
}
