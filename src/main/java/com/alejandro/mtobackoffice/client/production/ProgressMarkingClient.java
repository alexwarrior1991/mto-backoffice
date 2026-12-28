package com.alejandro.mtobackoffice.client.production;

import com.alejandro.mtobackoffice.client.dto.PageResponse;
import com.alejandro.mtobackoffice.client.dto.production.MarkingDto;
import com.alejandro.mtobackoffice.client.dto.production.MarkingRequest;
import com.alejandro.mtobackoffice.client.dto.production.MarkingResultDto;
import com.alejandro.mtobackoffice.client.dto.production.MarkingStatusDto;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.HttpExchange;
import org.springframework.web.service.annotation.PostExchange;

import java.util.List;
import java.util.UUID;

/**
 * El avance puesto a mano, sin parte diario: lo que ya estaba hecho antes de la aplicacion. Se lee con
 * {@code production-read} y se escribe con {@code production-supervise} y {@code production-write}. Marcar solo rellena lo
 * que falta y desmarcar solo quita lo puesto a mano: pedir lo mismo dos veces no hace nada la segunda.
 */
@HttpExchange("/api/production/progress/markings")
public interface ProgressMarkingClient {

    /** Sin vias, todas las del paquete. */
    @GetExchange("/status")
    MarkingStatusDto status(@RequestParam("executionPackageId") Long executionPackageId,
                            @RequestParam(value = "trackId", required = false) List<Long> trackIds);

    @PostExchange
    MarkingResultDto mark(@RequestBody MarkingRequest request);

    @PostExchange("/clear")
    MarkingResultDto clear(@RequestBody MarkingRequest request);

    /** Lo mas reciente primero: el orden es del servicio y no se elige. */
    @GetExchange
    PageResponse<MarkingDto> search(@RequestParam("executionPackageId") Long executionPackageId, @RequestParam("page") int page,
                                    @RequestParam("size") int size);

    /** 409 {@code PRG-001} si ya estaba deshecha; 404 {@code PMK-404} si no existe. */
    @PostExchange("/{id}/undo")
    MarkingDto undo(@PathVariable("id") UUID id);
}
