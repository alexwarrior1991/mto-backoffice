package com.alejandro.mtobackoffice.ui.maintenance.overview;

import com.alejandro.mtobackoffice.client.dto.maintenance.CatenaryAssetType;
import com.alejandro.mtobackoffice.client.dto.maintenance.overview.CheckState;
import com.alejandro.mtobackoffice.client.dto.maintenance.overview.MaintenanceMapDto.Asset;
import com.alejandro.mtobackoffice.client.dto.maintenance.overview.MaintenanceMapDto.Defect;
import com.alejandro.mtobackoffice.client.dto.maintenance.overview.MaintenanceMapDto.Equipment;
import com.alejandro.mtobackoffice.client.dto.maintenance.overview.MaintenanceMapDto.Pole;
import com.alejandro.mtobackoffice.client.dto.maintenance.overview.MaintenanceMapDto.Track;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.IntStream;
import java.util.stream.Stream;

/** Lo que se busca en una via: un activo con sus defectos, lo que no se sabe donde va y por donde empezar a mirarla. */
final class TrackAssets {

    private TrackAssets() {
    }

    /**
     * Lo que se cuenta de un activo.
     *
     * @param state       nulo en un tramo de via, que no se revisa: se revisan sus perfiles
     * @param cantilevers nulo si no se sabe, o si no es un perfil
     */
    record Details(CatenaryAssetType type, String name, BigDecimal kp, Integer cantilevers, CheckState state, LocalDate lastCheckedOn,
                   LocalDate dueOn, List<Defect> defects) {
    }

    static Optional<Details> details(Track track, UUID assetId) {
        List<Defect> defects = track.defects().stream().filter(defect -> assetId.equals(defect.assetId())).sorted(DefectPin.BY_SERIOUSNESS).toList();
        return Stream.<Asset>concat(track.poles().stream(), track.equipment().stream()).filter(asset -> assetId.equals(asset.id())).findFirst()
                .map(asset -> new Details(asset.type(), asset.name(), asset.kp(), asset instanceof Pole pole ? pole.cantilevers() : null, asset.state(),
                        asset.lastCheckedOn(), asset.dueOn(), defects))
                // Un tramo de via no se dibuja, pero puede tener defectos.
                .or(() -> defects.stream().findFirst().map(defect -> new Details(defect.assetType(), defect.assetName(), defect.kp(), null, null, null,
                        null, defects)));
    }

    /** Lo que es de la via sin que se sepa en que sitio: no se dibuja, y se dice aparte. */
    static List<Equipment> unplaced(Track track) {
        return track.equipment().stream().filter(item -> item.position() == null).toList();
    }

    /** Lo primero que merece mirarse: su defecto abierto mas grave de los que casan o, si no hay, lo primero que casa. */
    static double firstPlace(Track track) {
        return DefectPin.of(track).stream().filter(DefectPin::matches).min(DefectPin.WORST_FIRST).map(DefectPin::position)
                .orElseGet(() -> (double) IntStream.range(0, track.poles().size()).filter(index -> track.poles().get(index).matches()).findFirst().orElse(0));
    }

    /** La via por la que se abre: la primera con un defecto abierto de los que casan, la primera con algo que casa o la primera. */
    static Track firstOf(List<Track> tracks) {
        List<Track> drawable = tracks.stream().filter(track -> !track.poles().isEmpty()).toList();
        return drawable.stream().filter(track -> track.defects().stream().anyMatch(defect -> defect.open() && defect.matches())).findFirst()
                .or(() -> drawable.stream().filter(track -> track.poles().stream().anyMatch(Pole::matches)).findFirst())
                .or(() -> drawable.stream().findFirst())
                .orElseGet(tracks::getFirst);
    }
}
