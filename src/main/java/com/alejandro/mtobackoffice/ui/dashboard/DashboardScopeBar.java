package com.alejandro.mtobackoffice.ui.dashboard;

import com.alejandro.mtobackoffice.ui.dashboard.DashboardSelection.Scope;
import com.alejandro.mtobackoffice.ui.master.Pickers;
import com.alejandro.mtobackoffice.ui.master.RefItem;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.html.Div;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

/** De que se mira el panel: todo, un paquete o una via, y en que periodo. Pasar a uno elige el primero, y desde ahi se cambia. */
public class DashboardScopeBar extends Div {

    private final PlaceNames places;
    private final Consumer<DashboardSelection> onChange;
    private final ToggleGroup<Scope> scopes;
    private final ComboBox<RefItem> executionPackage;
    private final ComboBox<RefItem> track;
    private final PeriodPicker period;
    private DashboardSelection selection;
    /** Mientras se pone lo que llega en la URL, no se avisa a nadie. */
    private boolean applying;

    public DashboardScopeBar(PlaceNames places, PeriodOptions periods, Consumer<DashboardSelection> onChange) {
        this.places = places;
        this.selection = DashboardSelection.initial(periods);
        this.onChange = onChange;
        addClassName("mto-ov-controls");
        scopes = ToggleGroup.single("dashboard-scope", "Ambito", List.of(Scope.values()), Scope::label, this::choose);
        executionPackage = Pickers.reference("Paquete", places.packages());
        executionPackage.setId("dashboard-package");
        executionPackage.setPlaceholder("Todos");
        executionPackage.addValueChangeListener(change -> tell(ofPackage(idOf(change.getValue()), selection.scope() == Scope.TRACK)));
        track = Pickers.reference("Via", List.of());
        track.setId("dashboard-track");
        track.setPlaceholder("Todas las del paquete");
        track.setWidth("16em");
        track.addValueChangeListener(change -> tell(selection.of(selection.packageId(), idOf(change.getValue()))));
        period = new PeriodPicker("dashboard", periods, next -> tell(selection.in(next)));
        add(scopes, executionPackage, track, period);
    }

    /** Los dias que dice la respuesta, para que «A medida» parta de ellos. */
    public void showing(LocalDate first, LocalDate last) {
        period.showing(first, last);
    }

    /** Ensena lo que llega en la URL. */
    public void show(DashboardSelection next) {
        selection = next;
        applying = true;
        try {
            Scope scope = next.scope();
            scopes.show(List.of(scope));
            executionPackage.setValue(places.packageRef(next.packageId()));
            executionPackage.setVisible(scope != Scope.EVERYTHING);
            RefItem chosen = places.trackRef(next.trackId());
            track.setItems(RefItems.with(places.tracks(next.packageId()), chosen));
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
        Long packageId = Optional.ofNullable(selection.packageId()).orElseGet(() -> first(places.packages()));
        tell(ofPackage(packageId, scope == Scope.TRACK));
    }

    /** Un paquete entero o, si se mira por via, la primera de las suyas. */
    private DashboardSelection ofPackage(Long packageId, boolean byTrack) {
        return selection.of(packageId, byTrack && packageId != null ? first(places.tracks(packageId)) : null);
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
