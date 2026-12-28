package com.alejandro.mtobackoffice.client.production;

import com.alejandro.mtobackoffice.client.configuration.MasterFilters;
import com.alejandro.mtobackoffice.client.dto.MergePatch;
import com.alejandro.mtobackoffice.client.dto.PageResponse;
import com.alejandro.mtobackoffice.client.dto.RevisionDto;
import com.alejandro.mtobackoffice.client.dto.production.WireRunDto;
import com.alejandro.mtobackoffice.client.dto.production.WireRunProposalDto;
import com.alejandro.mtobackoffice.client.dto.production.WireSystem;
import com.alejandro.mtobackoffice.client.dto.production.WireRunRequest;
import com.alejandro.mtobackoffice.client.dto.production.WireRunUpdateRequest;
import com.alejandro.mtobackoffice.client.dto.production.WireRunsFromProposalsDto;
import com.alejandro.mtobackoffice.client.dto.production.WireRunsFromProposalsRequest;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.service.annotation.DeleteExchange;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.HttpExchange;
import org.springframework.web.service.annotation.PatchExchange;
import org.springframework.web.service.annotation.PostExchange;

import java.util.List;
import java.util.UUID;

/**
 * Los cantones de mto-production: el tramo de hilo entre dos anclajes de una via, sobre el que se miden en
 * metros el tendido, el pendolado y la regulacion. Escribirlos pide {@code production-supervise} y
 * {@code production-write}; borrarlos, {@code production-delete}, y el que tiene avance no se borra (409
 * {@code PRG-001}): se desactiva.
 */
@HttpExchange("/api/production/wire-runs")
public interface WireRunClient {

    List<String> BY_TRACK = List.of("trackId,asc", "startKp,asc");

    @GetExchange
    PageResponse<WireRunDto> search(@RequestParam(value = "search", required = false) String search,
                                    @RequestParam(value = "trackId", required = false) Long trackId,
                                    @RequestParam(value = "enabled", required = false) Boolean enabled,
                                    @RequestParam("page") int page, @RequestParam("size") int size, @RequestParam("sort") List<String> sort);

    /** Por via y kp si no se pide otro orden, y el id para desempatar al final. */
    default PageResponse<WireRunDto> find(String search, Long trackId, Boolean enabled, int page, int size, List<String> sort) {
        return search(search == null || search.isBlank() ? null : search.trim(), trackId, enabled, page, size,
                MasterFilters.withTieBreak(sort == null || sort.isEmpty() ? BY_TRACK : sort, MasterFilters.BY_ID));
    }

    /** Los activos de una via, enteros: lo que se ofrece al registrar metros. */
    default List<WireRunDto> enabledOnTrack(Long trackId) {
        return find(null, trackId, true, 0, 200, List.of()).content();
    }

    /** 201; 409 {@code WRN-409} si el codigo ya existe en esa via. */
    @PostExchange
    WireRunDto create(@RequestBody WireRunRequest request);

    @PatchExchange(value = "/{id}", contentType = MergePatch.MEDIA_TYPE)
    WireRunDto update(@PathVariable("id") UUID id, @RequestBody MergePatch<WireRunUpdateRequest> patch);

    @DeleteExchange("/{id}")
    void delete(@PathVariable("id") UUID id);

    /**
     * Los que saldrian de una via: los tramos de catenaria rigida, de solape a solape, y los demas entre sus anclajes,
     * del {@code system} que se diga (flexible, si no viaja, o tranviaria). Con un codigo de anclaje, solo los perfiles
     * que lo llevan, del sistema que sea.
     */
    @GetExchange("/proposals")
    List<WireRunProposalDto> proposals(@RequestParam("trackId") Long trackId, @RequestParam(value = "anchorageCode", required = false) String anchorageCode,
                                       @RequestParam(value = "system", required = false) WireSystem system);

    /** Da de alta de una vez los propuestos de unas vias sin ningun canton de catenaria; los que traen un aviso no se crean. */
    @PostExchange("/proposals")
    WireRunsFromProposalsDto createFromProposals(@RequestBody WireRunsFromProposalsRequest request);

    @GetExchange("/{id}/revisions")
    PageResponse<RevisionDto<WireRunDto>> revisions(@PathVariable("id") UUID id, @RequestParam("page") int page, @RequestParam("size") int size);
}
