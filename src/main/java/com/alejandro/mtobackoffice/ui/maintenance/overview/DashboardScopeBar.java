package com.alejandro.mtobackoffice.ui.maintenance.overview;

import com.alejandro.mtobackoffice.ui.maintenance.MaintenanceNames;
import com.alejandro.mtobackoffice.ui.maintenance.overview.DashboardSelection.Scope;
import com.alejandro.mtobackoffice.ui.master.Pickers;
import com.alejandro.mtobackoffice.ui.master.RefItem;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.html.Div;

import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

/** De que se mira el panel: todo, un paquete o una via, y en que periodo. Pasar a uno elige el primero, y desde ahi se cambia. */
class DashboardScopeBar extends Div {

    private final MaintenanceNames names;
    private final Consumer<DashboardSelection> onChange;
    private final ToggleGroup<Scope> scopes;
    private final ComboBox<RefItem> executionPackage;
    private final ComboBox<RefItem> track;
    private final PeriodPicker period;
    private DashboardSelection selection = new DashboardSelection(null, null, OverviewPeriod.THIS_YEAR);
    /** Mientras se pone lo que llega en la URL, no se avisa a nadie. */
    private boolean applying;

    DashboardScopeBar(MaintenanceNames names, Consumer<DashboardSelection> onChange) {
        this.names = names;
        this.onChange = onChange;
        addClassName("mto-ov-controls");
        scopes = ToggleGroup.single("dashboard-scope", "Ambito", List.of(Scope.values()), Scope::label, this::choose);
        executionPackage = Pickers.reference("Paquete", names.packages());
        executionPackage.setId("dashboard-package");
        executionPackage.setPlaceholder("Todos");
        executionPackage.addValueChangeListener(change -> tell(ofPackage(idOf(change.getValue()), selection.scope() == Scope.TRACK)));
        track = Pickers.reference("Via", List.of());
        track.setId("dashboard-track");
        track.setPlaceholder("Todas las del paquete");
        track.setWidth("16em");
        track.addValueChangeListener(change -> tell(selection.of(selection.packageId(), idOf(change.getValue()))));
        period = new PeriodPicker("dashboard", next -> tell(selection.in(next)));
        add(scopes, executionPackage, track, period);
    }

    /** Ensena lo que llega en la URL. */
    void show(DashboardSelection next) {
        selection = next;
        applying = true;
        try {
            Scope scope = next.scope();
            scopes.show(List.of(scope));
            executionPackage.setValue(names.packageRef(next.packageId()));
            executionPackage.setVisible(scope != Scope.EVERYTHING);
            RefItem chosen = names.trackRef(next.trackId());
            track.setItems(RefItems.with(next.packageId() == null ? names.tracks() : names.tracksIn(next.packageId()), chosen));
            track.setValue(chosen);
            track.setVisible(scope == Scope.TRACK);
            period.show(next.period());
        } finally {
            applying = false;
        }
    }

    private void choose(Scope scope) {
        if (scope == Scope.EVERYTHING) {
            tell(selection.of(null, null));
            return;
        }
        Long packageId = Optional.ofNullable(selection.packageId()).orElseGet(() -> first(names.packages()));
        tell(ofPackage(packageId, scope == Scope.TRACK));
    }

    /** Un paquete entero o, si se mira por via, la primera de las suyas. */
    private DashboardSelection ofPackage(Long packageId, boolean byTrack) {
        return selection.of(packageId, byTrack && packageId != null ? first(names.tracksIn(packageId)) : null);
    }

    private void tell(DashboardSelection next) {
        if (!applying) {
            onChange.accept(next);
        }
    }

    private static Long first(List<RefItem> items) {
        return items.isEmpty() ? null : items.getFirst().id();
    }

    private static Long idOf(RefItem item) {
        return item == null ? null : item.id();
    }
}
