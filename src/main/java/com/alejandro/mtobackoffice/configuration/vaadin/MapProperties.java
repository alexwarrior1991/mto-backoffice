package com.alejandro.mtobackoffice.configuration.vaadin;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;
import java.util.Optional;

/**
 * Las teselas de fondo del mapa cartografico ({@code app.map.*}, Infraestructura &gt; Mapa): opcionales y de cada
 * entorno, con las mismas variables que mto-frontend ({@code MTO_MAP_TILES_URL} y
 * {@code MTO_MAP_TILES_ATTRIBUTION}). Sin ellas, o con una URL que no vale, el mapa se dibuja sobre un fondo liso y
 * el navegador no pide nada fuera de esta aplicacion.
 *
 * @param tilesUrl         una URL XYZ {@code http(s)://host[:puerto]/…{z}/{x}/{y}…}, de un solo host (sin
 *                         {@code {s}}); vacia, o si no es asi, se ignora
 * @param tilesAttribution la atribucion que exige el proveedor de esas teselas, como texto («© OpenStreetMap
 *                         contributors»); solo se ensena con una URL que vale
 */
@ConfigurationProperties(prefix = "app.map")
public record MapProperties(String tilesUrl, String tilesAttribution) {

    private static final List<String> SLOTS = List.of("{z}", "{x}", "{y}");

    /** La URL de las teselas, recortada; vacia si no hay o si no vale. */
    public Optional<String> tiles() {
        if (tilesUrl == null || tilesUrl.isBlank()) {
            return Optional.empty();
        }
        String trimmed = tilesUrl.trim();
        boolean slots = SLOTS.stream().allMatch(trimmed::contains) && !trimmed.contains("{s}");
        return slots && isWeb(trimmed) ? Optional.of(trimmed) : Optional.empty();
    }

    /** La atribucion de las teselas; vacia sin ella o sin unas teselas que valgan. */
    public Optional<String> attribution() {
        return tiles().flatMap(url -> Optional.ofNullable(tilesAttribution).map(String::trim).filter(text -> !text.isEmpty()));
    }

    /** Si es una direccion http(s) con su host; las llaves de los huecos no son de una URI, y se quitan para leerla. */
    private static boolean isWeb(String url) {
        try {
            URI uri = new URI(url.replace("{", "").replace("}", ""));
            boolean web = "http".equalsIgnoreCase(uri.getScheme()) || "https".equalsIgnoreCase(uri.getScheme());
            return web && uri.getHost() != null;
        } catch (URISyntaxException invalid) {
            return false;
        }
    }
}
