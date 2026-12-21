package com.alejandro.mtobackoffice.client.production;

import com.alejandro.mtobackoffice.client.dto.production.FleetVehicleDto;
import com.alejandro.mtobackoffice.client.dto.MergePatch;
import com.alejandro.mtobackoffice.client.dto.PageResponse;
import com.alejandro.mtobackoffice.client.dto.RevisionDto;
import com.alejandro.mtobackoffice.client.dto.production.ActivityDto;
import com.alejandro.mtobackoffice.client.dto.production.ActivityUpdateRequest;
import com.alejandro.mtobackoffice.client.dto.production.ProductionTeamDto;
import com.alejandro.mtobackoffice.client.dto.production.TargetDto;
import com.alejandro.mtobackoffice.client.dto.production.TargetRequest;
import com.alejandro.mtobackoffice.client.dto.production.WorkElementDto;
import com.alejandro.mtobackoffice.client.dto.production.WorkElementType;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.service.annotation.DeleteExchange;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.HttpExchange;
import org.springframework.web.service.annotation.PatchExchange;
import org.springframework.web.service.annotation.PutExchange;

import java.util.List;

/**
 * Lo que rodea a los partes en mto-production: el catalogo de actividades (se cambia por su codigo, con
 * {@code production-supervise} y {@code production-write}), los objetivos por paquete y actividad, y lo que
 * llega de fuera y solo se lee: los equipos de construccion (mto-resources) y los elementos que hay que
 * construir (mto-configuration).
 */
@HttpExchange("/api/production")
public interface ProductionCatalogClient {

    List<String> PHYSICAL_ORDER = List.of("trackId,asc", "orderInTrack,asc", "kp,asc", "id,asc");

    /** El catalogo entero, en su orden de montaje. */
    @GetExchange("/activities")
    List<ActivityDto> activities();

    @PatchExchange(value = "/activities/{code}", contentType = MergePatch.MEDIA_TYPE)
    ActivityDto updateActivity(@PathVariable("code") String code, @RequestBody MergePatch<ActivityUpdateRequest> patch);

    @GetExchange("/activities/{code}/revisions")
    PageResponse<RevisionDto<ActivityDto>> activityRevisions(@PathVariable("code") String code, @RequestParam("page") int page,
                                                             @RequestParam("size") int size);

    @GetExchange("/targets")
    List<TargetDto> targets(@RequestParam(value = "executionPackageId", required = false) Long executionPackageId);

    @PutExchange("/targets/{executionPackageId}/{activityCode}")
    TargetDto putTarget(@PathVariable("executionPackageId") Long executionPackageId, @PathVariable("activityCode") String activityCode,
                        @RequestBody TargetRequest request);

    /** Quita el objetivo ({@code production-delete}): 204. */
    @DeleteExchange("/targets/{executionPackageId}/{activityCode}")
    void removeTarget(@PathVariable("executionPackageId") Long executionPackageId, @PathVariable("activityCode") String activityCode);

    @GetExchange("/teams")
    List<ProductionTeamDto> teams(@RequestParam(value = "active", required = false) Boolean active,
                                  @RequestParam(value = "executionPackageId", required = false) Long executionPackageId);

    /**
     * La flota que mto-production guarda de mto-resources, entera y por codigo; con {@code active}, solo la
     * activa. Un servicio anterior no tiene la ruta: 404.
     */
    @GetExchange("/vehicles")
    List<FleetVehicleDto> vehicles(@RequestParam(value = "active", required = false) Boolean active);

    @GetExchange("/elements")
    PageResponse<WorkElementDto> elements(@RequestParam(value = "type", required = false) WorkElementType type,
                                          @RequestParam(value = "trackId", required = false) Long trackId,
                                          @RequestParam(value = "executionPackageId", required = false) Long executionPackageId,
                                          @RequestParam(value = "enabled", required = false) Boolean enabled,
                                          @RequestParam("page") int page, @RequestParam("size") int size,
                                          @RequestParam("sort") List<String> sort);

    /** Los elementos activos de un tipo en una via de un paquete, enteros y en el orden fisico: lo que se ofrece al registrar. */
    int ELEMENTS_PAGE = 500;

    default List<WorkElementDto> enabledOnTrack(WorkElementType type, Long trackId, Long executionPackageId) {
        // Pagina a pagina hasta que una no llega llena: una via larga tiene mas elementos de los que caben en una, y el
        // que no se ofreciera no se podria registrar desde ningun otro sitio.
        List<WorkElementDto> all = new java.util.ArrayList<>();
        for (int page = 0; ; page++) {
            List<WorkElementDto> content = elements(type, trackId, executionPackageId, true, page, ELEMENTS_PAGE, PHYSICAL_ORDER).content();
            all.addAll(content);
            if (content.size() < ELEMENTS_PAGE) {
                return all;
            }
        }
    }
}
