package com.alejandro.mtobackoffice.configuration.vaadin;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;

/**
 * Las teselas de fondo del mapa cartografico ({@code app.map.*}, Infraestructura &gt; Mapa): opcionales y de cada
 * entorno, con las mismas variables que mto-frontend ({@code MTO_MAP_TILES_URL} y
 * {@code MTO_MAP_TILES_ATTRIBUTION}). Sin ellas, o con una URL que no vale, el mapa se dibuja sobre un fondo liso y
 * el navegador no pide nada fuera de esta aplicacion.
 *
 * @param tilesUrl         una URL XYZ {@code http(s)://host[:puerto]/…{z}/{x}/{y}…}, de un solo host, solo con esos
 *                         tres huecos (sin {@code {s}}) y sin usuario; vacia, o si no es asi, se ignora
 * @param tilesAttribution la atribucion que exige el proveedor de esas teselas, como texto («© OpenStreetMap
 *                         contributors»); solo se ensena con una URL que vale
 */
@ConfigurationProperties(prefix = "app.map")
public record MapProperties(String tilesUrl, String tilesAttribution) {

    private static final List<String> SLOTS = List.of("{z}", "{x}", "{y}");

    /**
     * {@code http(s)://host[:puerto]/ruta}: el host, solo letras, cifras, punto, guion y guion bajo (un servicio de
     * compose, {@code tile_server}, que {@code java.net.URI} no admite), asi que ni usuario ({@code @}) ni huecos en
     * el; y la ruta, sin espacios, comillas, barras invertidas ni caracteres de control.
     */
    private static final Pattern WEB = Pattern.compile("(?i:https?)://[A-Za-z0-9._-]+(:[0-9]+)?/[^\\s\\p{Cntrl}\"'\\\\]*");

    /** Un hueco de los tres que Leaflet rellena. */
    private static final Pattern SLOT = Pattern.compile("\\{[zxy]}");

    /**
     * La URL de las teselas, recortada; vacia si no hay o si no vale. La regla es la de mto-frontend
     * ({@code isTilesUrl} y la comprobacion de su nginx): los tres huecos, y ningun otro, porque Leaflet falla al
     * pedir una tesela con uno que no sabe rellenar ({@code {s}}, {@code {apikey}}).
     */
    public Optional<String> tiles() {
        if (tilesUrl == null || tilesUrl.isBlank()) {
            return Optional.empty();
        }
        String trimmed = tilesUrl.trim();
        boolean slots = SLOTS.stream().allMatch(trimmed::contains)
                && !SLOT.matcher(trimmed).replaceAll("").matches(".*[{}].*");
        return slots && WEB.matcher(trimmed).matches() ? Optional.of(trimmed) : Optional.empty();
    }

    /** La atribucion de las teselas; vacia sin ella o sin unas teselas que valgan. */
    public Optional<String> attribution() {
        return tiles().flatMap(url -> Optional.ofNullable(tilesAttribution).map(String::trim).filter(text -> !text.isEmpty()));
    }
}
