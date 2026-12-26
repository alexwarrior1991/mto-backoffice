package com.alejandro.mtobackoffice.client.dto.master;

import java.math.BigDecimal;
import java.util.List;

/**
 * El mapa cartografico de la catenaria tal como lo devuelve {@code GET /tracks/map} de mto-configuration: las
 * vias del filtro con algun perfil sin borrar, y de cada una sus postes CON coordenadas en el orden fisico; y los
 * puntos de acceso a via que tienen coordenadas. Solo las claves que usa el mapa; lo desconocido se ignora, y lo
 * que el servicio no manda se lee a {@code null} (las listas, vacias).
 *
 * <p>Aqui no se calcula nada: los recuentos ({@code profiles}, los perfiles sin borrar, y {@code located}, los que
 * tienen coordenadas) son del servicio, igual que el orden de las vias y de los postes y donde se corta la linea
 * de una via ({@code joinsPrevious}). Las coordenadas llegan como numeros (WGS 84, grados decimales) y el KP, como
 * texto plano, igual que en el esquema de una via.</p>
 */
public record TracksMapDto(Integer profiles, Integer located, List<Track> tracks, List<AccessPoint> accessPoints) {

    public TracksMapDto {
        tracks = tracks == null ? List.of() : List.copyOf(tracks);
        accessPoints = accessPoints == null ? List.of() : List.copyOf(accessPoints);
    }

    /** Una via con sus postes situados; sin ninguno, {@code poles} llega vacia y la pantalla dice que le faltan. */
    public record Track(Long id, String name, Boolean enabled, Long executionPackageId, String executionPackageName, Integer profiles,
                        Integer located, List<Pole> poles) {

        public Track {
            poles = poles == null ? List.of() : List.copyOf(poles);
        }
    }

    /**
     * Un poste con coordenadas. {@code index} es su puesto (desde 0) entre todos los perfiles sin borrar de su via,
     * y {@code joinsPrevious}, si la linea de la catenaria lo une con el anterior de la lista: lo decide el servicio.
     */
    public record Pole(Long id, String code, String kp, BigDecimal latitude, BigDecimal longitude, String poleType, Boolean enabled,
                       Integer index, Boolean joinsPrevious) {

        /** Si se puede dibujar: con una coordenada sola no hay punto. */
        public boolean hasCoordinates() {
            return latitude != null && longitude != null;
        }
    }

    /** Un punto de acceso a via con coordenadas; {@code kind} es la cadena del maestro, tal como llego. */
    public record AccessPoint(Long id, String name, String kind, Long trackId, String trackName, String kp, BigDecimal latitude,
                              BigDecimal longitude, Boolean enabled) {
    }
}
