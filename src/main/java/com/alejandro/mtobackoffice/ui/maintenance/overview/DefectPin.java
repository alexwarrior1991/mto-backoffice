package com.alejandro.mtobackoffice.ui.maintenance.overview;

import com.alejandro.mtobackoffice.client.dto.maintenance.DefectSeverity;
import com.alejandro.mtobackoffice.client.dto.maintenance.overview.MaintenanceMapDto.Defect;
import com.alejandro.mtobackoffice.client.dto.maintenance.overview.MaintenanceMapDto.Track;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Una marca del mapa: los defectos de un activo en un sitio de su via, con el que mas importa delante. De el salen su color y
 * su signo. Los que no tienen sitio en la via no llevan marca: salen en la lista de su activo.
 *
 * @param position sobre el eje de los postes de la via
 */
record DefectPin(UUID assetId, double position, List<Defect> defects) {

    /** Los abiertos primero; de ellos, los mas graves, y de los iguales, los mas viejos. */
    static final Comparator<Defect> BY_SERIOUSNESS = Comparator.comparing(Defect::open, Comparator.reverseOrder())
            .thenComparing(defect -> rank(defect.severity())).thenComparing(Defect::days, Comparator.reverseOrder());

    /** Las marcas, por lo que importan. */
    static final Comparator<DefectPin> WORST_FIRST = Comparator.comparing(DefectPin::worst, BY_SERIOUSNESS);

    private record Place(UUID assetId, BigDecimal position) {
    }

    /** Las marcas de una via, a lo largo de ella. */
    static List<DefectPin> of(Track track) {
        Map<Place, List<Defect>> places = track.defects().stream().filter(defect -> defect.position() != null).sorted(BY_SERIOUSNESS)
                .collect(Collectors.groupingBy(defect -> new Place(defect.assetId(), defect.position().stripTrailingZeros()), LinkedHashMap::new,
                        Collectors.toList()));
        return places.entrySet().stream().map(place -> new DefectPin(place.getKey().assetId(), place.getKey().position().doubleValue(), place.getValue()))
                .sorted(Comparator.comparingDouble(DefectPin::position)).toList();
    }

    private static int rank(DefectSeverity severity) {
        int rank = MapFilters.SEVERITIES.indexOf(severity);
        return rank < 0 ? MapFilters.SEVERITIES.size() : rank;
    }

    Defect worst() {
        return defects.getFirst();
    }

    /** Si queda alguno abierto: entonces el primero lo esta. */
    boolean open() {
        return worst().open();
    }

    boolean matches() {
        return defects.stream().anyMatch(Defect::matches);
    }

    String color() {
        return OverviewColors.of(worst().severity());
    }

    String ink() {
        return OverviewColors.inkOn(worst().severity());
    }

    /** Cuantos hay o, con uno solo, si sigue abierto. */
    String text() {
        if (defects.size() > 1) {
            return String.valueOf(defects.size());
        }
        return open() ? "!" : "✓";
    }

    /** «12-2.27: DEF-000012, alta, abierto; DEF-000003, baja, resuelto». */
    String label() {
        return worst().assetName() + ": " + defects.stream()
                .map(defect -> String.join(", ", defect.code(), defect.severity().label().toLowerCase(), defect.open() ? "abierto" : "resuelto"))
                .collect(Collectors.joining("; "));
    }
}
