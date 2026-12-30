package com.alejandro.mtobackoffice.ui.maintenance.overview;

import com.alejandro.mtobackoffice.client.dto.maintenance.CatenaryAssetType;
import com.alejandro.mtobackoffice.client.dto.maintenance.overview.MaintenanceMapDto.Asset;
import com.alejandro.mtobackoffice.client.dto.maintenance.overview.MaintenanceMapDto.Equipment;
import com.alejandro.mtobackoffice.client.dto.maintenance.overview.MaintenanceMapDto.Track;
import com.alejandro.mtobackoffice.ui.master.SchematicOverlay;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Lo que el mantenimiento anade al esquema de un trozo de via: cada cosa del color de su estado, atenuada si no casa con lo que
 * se busca, y con sus defectos. Una marca va en su poste, en su seccionador o en su aislador; la de lo que no se dibuja (un
 * tramo, un seccionador sin poste), sobre la via, en su sitio.
 */
final class StretchOverlay implements SchematicOverlay {

    /** Lo que deja el rotulo de un aislador para su punto de estado y su marca. */
    private static final int LABEL_ROOM = 44;

    private record Subject(Kind kind, Long id) {
    }

    private final Map<Subject, Look> looks = new HashMap<>();
    private final List<LoosePin> loosePins;

    /** @param selected lo que se esta mirando; nulo si nada */
    StretchOverlay(Track track, Stretch stretch, UUID selected) {
        List<DefectPin> pins = DefectPin.of(track);
        Map<UUID, DefectPin> pinOf = pins.stream().collect(Collectors.toMap(DefectPin::assetId, Function.identity(), (first, other) -> first));
        Set<UUID> drawn = new HashSet<>();
        track.poles().subList(stretch.from(), stretch.to()).forEach(pole -> {
            looks.put(new Subject(Kind.POLE, SourceIds.of(pole)), look(pole, pinOf.get(pole.id()), selected));
            drawn.add(pole.id());
        });
        track.equipment().stream().filter(item -> stretch.contains(item.position())).forEach(item -> {
            looks.put(new Subject(kindOf(item), SourceIds.of(item)), look(item, pinOf.get(item.id()), selected));
            if (isDrawn(item)) {
                drawn.add(item.id());
            }
        });
        loosePins = pins.stream().filter(pin -> !drawn.contains(pin.assetId()) && stretch.contains(pin.position()))
                .map(pin -> new LoosePin(pin(pin), pin.position() - stretch.from())).toList();
    }

    @Override
    public Optional<Look> look(Kind kind, Long id) {
        return Optional.ofNullable(looks.get(new Subject(kind, id)));
    }

    @Override
    public List<LoosePin> loosePins() {
        return loosePins;
    }

    @Override
    public int labelRoom() {
        return LABEL_ROOM;
    }

    private static Kind kindOf(Equipment item) {
        return item.type() == CatenaryAssetType.DISCONNECTOR ? Kind.DISCONNECTOR : Kind.INSULATOR;
    }

    /** Un seccionador se dibuja en su poste: sin el no sale en el esquema. */
    private static boolean isDrawn(Equipment item) {
        return item.type() != CatenaryAssetType.DISCONNECTOR || item.poleId() != null;
    }

    private static Look look(Asset asset, DefectPin pin, UUID selected) {
        return new Look(asset.id().toString(), OverviewColors.of(asset.state()), !asset.matches(), asset.id().equals(selected), pin == null ? null : pin(pin));
    }

    private static Pin pin(DefectPin pin) {
        return new Pin(pin.assetId().toString(), pin.color(), pin.ink(), pin.open(), !pin.matches(), pin.text(), pin.label());
    }
}
