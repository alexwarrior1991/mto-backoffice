package com.alejandro.mtobackoffice.ui.production;

import com.alejandro.mtobackoffice.client.dto.production.DailyReportDto;
import com.alejandro.mtobackoffice.client.dto.production.FleetVehicleDto;
import com.alejandro.mtobackoffice.client.dto.production.ReportVehiclesRequest;
import com.alejandro.mtobackoffice.client.error.BackofficeApiException;
import com.alejandro.mtobackoffice.ui.support.Screens;
import com.alejandro.mtobackoffice.ui.support.UiErrors;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.MultiSelectComboBox;
import com.vaadin.flow.component.dialog.Dialog;

import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;

/**
 * Los vehiculos con los que se trabajo en un parte: la lista entera, que sustituye a la anterior y puede
 * quedar vacia (20 como mucho, comprobado antes de llamar). Se eligen entre la flota activa que guarda
 * mto-production; los que ya lleva el parte se ven aunque ya no esten en ella. Lo que el servicio no admite
 * (uno retirado, un parte que ya no es borrador) se dice con el dialogo abierto.
 */
public class ReportVehiclesDialog extends Dialog {

    public static final String SAVE_ID = "report-vehicles-save";
    public static final String PICKER_ID = "report-vehicles-picker";
    static final String TOO_MANY = "Un parte lleva " + ReportVehiclesRequest.MAX + " vehiculos como mucho.";

    private final MultiSelectComboBox<FleetVehicleDto> picker = new MultiSelectComboBox<>("Vehiculos");

    /**
     * @param fleet la flota activa, ya leida por la ficha
     * @param saved que hacer con el parte que devuelve el servicio
     */
    public ReportVehiclesDialog(DailyReportDto report, List<FleetVehicleDto> fleet, ProductionClients clients, Consumer<DailyReportDto> saved) {
        setHeaderTitle("Vehiculos de " + report.code());
        setCloseOnOutsideClick(false);
        setWidth("min(90vw, 640px)");
        Set<FleetVehicleDto> current = new LinkedHashSet<>(report.vehicles().stream().map(FleetVehicleDto::of).toList());
        Set<FleetVehicleDto> offered = new LinkedHashSet<>(fleet.stream().sorted(Comparator.comparing(FleetVehicleDto::label)).toList());
        offered.addAll(current);
        picker.setId(PICKER_ID);
        picker.setItems(offered);
        picker.setItemLabelGenerator(FleetVehicleDto::label);
        picker.setHelperText("Con los que se trabajo; vacio, ninguno");
        picker.setPlaceholder("Escribe su codigo");
        picker.setClearButtonVisible(true);
        picker.setWidthFull();
        // Los del parte, con lo que dice la flota de ellos si estan en ella (son iguales por id).
        picker.setValue(current);
        picker.addValueChangeListener(change -> picker.setInvalid(false));
        add(picker);

        Button save = new Button("Guardar", click -> save(report, clients, saved));
        save.setId(SAVE_ID);
        save.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        getFooter().add(new Button("Cancelar", click -> close()), save);
    }

    private void save(DailyReportDto report, ProductionClients clients, Consumer<DailyReportDto> saved) {
        Set<FleetVehicleDto> chosen = picker.getValue();
        if (chosen.size() > ReportVehiclesRequest.MAX) {
            picker.setErrorMessage(TOO_MANY);
            picker.setInvalid(true);
            return;
        }
        try {
            DailyReportDto result = clients.reports().replaceVehicles(report.id(), chosen.stream().map(FleetVehicleDto::id).toList());
            close();
            Screens.success("Guardados los vehiculos de " + report.code());
            saved.accept(result);
        } catch (BackofficeApiException failure) {
            UiErrors.show(failure);
        }
    }
}
