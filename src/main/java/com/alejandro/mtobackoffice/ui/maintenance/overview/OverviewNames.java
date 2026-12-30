package com.alejandro.mtobackoffice.ui.maintenance.overview;

import com.alejandro.mtobackoffice.client.dto.maintenance.overview.DashboardDto;
import com.alejandro.mtobackoffice.client.dto.maintenance.overview.DashboardDto.GroupProgress;
import com.alejandro.mtobackoffice.client.dto.maintenance.overview.MaintenanceMapDto;
import com.alejandro.mtobackoffice.client.dto.maintenance.overview.MaintenanceMapDto.Station;
import com.alejandro.mtobackoffice.client.dto.maintenance.overview.MaintenanceMapDto.Track;
import com.alejandro.mtobackoffice.ui.maintenance.MaintenanceNames;
import com.alejandro.mtobackoffice.ui.master.MasterName;
import com.alejandro.mtobackoffice.ui.master.ReferenceCatalog;

import java.util.List;
import java.util.Optional;
import java.util.function.BiFunction;

/**
 * Los nombres que le faltan a lo que responde mantenimiento, como {@code overviewNames.js} de mto-frontend. mto-maintenance
 * guarda los de los paquetes, las vias y las estaciones de mto-configuration, pero de lo que ya existia solo los tiene desde
 * que se republican, y mientras tanto los da nulos. La pantalla puede preguntarlos a su dueno: aqui se completan, una vez y al
 * leer la respuesta, para que nada de lo que se dibuja tenga que saberlo.
 *
 * <p>mto-configuration solo se consulta si falta alguno. Lo que tampoco se sabe asi (sin {@code config-read}, o un maestro
 * borrado) se queda nulo, y {@link OverviewTexts} lo dice con su id.</p>
 */
final class OverviewNames {

    private final MaintenanceNames names;

    OverviewNames(MaintenanceNames names) {
        this.names = names;
    }

    DashboardDto complete(DashboardDto dashboard) {
        return dashboard.withGroups(complete(dashboard.byPackage()), complete(dashboard.byTrack()), dashboard.openTracks().stream()
                .map(track -> track.named(packageName(track.executionPackageId(), track.executionPackageName()), trackName(track.trackId(), track.trackName())))
                .toList());
    }

    MaintenanceMapDto complete(MaintenanceMapDto map) {
        return map.withTracks(map.tracks().stream().map(this::complete).toList());
    }

    private List<GroupProgress> complete(List<GroupProgress> groups) {
        return groups.stream()
                .map(group -> group.named(packageName(group.executionPackageId(), group.executionPackageName()), trackName(group.trackId(), group.trackName())))
                .toList();
    }

    private Track complete(Track track) {
        return track.named(packageName(track.executionPackageId(), track.executionPackageName()), trackName(track.trackId(), track.trackName()),
                track.stations().stream().map(this::complete).toList());
    }

    private Station complete(Station station) {
        if (station.name() != null) {
            return station;
        }
        return inConfiguration(ReferenceCatalog::stationNamed, station.stationId())
                .map(known -> station.named(known.name(), known.fullName())).orElse(station);
    }

    private String packageName(Long id, String known) {
        return known != null ? known : inConfiguration(ReferenceCatalog::packageNamed, id).map(MasterName::name).orElse(null);
    }

    private String trackName(Long id, String known) {
        return known != null ? known : inConfiguration(ReferenceCatalog::trackNamed, id).map(MasterName::name).orElse(null);
    }

    private Optional<MasterName> inConfiguration(BiFunction<ReferenceCatalog, Long, Optional<MasterName>> lookup, Long id) {
        return id == null ? Optional.empty() : names.configuration().flatMap(catalog -> lookup.apply(catalog, id));
    }
}
