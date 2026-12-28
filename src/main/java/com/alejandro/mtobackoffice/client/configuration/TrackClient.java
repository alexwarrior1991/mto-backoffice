package com.alejandro.mtobackoffice.client.configuration;

import com.alejandro.mtobackoffice.client.dto.master.TrackDto;
import org.springframework.http.ResponseEntity;
import org.springframework.web.service.annotation.HttpExchange;
import com.alejandro.mtobackoffice.client.dto.master.TrackSchematicDto;
import com.alejandro.mtobackoffice.client.dto.master.TracksMapDto;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.service.annotation.DeleteExchange;
import org.springframework.web.service.annotation.GetExchange;

import java.util.List;

/**
 * Las vias: los endpoints de {@link MasterClient} y, ademas, el esquema de una via, el mapa
 * cartografico de la catenaria y su borrado entero.
 */
@HttpExchange("/api/configuration/tracks")
public interface TrackClient extends MasterClient<TrackDto> {

    /**
     * El esquema de la via en una llamada: la proyeccion que el servicio cachea con lo justo para
     * dibujarla (README_API.md §6 de mto-configuration). Un 404 es una via que no existe.
     */
    @GetExchange("/{id}/schematic")
    TrackSchematicDto schematic(@PathVariable("id") Long id);

    /**
     * El mapa cartografico de la catenaria en una llamada ({@code GET /tracks/map}, con {@code config-read} y
     * cacheado como el esquema): las vias del filtro con algun perfil y, de cada una, sus postes con coordenadas
     * en el orden fisico, y los puntos de acceso a via que las tienen. Sin paquete ni vias, toda la obra; lo que
     * no se dice no viaja, y las vias viajan como {@code trackId} repetido ({@code ?trackId=7&trackId=8}).
     *
     * @param executionPackageId el paquete, o {@code null}
     * @param trackIds           las vias; {@code null} (o vacia) son todas las del filtro
     */
    @GetExchange("/map")
    TracksMapDto map(@RequestParam(value = "executionPackageId", required = false) Long executionPackageId,
                     @RequestParam(value = "trackId", required = false) List<Long> trackIds);

    /**
     * Ese mapa como fichero KML, para Google Earth ({@code GET /tracks/map/kml}, con {@code config-read}): la
     * misma seleccion, con su {@code Content-Disposition} ({@code catenaria-<paquete>.kml}). Lo hace el servicio,
     * asi que las dos aplicaciones bajan lo mismo. Sin ningun poste situado es un documento sin vias: la
     * pantalla no lo ofrece entonces.
     */
    @GetExchange("/map/kml")
    ResponseEntity<byte[]> mapKml(@RequestParam(value = "executionPackageId", required = false) Long executionPackageId,
                                  @RequestParam(value = "trackId", required = false) List<Long> trackIds);

    /**
     * Borra la via entera ({@code cascade=true}, con {@code config-delete} como el borrado normal): la
     * via con sus perfiles (y sus mensulas y brazos), sus seccionadores, sus aisladores (y sus agujas)
     * y sus puntos de acceso, en una sola transaccion. No toca nada de otra via: si algo de otra via la
     * usa, 409 {@code BUS-002} con su detalle y no se borra nada. Con miles de perfiles tarda varios
     * segundos. {@link #delete} no cambia: sin parametro, y con algo colgando es ese mismo 409.
     */
    @DeleteExchange("/{id}?cascade=true")
    void deleteWhole(@PathVariable("id") Long id);
}
