package com.alejandro.mtobackoffice.ui.maintenance.overview;

import com.alejandro.mtobackoffice.ui.dashboard.PeriodPicker;
import com.alejandro.mtobackoffice.ui.dashboard.RefItems;
import com.alejandro.mtobackoffice.ui.dashboard.ToggleGroup;
import com.alejandro.mtobackoffice.ui.maintenance.MaintenanceNames;
import com.alejandro.mtobackoffice.ui.maintenance.overview.MapSelection.PackageChoice;
import com.alejandro.mtobackoffice.ui.maintenance.overview.MapSelection.View;
import com.alejandro.mtobackoffice.ui.master.Pickers;
import com.alejandro.mtobackoffice.ui.master.RefItem;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.combobox.MultiSelectComboBox;
import com.vaadin.flow.component.html.Div;

import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import java.util.stream.Stream;

/** De que se dibuja el mapa de mantenimiento: su vista, el paquete, sus vias y el periodo. */
class MapScopeBar extends Div {

    /** «Todos los paquetes», una opcion mas: sin elegir ninguno, el mapa se abre por el primero. */
    private static final RefItem EVERY_PACKAGE = new RefItem(0L, "Todos los paquetes");

    private final MaintenanceNames names;
    private final Consumer<MapSelection> onChange;
    private final ToggleGroup<View> views;
    private final ComboBox<RefItem> executionPackage;
    private final MultiSelectComboBox<RefItem> tracks;
    private final PeriodPicker period;
    private MapSelection selection;
    /** Mientras se pone lo que llega en la URL, no se avisa a nadie. */
    private boolean applying;

    MapScopeBar(MaintenanceNames names, Consumer<MapSelection> onChange) {
        this.names = names;
        this.onChange = onChange;
        addClassName("mto-ov-controls");
        views = ToggleGroup.single("map-view", "Vista", List.of(View.values()), View::label, view -> tell(selection.as(view)));
        executionPackage = Pickers.reference("Paquete", Stream.concat(Stream.of(EVERY_PACKAGE), names.packages().stream()).toList());
        executionPackage.setId("map-package");
        executionPackage.setWidth("17em");
        executionPackage.addValueChangeListener(change -> tell(selection.of(choiceOf(change.getValue()))));
        tracks = Pickers.references("Vias", List.of());
        tracks.setId("map-tracks");
        tracks.setPlaceholder("Todas");
        tracks.setWidth("18em");
        tracks.addValueChangeListener(change -> tell(selection.onTracks(ordered(change.getValue()))));
        period = new PeriodPicker("map", MapSelection.PERIODS, next -> tell(selection.in(next)));
        add(views, executionPackage, tracks, period);
    }

    /** Ensena lo que llega en la URL, con su paquete ya decidido. */
    void show(MapSelection next) {
        selection = next;
        Long packageId = next.packages().id();
        applying = true;
        try {
            views.show(List.of(next.view()));
            executionPackage.setValue(packageId == null ? EVERY_PACKAGE : names.packageRef(packageId));
            List<RefItem> chosen = next.trackIds().stream().map(names::trackRef).toList();
            tracks.setItems(RefItems.with(packageId == null ? names.tracks() : names.tracksIn(packageId), chosen));
            tracks.setValue(Set.copyOf(chosen));
            period.show(next.period());
        } finally {
            applying = false;
        }
    }

    private static PackageChoice choiceOf(RefItem item) {
        return item == null || item.equals(EVERY_PACKAGE) ? new PackageChoice.All() : new PackageChoice.One(item.id());
    }

    /** Las que ya estaban, en su orden, y las nuevas detras. */
    private List<Long> ordered(Set<RefItem> chosen) {
        List<Long> ids = chosen.stream().map(RefItem::id).toList();
        return Stream.concat(selection.trackIds().stream().filter(ids::contains), ids.stream()).distinct().toList();
    }

    private void tell(MapSelection next) {
        if (!applying) {
            onChange.accept(next);
        }
    }
}
