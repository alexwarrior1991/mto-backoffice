package com.alejandro.mtobackoffice.ui.maintenance;

import com.alejandro.mtobackoffice.client.dto.maintenance.AssetSummaryDto;
import com.alejandro.mtobackoffice.client.dto.MergePatch;
import com.alejandro.mtobackoffice.client.dto.maintenance.OrderDto;
import com.alejandro.mtobackoffice.client.dto.maintenance.TaskDto;
import com.alejandro.mtobackoffice.client.dto.maintenance.TaskTypeDto;
import com.alejandro.mtobackoffice.client.dto.maintenance.TaskUpdateRequest;
import com.alejandro.mtobackoffice.client.error.BackofficeApiException;
import com.alejandro.mtobackoffice.client.error.ValidationApiException;
import com.alejandro.mtobackoffice.ui.support.Screens;
import com.alejandro.mtobackoffice.ui.support.UiErrors;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.HasValidation;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.combobox.MultiSelectComboBox;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.data.binder.Binder;

/**
 * Alta y modificacion de una tarea abierta de una orden. El activo se elige en el alta (buscado en
 * el servidor) y ya no cambia; los tipos de tarea son los del plan, y si cambian van enteros. En la
 * modificacion se anaden las notas y los defectos encontrados, y se manda solo lo que cambio. Su
 * persona se elige o se escribe como la de la orden, y su rechazo (400 {@code VAL-001}) cae en su campo.
 */
public class TaskEditorDialog extends Dialog {

    public static final String SAVE_ID = "task-save";
    static final int DESCRIPTION_LENGTH = 500;

    private final Binder<TaskForm> binder = new Binder<>(TaskForm.class);
    private final TaskForm form;
    private final HasValidation assignedUser;

    public TaskEditorDialog(OrderDto order, TaskDto existing, MaintenanceClients clients, MaintenanceCatalogs catalogs, MaintenanceNames names,
                            Runnable saved) {
        boolean creating = existing == null;
        this.form = TaskForm.of(existing, catalogs.taskTypes());
        setHeaderTitle(creating ? "Nueva tarea en " + order.code() : "Tarea " + existing.sequence() + " de " + order.code());
        setCloseOnOutsideClick(false);
        setWidth("min(90vw, 720px)");

        TextArea description = new TextArea("Descripcion");
        description.setId("task-description");
        description.setMaxLength(DESCRIPTION_LENGTH);
        description.setRequiredIndicatorVisible(true);
        MultiSelectComboBox<TaskTypeDto> types = MaintenancePickers.taskTypes("Tipos de tarea", catalogs.taskTypes());
        types.setId("task-types");

        FormLayout layout = new FormLayout();
        layout.setResponsiveSteps(new FormLayout.ResponsiveStep("0", 1), new FormLayout.ResponsiveStep("480px", 2));
        binder.forField(description).asRequired("La descripcion es obligatoria").bind("description");
        // Como la de una orden: el usuario de una persona activa de Recursos, elegido o escrito. Sin la ayuda
        // de la orden: una tarea sin persona se queda sin ella.
        this.assignedUser = OrderEditorDialog.assignedUserField("Asignada a", "task-assigned-user", null, clients, names, binder);
        Component assignedUser = (Component) this.assignedUser;
        binder.forField(types).bind("taskTypeCodes");
        layout.add(description);
        layout.setColspan(description, 2);
        if (creating) {
            ComboBox<AssetSummaryDto> asset = MaintenancePickers.asset("Activo", clients.assets(), null);
            asset.setId("task-asset");
            asset.setHelperText("Opcional: el perfil, seccionador o aislador en el que se trabaja");
            Checkbox withChecklist = new Checkbox("Con la checklist de la plantilla del activo");
            withChecklist.setId("task-with-checklist");
            binder.forField(asset).bind("assetId");
            binder.forField(withChecklist).bind("withChecklist");
            layout.add(asset, assignedUser, types, withChecklist);
        } else {
            TextArea notes = new TextArea("Notas");
            notes.setId("task-notes");
            TextArea defectsFound = new TextArea("Defectos encontrados");
            defectsFound.setId("task-defects-found");
            binder.forField(notes).bind("notes");
            binder.forField(defectsFound).bind("defectsFound");
            layout.add(assignedUser, types, notes, defectsFound);
        }
        layout.setColspan(types, 2);
        binder.readBean(form);
        add(layout);

        Button save = new Button("Guardar", click -> save(order, existing, clients, saved));
        save.setId(SAVE_ID);
        save.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        getFooter().add(new Button("Cancelar", click -> close()), save);
    }

    private void save(OrderDto order, TaskDto existing, MaintenanceClients clients, Runnable saved) {
        if (!binder.writeBeanIfValid(form)) {
            return;
        }
        try {
            if (existing == null) {
                TaskDto created = clients.orders().createTask(order.id(), form.toRequest());
                Screens.success("Tarea " + created.sequence() + " anadida a " + order.code());
            } else {
                MergePatch<TaskUpdateRequest> patch = form.toPatch(existing);
                if (!patch.changesNothing()) {
                    clients.orders().updateTask(order.id(), existing.id(), patch);
                    Screens.success("Tarea " + existing.sequence() + " guardada");
                }
            }
            close();
            saved.run();
        } catch (ValidationApiException validation) {
            if (!OrderEditorDialog.assignedUserRejected(validation, assignedUser)) {
                Screens.showValidation(binder, validation);
            }
        } catch (BackofficeApiException failure) {
            UiErrors.show(failure);
        }
    }
}
