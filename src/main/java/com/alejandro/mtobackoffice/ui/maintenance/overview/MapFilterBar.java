package com.alejandro.mtobackoffice.ui.maintenance.overview;

import com.alejandro.mtobackoffice.client.dto.maintenance.CatenaryAssetType;
import com.alejandro.mtobackoffice.client.dto.maintenance.DefectSeverity;
import com.alejandro.mtobackoffice.client.dto.maintenance.overview.CheckState;
import com.alejandro.mtobackoffice.client.dto.maintenance.overview.DefectSituation;
import com.alejandro.mtobackoffice.ui.dashboard.RefItems;
import com.alejandro.mtobackoffice.ui.dashboard.ToggleGroup;
import com.alejandro.mtobackoffice.ui.maintenance.MaintenanceNames;
import com.alejandro.mtobackoffice.ui.master.Pickers;
import com.alejandro.mtobackoffice.ui.master.RefItem;
import com.alejandro.mtobackoffice.ui.support.QueryValues;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

/** Lo que se busca en el mapa. Nada desaparece: lo que no casa se atenua, y asi se ve donde cae lo que si. */
class MapFilterBar extends Div {

    private final MaintenanceNames names;
    private final Consumer<MapFilters> onChange;
    private final ComboBox<RefItem> station;
    private final ToggleGroup<CatenaryAssetType> types;
    private final ToggleGroup<CheckState> states;
    private final ComboBox<DefectSituation> defects = new ComboBox<>("Defectos");
    private final ToggleGroup<DefectSeverity> severities;
    private final TextField fromKp;
    private final TextField toKp;
    private final Button clear;
    private MapFilters filters = MapFilters.NONE;
    /** Mientras se pone lo que llega en la URL, no se avisa a nadie. */
    private boolean applying;

    MapFilterBar(MaintenanceNames names, Consumer<MapFilters> onChange) {
        this.names = names;
        this.onChange = onChange;
        addClassName("mto-ov-controls");
        getElement().setAttribute("role", "group");
        getElement().setAttribute("aria-label", "Buscar en el mapa");
        station = Pickers.reference("Estacion", List.of());
        station.setId("map-station");
        station.setPlaceholder("Todas");
        station.addValueChangeListener(change -> tell(filters.atStation(change.getValue() == null ? null : change.getValue().id())));
        types = ToggleGroup.multiple("map-type", "Activos", MapFilters.CHECKED_TYPES, MapFilterBar::plural, next -> tell(filters.ofTypes(next)));
        states = ToggleGroup.multiple("map-state", "Estado", CheckState.selectable(), CheckState::label, next -> tell(filters.inStates(next)));
        defects.setId("map-defects");
        defects.setItems(DefectSituation.values());
        defects.setItemLabelGenerator(DefectSituation::label);
        defects.setPlaceholder("Con y sin defectos");
        defects.setClearButtonVisible(true);
        defects.setWidth("15em");
        defects.addValueChangeListener(change -> tell(filters.withDefects(change.getValue())));
        severities = ToggleGroup.multiple("map-severity", "Gravedad", MapFilters.SEVERITIES, DefectSeverity::label,
                next -> tell(filters.ofSeverities(next)));
        fromKp = kpField("map-from-kp", "Desde KP", kp -> filters.between(kp, filters.toKp()));
        toKp = kpField("map-to-kp", "Hasta KP", kp -> filters.between(filters.fromKp(), kp));
        clear = new Button("Quitar filtros", VaadinIcon.ERASER.create(), click -> tell(MapFilters.NONE));
        clear.setId("map-clear");
        clear.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        add(station, types, states, defects, severities, fromKp, toKp, clear);
    }

    private static String plural(CatenaryAssetType type) {
        return switch (type) {
            case PROFILE -> "Perfiles";
            case DISCONNECTOR -> "Seccionadores";
            case SECTION_INSULATOR -> "Aisladores de seccion";
            default -> type.label();
        };
    }

    /** Un kp, «17+525» o en metros: se busca al salir del campo o con Intro, y uno mal escrito se dice y no se busca. */
    private TextField kpField(String id, String label, KpFilter filter) {
        TextField field = new TextField(label);
        field.setId(id);
        field.setPlaceholder("17+525");
        field.setWidth("8em");
        field.setValueChangeMode(ValueChangeMode.ON_CHANGE);
        field.setErrorMessage("KP no valido");
        field.addValueChangeListener(change -> {
            Optional<BigDecimal> kp = QueryValues.kpOf(change.getValue());
            boolean wrong = !change.getValue().isBlank() && kp.isEmpty();
            field.setInvalid(wrong);
            if (!wrong) {
                tell(filter.with(kp.orElse(null)));
            }
        });
        return field;
    }

    @FunctionalInterface
    private interface KpFilter {
        MapFilters with(BigDecimal kp);
    }

    /** Ensena lo que llega en la URL. */
    void show(MapFilters next, Long packageId) {
        filters = next;
        applying = true;
        try {
            RefItem chosen = names.stationRef(next.stationId());
            station.setItems(RefItems.with(packageId == null ? names.stations() : names.stationsIn(packageId), chosen));
            station.setValue(chosen);
            types.show(next.types());
            states.show(next.states());
            defects.setValue(next.defects());
            severities.show(next.severities());
            fromKp.setValue(OverviewTexts.kp(next.fromKp()));
            toKp.setValue(OverviewTexts.kp(next.toKp()));
            clear.setVisible(next.any());
        } finally {
            applying = false;
        }
    }

    private void tell(MapFilters next) {
        if (!applying) {
            onChange.accept(next);
        }
    }
}
