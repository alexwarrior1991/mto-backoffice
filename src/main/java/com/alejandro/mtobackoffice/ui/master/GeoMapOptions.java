package com.alejandro.mtobackoffice.ui.master;

import com.alejandro.mtobackoffice.client.dto.master.KpFormat;
import com.alejandro.mtobackoffice.client.dto.master.TrackAccessPointKind;
import com.alejandro.mtobackoffice.client.dto.master.TracksMapDto;
import com.alejandro.mtobackoffice.configuration.vaadin.MapProperties;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/** Las opciones de un {@link GeoMap} que no dependen de lo que se pinte en el: sus textos, sus KP, sus accesos y sus teselas. */
public final class GeoMapOptions {

    static final String NO_PROGRESS = "Sin datos de obra";
    static final String NO_COORDINATES = "Sin coordenadas";
    static final String LOADING = "Cargando…";

    /** Lo que dice el mapa, sin tildes como el resto de esta aplicacion (el nucleo de mto-frontend las lleva). */
    public static final Map<String, String> TEXTS = texts();

    private GeoMapOptions() {
    }

    /** La seleccion: cuando cambia, el mapa se vuelve a encuadrar. */
    public static String fitKey(Long packageId, List<Long> trackIds) {
        return (packageId == null ? "" : packageId) + "|" + trackIds.stream().map(String::valueOf).collect(Collectors.joining(","));
    }

    public static GeoMap.Tiles tiles(MapProperties properties) {
        return new GeoMap.Tiles(properties.tiles().orElse(null), properties.attribution().orElse(null));
    }

    /** Cada KP de la respuesta dicho en km+m. */
    public static Map<String, String> kpTexts(TracksMapDto response) {
        Map<String, String> texts = new LinkedHashMap<>();
        Stream.concat(response.tracks().stream().flatMap(track -> track.poles().stream()).map(TracksMapDto.Pole::kp),
                        response.accessPoints().stream().map(TracksMapDto.AccessPoint::kp))
                .filter(Objects::nonNull).forEach(kp -> texts.putIfAbsent(kp, KpFormat.format(kp)));
        return texts;
    }

    /** El nombre de cada tipo de acceso a via de la respuesta. */
    public static Map<String, String> kindLabels(TracksMapDto response) {
        Map<String, String> labels = new LinkedHashMap<>();
        response.accessPoints().stream().map(TracksMapDto.AccessPoint::kind).filter(Objects::nonNull)
                .forEach(kind -> labels.putIfAbsent(kind, TrackAccessPointKind.labelOf(kind)));
        return labels;
    }

    private static Map<String, String> texts() {
        Map<String, String> texts = new LinkedHashMap<>();
        texts.put("catenary", "Catenaria (un color por via)");
        texts.put("pole", "Poste");
        texts.put("accessPoint", "Acceso a via");
        texts.put("noProgress", NO_PROGRESS);
        texts.put("noCoordinates", NO_COORDINATES);
        texts.put("loading", LOADING);
        texts.put("code", "Codigo");
        texts.put("kp", "KP");
        texts.put("track", "Via");
        texts.put("executionPackage", "Paquete");
        texts.put("poleType", "Tipo de poste");
        texts.put("latitude", "Latitud");
        texts.put("longitude", "Longitud");
        texts.put("progress", "Estado de obra");
        texts.put("disabled", "Desactivado en el maestro");
        texts.put("sheet", "Ficha");
        texts.put("productionMap", "Mapa de produccion");
        texts.put("legend", "Leyenda");
        texts.put("zoomIn", "Acercar");
        texts.put("zoomOut", "Alejar");
        texts.put("close", "Cerrar");
        return Collections.unmodifiableMap(texts);
    }
}
