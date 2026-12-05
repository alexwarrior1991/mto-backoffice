package com.alejandro.mtobackoffice.ui.production;

import com.alejandro.mtobackoffice.client.dto.MergePatch;
import com.alejandro.mtobackoffice.client.dto.production.DailyReportDto;
import com.alejandro.mtobackoffice.client.dto.production.DailyReportUpdateRequest;
import com.alejandro.mtobackoffice.client.dto.production.ProductionTeamDto;
import com.alejandro.mtobackoffice.client.dto.production.WorkShift;
import com.alejandro.mtobackoffice.client.error.BackofficeApiException;
import com.alejandro.mtobackoffice.client.error.ValidationApiException;
import com.alejandro.mtobackoffice.ui.master.RefItem;
import com.alejandro.mtobackoffice.ui.support.Screens;
import com.alejandro.mtobackoffice.ui.support.UiErrors;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.Binder;

import java.util.List;
import java.util.function.Consumer;

/**
 * Alta y modificacion de un parte diario. En el alta se eligen el equipo (uno activo de construccion) y el
 * paquete, que tiene que ser uno de los suyos: el desplegable solo ofrece esos, y con uno solo no hay nada
 * que elegir. Despues ni el equipo ni el paquete cambian. El servicio copia la dotacion del equipo; un parte
 * repetido (mismo equipo, fecha y turno) es su 409 {@code RPT-001}, con el dialogo abierto. La modificacion
 * manda lo que cambio y la version leida.
 */
public class ReportEditorDialog extends Dialog {

    public static final String SAVE_ID = "report-save";

    private final Binder<ReportForm> binder = new Binder<>(ReportForm.class);
    private final ReportForm form;

    public ReportEditorDialog(DailyReportDto existing, ProductionClients clients, ProductionNames names, Consumer<DailyReportDto> saved) {
        boolean creating = existing == null;
        this.form = ReportForm.of(existing);
        setHeaderTitle(creating ? "Nuevo parte diario" : "Modificar " + existing.code());
        setCloseOnOutsideClick(false);
        setWidth("min(90vw, 640px)");

        DatePicker reportDate = new DatePicker("Fecha");
        reportDate.setId("report-date");
        Select<WorkShift> shift = new Select<>();
        shift.setLabel("Turno");
        shift.setId("report-shift");
        shift.setItems(WorkShift.selectable());
        shift.setItemLabelGenerator(value -> value == null ? "" : value.label());
        TextArea notes = new TextArea("Notas");
        notes.setId("report-notes");
        TextArea incidents = new TextArea("Incidencias");
        incidents.setId("report-incidents");
        incidents.setHelperText("Lo que paro o retraso el trabajo");

        binder.forField(reportDate).asRequired("La fecha es obligatoria").bind("reportDate");
        binder.forField(shift).asRequired("El turno es obligatorio").bind("shift");
        binder.forField(notes).bind("notes");
        binder.forField(incidents).bind("incidents");

        FormLayout layout = new FormLayout(reportDate, shift);
        layout.setResponsiveSteps(new FormLayout.ResponsiveStep("0", 1), new FormLayout.ResponsiveStep("480px", 2));
        if (creating) {
            ComboBox<ProductionTeamDto> team = new ComboBox<>("Equipo");
            team.setId("report-team");
            team.setItemLabelGenerator(ProductionTeamDto::label);
            team.setItems(activeTeams(clients));
            ComboBox<RefItem> executionPackage = new ComboBox<>("Paquete de ejecucion");
            executionPackage.setId("report-package");
            executionPackage.setItemLabelGenerator(RefItem::label);
            executionPackage.setHelperText("Uno de los del equipo");
            executionPackage.setEnabled(false);
            team.addValueChangeListener(change -> {
                List<RefItem> packages = change.getValue() == null ? List.of()
                        : change.getValue().executionPackageIds().stream().map(names::packageRef).toList();
                RefItem chosen = executionPackage.getValue();
                executionPackage.setItems(packages);
                executionPackage.setEnabled(!packages.isEmpty());
                // Con un solo paquete no hay nada que elegir; si el elegido deja de ser del equipo, se vacia.
                executionPackage.setValue(packages.size() == 1 ? packages.getFirst() : packages.contains(chosen) ? chosen : null);
            });
            binder.forField(team).asRequired("El equipo es obligatorio").bind("teamId");
            binder.forField(executionPackage).asRequired("El paquete es obligatorio").bind("executionPackageId");
            layout.add(team, executionPackage);
        } else {
            TextField team = new TextField("Equipo");
            team.setValue(existing.teamLabel());
            team.setReadOnly(true);
            TextField executionPackage = new TextField("Paquete de ejecucion");
            executionPackage.setValue(names.packageName(existing.executionPackageId()));
            executionPackage.setReadOnly(true);
            layout.add(team, executionPackage);
        }
        layout.add(notes, incidents);
        layout.setColspan(notes, 2);
        layout.setColspan(incidents, 2);
        add(layout);
        binder.readBean(form);

        Button save = new Button("Guardar", click -> save(existing, clients, saved));
        save.setId(SAVE_ID);
        save.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        getFooter().add(new Button("Cancelar", click -> close()), save);
    }

    private static List<ProductionTeamDto> activeTeams(ProductionClients clients) {
        try {
            return clients.catalog().teams(true, null);
        } catch (BackofficeApiException failure) {
            UiErrors.show(failure);
            return List.of();
        }
    }

    private void save(DailyReportDto existing, ProductionClients clients, Consumer<DailyReportDto> saved) {
        if (!binder.writeBeanIfValid(form)) {
            return;
        }
        try {
            DailyReportDto result;
            if (existing == null) {
                result = clients.reports().create(form.toRequest());
            } else {
                MergePatch<DailyReportUpdateRequest> patch = form.toPatch(existing);
                if (patch.changesNothing()) {
                    close();
                    return;
                }
                result = clients.reports().update(existing.id(), patch);
            }
            close();
            Screens.success("Guardado el parte " + result.code());
            saved.accept(result);
        } catch (ValidationApiException validation) {
            Screens.showValidation(binder, validation);
        } catch (BackofficeApiException failure) {
            UiErrors.show(failure);
        }
    }
}
