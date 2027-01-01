package com.alejandro.mtobackoffice.ui.maintenance.overview;

import com.alejandro.mtobackoffice.client.dto.maintenance.overview.DashboardDto;
import com.alejandro.mtobackoffice.client.dto.maintenance.overview.DashboardDto.GroupProgress;
import com.alejandro.mtobackoffice.client.dto.maintenance.overview.MaintenanceMapDto;
import com.alejandro.mtobackoffice.client.dto.maintenance.overview.MaintenanceMapDto.Station;
import com.alejandro.mtobackoffice.client.dto.maintenance.overview.MaintenanceMapDto.Track;
import com.alejandro.mtobackoffice.ui.dashboard.PlaceNames;
import com.alejandro.mtobackoffice.ui.maintenance.MaintenanceNames;

import java.util.List;
import java.util.Optional;

/**
 * Los nombres que le faltan a lo que responde mantenimiento, como {@code overviewNames.js} de mto-frontend: los de los paquetes
 * y las vias ({@link PlaceNames}, que dice por que faltan) y los de las estaciones. Se completan una vez, al leer la respuesta,
 * para que nada de lo que se dibuja tenga que saberlo.
 */
final class OverviewNames {

    private final MaintenanceNames names;
    private final PlaceNames places;

    OverviewNames(MaintenanceNames names) {
        this.names = names;
        this.places = new PlaceNames(names.configuration().orElse(null));
    }

    DashboardDto complete(DashboardDto dashboard) {
        return dashboard.withGroups(complete(dashboard.byPackage()), complete(dashboard.byTrack()), dashboard.openTracks().stream()
                .map(track -> track.named(places.packageName(track.executionPackageId(), track.executionPackageName()), places.trackName(track.trackId(), track.trackName())))
                .toList());
    }

    MaintenanceMapDto complete(MaintenanceMapDto map) {
        return map.withTracks(map.tracks().stream().map(this::complete).toList());
    }

    private List<GroupProgress> complete(List<GroupProgress> groups) {
        return groups.stream()
                .map(group -> group.named(places.packageName(group.executionPackageId(), group.executionPackageName()), places.trackName(group.trackId(), group.trackName())))
                .toList();
    }

    private Track complete(Track track) {
        return track.named(places.packageName(track.executionPackageId(), track.executionPackageName()), places.trackName(track.trackId(), track.trackName()),
                track.stations().stream().map(this::complete).toList());
    }

    private Station complete(Station station) {
        if (station.name() != null) {
            return station;
        }
        return Optional.ofNullable(station.stationId()).flatMap(id -> names.configuration().flatMap(catalog -> catalog.stationNamed(id)))
                .map(known -> station.named(known.name(), known.fullName())).orElse(station);
    }
}
