package com.alejandro.mtobackoffice.ui.maintenance.overview;

import com.alejandro.mtobackoffice.client.dto.maintenance.CatenaryAssetType;
import com.alejandro.mtobackoffice.client.dto.maintenance.overview.MaintenanceMapDto.Equipment;
import com.alejandro.mtobackoffice.client.dto.maintenance.overview.MaintenanceMapDto.Pole;
import com.alejandro.mtobackoffice.client.dto.maintenance.overview.MaintenanceMapDto.Station;
import com.alejandro.mtobackoffice.client.dto.maintenance.overview.MaintenanceMapDto.Track;
import com.alejandro.mtobackoffice.client.dto.master.TrackSchematicDto;
import com.alejandro.mtobackoffice.client.dto.master.TrackSchematicDto.CantileverArm;
import com.alejandro.mtobackoffice.client.dto.master.TrackSchematicDto.DisconnectorMark;
import com.alejandro.mtobackoffice.client.dto.master.TrackSchematicDto.InsulatorMark;
import com.alejandro.mtobackoffice.client.dto.master.TrackSchematicDto.ProfileNode;
import com.alejandro.mtobackoffice.client.dto.master.TrackSchematicDto.StationZone;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * El esquema de un trozo de via: el de mto-configuration, con sus mensulas, su hilo y sus aisladores, recortado a los postes
 * que tocan. Sin el, o para lo que no traiga, uno sencillo con lo que sabe mantenimiento.
 */
final class StretchSchematic {

    private final Track track;
    private final Stretch stretch;
    private final Map<Long, ProfileNode> profiles;
    private final Map<Long, InsulatorMark> insulators;

    private StretchSchematic(Track track, TrackSchematicDto schematic, Stretch stretch) {
        this.track = track;
        this.stretch = stretch;
        this.profiles = schematic == null ? Map.of() : byId(schematic.profiles(), ProfileNode::id);
        this.insulators = schematic == null ? Map.of() : byId(schematic.sectionInsulators(), InsulatorMark::id);
    }

    /** @param schematic el de mto-configuration; nulo si no se ha podido leer */
    static TrackSchematicDto of(Track track, TrackSchematicDto schematic, Stretch stretch) {
        return new StretchSchematic(track, schematic, stretch).build();
    }

    private static <T> Map<Long, T> byId(List<T> items, Function<T, Long> id) {
        return items.stream().collect(Collectors.toMap(id, Function.identity(), (first, repeated) -> first));
    }

    private TrackSchematicDto build() {
        List<ProfileNode> poles = track.poles().subList(stretch.from(), stretch.to()).stream().map(this::profile).toList();
        List<InsulatorMark> marks = track.equipment().stream()
                .filter(item -> item.type() == CatenaryAssetType.SECTION_INSULATOR && stretch.contains(item.position())).map(this::insulator).toList();
        List<StationZone> zones = track.stations().stream()
                .filter(station -> station.from().doubleValue() < stretch.to() && station.to().doubleValue() > stretch.from() - 1).map(this::zone).toList();
        return new TrackSchematicDto(track.trackId(), track.trackName(), null, null, List.of(), poles, marks, zones);
    }

    private ProfileNode profile(Pole pole) {
        Long id = SourceIds.of(pole);
        ProfileNode known = profiles.get(id);
        if (known != null) {
            return known;
        }
        List<CantileverArm> arms = IntStream.range(0, pole.cantilevers() == null ? 1 : pole.cantilevers())
                .mapToObj(index -> new CantileverArm((long) index, null, null, null, null, null, null)).toList();
        List<DisconnectorMark> disconnectors = track.equipment().stream()
                .filter(item -> item.type() == CatenaryAssetType.DISCONNECTOR && pole.id().equals(item.poleId()))
                .map(item -> new DisconnectorMark(SourceIds.of(item), item.name(), null, null, null, null, null)).toList();
        return new ProfileNode(id, pole.name(), plain(pole.kp()), null, null, null, null, null, null,
                pole.sectioning() == null ? List.of() : List.of(pole.sectioning()), arms, null, disconnectors);
    }

    private InsulatorMark insulator(Equipment item) {
        Long id = SourceIds.of(item);
        InsulatorMark known = insulators.get(id);
        return known != null ? known : new InsulatorMark(id, item.name(), plain(item.kp()), item.installationType(), null, null, null, null, null);
    }

    private StationZone zone(Station station) {
        return new StationZone(station.name() == null ? "#" + station.stationId() : station.name(), station.fullName(),
                kpAt(station.from().doubleValue(), true), kpAt(station.to().doubleValue(), false));
    }

    /** El kp de una posicion, recortada al trozo: el de su poste o, entre dos, la parte que toque; con uno solo sabido, el de ese. */
    private String kpAt(double position, boolean start) {
        double at = Math.max(stretch.from(), Math.min(stretch.to() - 1, position));
        BigDecimal before = track.poles().get((int) Math.floor(at)).kp();
        BigDecimal after = track.poles().get((int) Math.ceil(at)).kp();
        if (before == null || after == null) {
            return plain(start ? after : before);
        }
        BigDecimal part = BigDecimal.valueOf(at - Math.floor(at));
        return plain(before.add(after.subtract(before).multiply(part)).setScale(3, RoundingMode.HALF_UP));
    }

    private static String plain(BigDecimal value) {
        return value == null ? null : value.toPlainString();
    }
}
