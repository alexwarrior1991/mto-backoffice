package com.alejandro.mtobackoffice.ui.maintenance.overview;

import com.alejandro.mtobackoffice.client.dto.maintenance.overview.MaintenanceMapDto.Defect;
import com.alejandro.mtobackoffice.client.dto.maintenance.overview.MaintenanceMapDto.Equipment;
import com.alejandro.mtobackoffice.client.dto.maintenance.overview.MaintenanceMapDto.Pole;
import com.alejandro.mtobackoffice.client.dto.maintenance.overview.MaintenanceMapDto.Track;
import com.alejandro.mtobackoffice.client.dto.master.TrackSchematicDto;
import com.alejandro.mtobackoffice.ui.maintenance.overview.chart.ChartCard;
import com.alejandro.mtobackoffice.ui.maintenance.overview.chart.ChartCard.Width;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.html.Div;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;

/**
 * Las cintas de todas las vias y, debajo, un trozo de una dibujado con detalle. Lo que se mira de cerca es de la pantalla: no
 * viaja en la URL.
 */
class MapTracksPanel extends Div {

    /** Un poste, un equipo o un defecto, para buscarlo por su nombre. */
    record Place(Track track, String label, Double position, UUID assetId) {
    }

    private final Function<Track, Optional<TrackSchematicDto>> schematics;
    private final List<TrackRibbon> ribbons;
    private final Div stretchPlace = new Div();
    private Track shown;
    private TrackStretchCard stretch;

    /** @param schematics el esquema de una via en mto-configuration; vacio si no se puede leer */
    MapTracksPanel(List<Track> tracks, Function<Track, Optional<TrackSchematicDto>> schematics) {
        this.schematics = schematics;
        this.ribbons = tracks.stream().map(track -> new TrackRibbon(track, (picked, position) -> look(picked, position, null))).toList();
        addClassName("mto-ov-page");
        Div list = new Div();
        list.addClassName("mto-ov-ribbons");
        list.setId("map-ribbons");
        list.getElement().setAttribute("role", "list");
        list.getElement().setAttribute("aria-label", "Vias");
        ribbons.forEach(list::add);
        add(new ChartCard("Vias", "Cada cinta es una via, poste a poste; encima, sus defectos. Pulsa donde quieras para verlo de cerca.", Width.FULL)
                .withActions(search(tracks)).with(list), stretchPlace);
        look(TrackAssets.firstOf(tracks), null, null);
    }

    /**
     * Lleva el dibujo a un sitio.
     *
     * @param position nula, lo primero que merece mirarse de esa via
     * @param assetId  lo que queda elegido; nulo, nada
     */
    private void look(Track track, Double position, UUID assetId) {
        if (shown != track) {
            shown = track;
            stretch = new TrackStretchCard(track, schematics.apply(track).orElse(null), next -> look(track, next, stretch.selected()));
            stretchPlace.removeAll();
            stretchPlace.add(stretch);
        }
        stretch.show(position == null ? TrackAssets.firstPlace(track) : position, assetId);
        ribbons.forEach(ribbon -> ribbon.showWindow(ribbon.track() == track ? stretch.stretch() : null));
    }

    private ComboBox<Place> search(List<Track> tracks) {
        ComboBox<Place> search = new ComboBox<>();
        search.setId("map-search");
        search.setAriaLabel("Buscar un poste o un defecto");
        search.setPlaceholder("Buscar un poste o un defecto");
        search.setWidth("21em");
        search.setItemLabelGenerator(Place::label);
        search.setItems(tracks.stream().flatMap(track -> places(track).stream()).toList());
        search.addValueChangeListener(change -> {
            Place place = change.getValue();
            if (place != null) {
                look(place.track(), place.position(), place.assetId());
                search.clear();
            }
        });
        return search;
    }

    private static List<Place> places(Track track) {
        String where = " · " + OverviewTexts.trackOfPackage(track);
        List<Place> places = new ArrayList<>();
        for (Defect defect : track.defects()) {
            places.add(new Place(track, defect.code() + where, asDouble(defect.position()), defect.assetId()));
        }
        for (int index = 0; index < track.poles().size(); index++) {
            Pole pole = track.poles().get(index);
            places.add(new Place(track, pole.name() + where, (double) index, pole.id()));
        }
        for (Equipment item : track.equipment()) {
            places.add(new Place(track, item.name() + where, asDouble(item.position()), item.id()));
        }
        return places;
    }

    private static Double asDouble(BigDecimal position) {
        return position == null ? null : position.doubleValue();
    }
}
