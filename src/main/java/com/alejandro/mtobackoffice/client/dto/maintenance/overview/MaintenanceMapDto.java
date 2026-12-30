package com.alejandro.mtobackoffice.client.dto.maintenance.overview;

import com.alejandro.mtobackoffice.client.dto.maintenance.CatenaryAssetType;
import com.alejandro.mtobackoffice.client.dto.maintenance.DefectSeverity;
import com.alejandro.mtobackoffice.client.dto.maintenance.DefectStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * El mapa de mantenimiento: cada via con sus postes en el orden fisico, sus seccionadores, sus aisladores y sus defectos.
 *
 * <p>Las posiciones son sobre el eje de los postes de su via: el poste {@code i} esta en {@code i}, y lo demas cae entre dos
 * ({@code 12.4}). {@code sourceEntityId} es el id de cada cosa en mto-configuration, con el que se casa con su esquema. Los
 * filtros no quitan nada: cada cosa dice si casa ({@code matches}).</p>
 */
public record MaintenanceMapDto(LocalDate from, LocalDate to, Figures matching, Figures total, List<Track> tracks) {

    public MaintenanceMapDto {
        tracks = tracks == null ? List.of() : List.copyOf(tracks);
    }

    /** El mismo mapa con otras vias: las suyas, con los nombres que les faltaban. */
    public MaintenanceMapDto withTracks(List<Track> named) {
        return new MaintenanceMapDto(from, to, matching, total, named);
    }

    public record Figures(long assets, long checked, long inProgress, long pending, long openDefects, long resolvedDefects) {
    }

    /** Una via; con {@code trackId} nulo, lo que no es de ninguna. */
    public record Track(Long trackId, String trackName, Long executionPackageId, String executionPackageName, Figures figures,
                        BigDecimal ratio, List<Station> stations, List<Pole> poles, List<Equipment> equipment, List<Defect> defects) {

        public Track {
            stations = stations == null ? List.of() : List.copyOf(stations);
            poles = poles == null ? List.of() : List.copyOf(poles);
            equipment = equipment == null ? List.of() : List.copyOf(equipment);
            defects = defects == null ? List.of() : List.copyOf(defects);
        }

        public Track named(String packageName, String nameOfTrack, List<Station> namedStations) {
            return new Track(trackId, nameOfTrack, executionPackageId, packageName, figures, ratio, namedStations, poles, equipment, defects);
        }
    }

    /** Lo que se revisa: un poste, un seccionador o un aislador. */
    public sealed interface Asset permits Pole, Equipment {

        UUID id();

        String sourceEntityId();

        CatenaryAssetType type();

        String name();

        BigDecimal kp();

        CheckState state();

        LocalDate lastCheckedOn();

        LocalDate dueOn();

        boolean matches();
    }

    /** Una estacion: de lo primero a lo ultimo de lo suyo en la via. */
    public record Station(Long stationId, String name, String fullName, BigDecimal from, BigDecimal to) {

        public Station named(String code, String completeName) {
            return new Station(stationId, code, completeName, from, to);
        }
    }

    /** Un perfil; {@code cantilevers} es nulo si no se sabe cuantas mensulas lleva. */
    public record Pole(UUID id, String sourceEntityId, String name, BigDecimal kp, Integer cantilevers, String sectioning, CheckState state,
                       LocalDate lastCheckedOn, LocalDate dueOn, boolean matches) implements Asset {

        @Override
        public CatenaryAssetType type() {
            return CatenaryAssetType.PROFILE;
        }
    }

    /**
     * Un seccionador o un aislador de seccion.
     *
     * @param position donde cae sobre el eje de los postes; nula si su kp no es de esta via
     * @param poleId   el perfil del que cuelga un seccionador; nulo sin poste
     */
    public record Equipment(UUID id, String sourceEntityId, CatenaryAssetType type, String name, BigDecimal kp, BigDecimal position,
                            UUID poleId, String installationType, CheckState state, LocalDate lastCheckedOn, LocalDate dueOn,
                            boolean matches) implements Asset {
    }

    /** Un defecto que estuvo abierto en el periodo; {@code days}, los que lleva abierto o los que se tardo en resolverlo. */
    public record Defect(UUID id, String code, DefectSeverity severity, DefectStatus status, boolean open, String description,
                         Instant detectedAt, Instant resolvedAt, long days, LocalDate repairPlannedDate, UUID assetId, String assetName,
                         CatenaryAssetType assetType, BigDecimal kp, BigDecimal position, UUID orderId, String orderCode, boolean matches) {
    }
}
