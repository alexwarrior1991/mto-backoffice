package com.alejandro.mtobackoffice.ui.maintenance;

import com.alejandro.mtobackoffice.ui.resources.ResourcesPickers;
import com.vaadin.flow.component.HasValidation;
import com.vaadin.flow.component.Component;
import com.alejandro.mtobackoffice.client.dto.maintenance.AssetSummaryDto;
import com.alejandro.mtobackoffice.client.dto.maintenance.MaintenanceOrderStatus;
import com.alejandro.mtobackoffice.client.dto.maintenance.MaintenanceOrderType;
import com.alejandro.mtobackoffice.client.dto.maintenance.MaintenancePriority;
import com.alejandro.mtobackoffice.client.dto.maintenance.MaterialUsageDto;
import com.alejandro.mtobackoffice.client.dto.MergePatch;
import com.alejandro.mtobackoffice.client.dto.maintenance.OrderDto;
import com.alejandro.mtobackoffice.client.dto.maintenance.OrderUpdateRequest;
import com.alejandro.mtobackoffice.client.dto.maintenance.TeamSummaryDto;
import com.alejandro.mtobackoffice.client.dto.stock.ProjectSummaryDto;
import com.alejandro.mtobackoffice.client.error.BackofficeApiException;
import com.alejandro.mtobackoffice.client.error.ValidationApiException;
import com.alejandro.mtobackoffice.ui.stock.StockPickers;
import com.alejandro.mtobackoffice.ui.support.Screens;
import com.alejandro.mtobackoffice.ui.support.UiErrors;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.Binder;

import java.util.function.Consumer;

/**
 * Alta y modificacion de una orden. El alta elige el activo (buscado en el servidor, solo los
 * activos); despues ya no cambia. En borrador y planificada se modifica todo lo demas; asignada o
 * en curso, solo descripcion, prioridad y notas de cierre, porque es lo que el servicio admite (el
 * resto seria 409 {@code TRN-001}). Se manda solo lo que cambio, y lo que tenia valor no se deja
 * vaciar: para el servicio {@code null} es «no tocar». El proyecto de almacen no se ofrece mientras
 * alguna linea de material espera respuesta del almacen (409 {@code MAT-001}).
 */
public class OrderEditorDialog extends Dialog {

    public static final String SAVE_ID = "order-save";
    static final int TITLE_LENGTH = 255;
    static final int USER_LENGTH = 100;
    /**
     * Lo que hace el servicio con la persona vacia: una orden de un equipo de mto-resources va al usuario
     * de su jefe (y la que tenia al jefe del equipo anterior, al del nuevo). Aqui solo se dice.
     */
    static final String ASSIGNED_USER_PREFIX = "assignedUser:";
    static final String NOT_A_PERSON = "No es el usuario de nadie activo de Recursos";
    static final String LEADER_HINT = "Vacia: el jefe del equipo, si es de Recursos";

    private final Binder<OrderForm> binder = new Binder<>(OrderForm.class);
    private final OrderForm form;
    private final HasValidation assignedUser;

    /**
     * @param existing la orden a modificar, o {@code null} para un alta
     * @param saved    que hacer con la orden guardada
     */
    public OrderEditorDialog(OrderDto existing, MaintenanceClients clients, MaintenanceCatalogs catalogs, MaintenanceNames names,
                             Consumer<OrderDto> saved) {
        boolean creating = existing == null;
        boolean full = creating || existing.status().allowsFullUpdate();
        this.form = OrderForm.of(existing, names);
        setHeaderTitle(creating ? "Nueva orden" : "Modificar " + existing.code());
        setCloseOnOutsideClick(false);
        setWidth("min(90vw, 720px)");

        TextField title = new TextField("Titulo");
        title.setId("order-title");
        title.setMaxLength(TITLE_LENGTH);
        title.setRequiredIndicatorVisible(true);
        TextArea description = new TextArea("Descripcion");
        description.setId("order-description");
        ComboBox<MaintenanceOrderType> type = new ComboBox<>("Tipo", MaintenanceOrderType.selectable());
        type.setId("order-type");
        type.setItemLabelGenerator(MaintenanceOrderType::label);
        type.setHelperText("Una urgente arranca sin planificar y es siempre critica");
        ComboBox<MaintenancePriority> priority = new ComboBox<>("Prioridad", MaintenancePriority.selectable());
        priority.setId("order-priority");
        priority.setItemLabelGenerator(MaintenancePriority::label);
        ComboBox<AssetSummaryDto> asset = MaintenancePickers.asset("Activo", clients.assets(), null);
        asset.setId("order-asset");
        asset.setRequiredIndicatorVisible(true);
        DatePicker plannedDate = new DatePicker("Prevista");
        plannedDate.setId("order-planned-date");
        ComboBox<TeamSummaryDto> team = MaintenancePickers.team("Equipo", catalogs.assignableTeams());
        team.setId("order-team");
        this.assignedUser = assignedUserField("Asignada a", "order-assigned-user", clients, names, binder);
        TextArea closingNotes = new TextArea("Notas de cierre");
        closingNotes.setId("order-closing-notes");

        FormLayout layout = new FormLayout();
        layout.setResponsiveSteps(new FormLayout.ResponsiveStep("0", 1), new FormLayout.ResponsiveStep("480px", 2));
        if (creating) {
            binder.forField(type).asRequired("El tipo es obligatorio").bind("type");
            binder.forField(asset).asRequired("El activo es obligatorio").bind("assetId");
            layout.add(asset, type);
        }
        if (full) {
            binder.forField(title).asRequired("El titulo es obligatorio").bind("title");
            binder.forField(plannedDate).bind("plannedDate");
            binder.forField(team).bind("teamId");
            layout.add(title, priority, plannedDate, team, (Component) assignedUser);
            if (names.readsStock()) {
                ComboBox<ProjectSummaryDto> project = StockPickers.project("Proyecto de almacen", clients.projects());
                project.setId("order-stock-project");
                project.setHelperText("Vacio: el del paquete de ejecucion, al planificar");
                if (!creating && hasMaterialsInDoubt(existing, clients)) {
                    // Una reserva sin respuesta se repite contra el mismo proyecto: el servicio rechaza cambiarlo (409 MAT-001).
                    project.setReadOnly(true);
                    project.setHelperText("Hay lineas de material esperando respuesta del almacen: el proyecto no cambia hasta que contesten");
                }
                binder.forField(project).bind("stockProjectId");
                layout.add(project);
            }
        } else {
            add(new Paragraph("La orden esta " + existing.status().label().toLowerCase()
                    + ": ya solo se cambian la descripcion, la prioridad y las notas de cierre."));
            binder.forField(closingNotes).bind("closingNotes");
            layout.add(priority, closingNotes);
            layout.setColspan(closingNotes, 2);
        }
        binder.forField(priority).asRequired("La prioridad es obligatoria").bind("priority");
        binder.forField(description).bind("description");
        layout.add(description);
        layout.setColspan(description, 2);
        binder.readBean(form);
        add(layout);

        Button save = new Button("Guardar", click -> save(existing, full, clients, saved));
        save.setId(SAVE_ID);
        save.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        getFooter().add(new Button("Cancelar", click -> close()), save);
    }

    /**
     * La persona de una orden, ligada a {@code assignedUser}. Con {@code resources-read} se elige entre las
     * personas activas de Recursos que tienen usuario y no lo tienen desactivado, y el valor es su nombre de usuario (el leido se ve
     * aunque no este entre ellas); sin el, se escribe, como siempre. Que sea el usuario de una persona activa
     * lo comprueba el servicio (400 {@code VAL-001}, {@link #assignedUserRejected}).
     */
    static HasValidation assignedUserField(String label, String id, MaintenanceClients clients, MaintenanceNames names, Binder<?> binder) {
        return assignedUserField(label, id, LEADER_HINT, clients, names, binder);
    }

    /** Lo mismo con la ayuda que diga quien lo usa: la persona de una tarea no tiene jefe que la sustituya, y va sin ella ({@code null}). */
    static HasValidation assignedUserField(String label, String id, String hint, MaintenanceClients clients, MaintenanceNames names,
                                           Binder<?> binder) {
        if (names.readsResources()) {
            ComboBox<String> picker = ResourcesPickers.username(label, clients.people());
            picker.setId(id);
            picker.setHelperText(hint);
            binder.forField(picker).withConverter(value -> value == null ? "" : value, value -> value == null || value.isBlank() ? null : value)
                    .bind("assignedUser");
            return picker;
        }
        TextField text = new TextField(label);
        text.setId(id);
        text.setMaxLength(USER_LENGTH);
        text.setHelperText(hint);
        binder.forField(text).bind("assignedUser");
        return text;
    }

    /**
     * El 400 {@code VAL-001} de una persona que no vale llega sin errores por campo, con el campo delante de
     * su mensaje ({@code assignedUser: ...}): se dice en su campo (lo que sigue al prefijo), con el dialogo abierto.
     *
     * @return si era ese rechazo y ya esta dicho
     */
    static boolean assignedUserRejected(ValidationApiException validation, HasValidation field) {
        String detail = validation.getProblem().detail();
        if (field == null || validation.getProblem().hasFieldErrors() || detail == null || !detail.startsWith(ASSIGNED_USER_PREFIX)) {
            return false;
        }
        String reason = detail.substring(ASSIGNED_USER_PREFIX.length()).trim();
        field.setErrorMessage(reason.isEmpty() ? NOT_A_PERSON : reason);
        field.setInvalid(true);
        return true;
    }

    /**
     * Si alguna linea de material de la orden tiene una peticion al almacen sin respuesta. En borrador
     * no se ha pedido nada al almacen; si las lineas no se pueden leer, decide el servicio al guardar.
     */
    private static boolean hasMaterialsInDoubt(OrderDto order, MaintenanceClients clients) {
        if (order.status() == MaintenanceOrderStatus.DRAFT) {
            return false;
        }
        try {
            return clients.orders().materials(order.id()).stream().anyMatch(MaterialUsageDto::isInDoubt);
        } catch (BackofficeApiException failure) {
            return false;
        }
    }

    private void save(OrderDto existing, boolean full, MaintenanceClients clients, Consumer<OrderDto> saved) {
        if (!binder.writeBeanIfValid(form)) {
            return;
        }
        try {
            OrderDto result;
            if (existing == null) {
                result = clients.orders().create(form.toRequest());
            } else {
                MergePatch<OrderUpdateRequest> patch = form.toPatch(existing, full);
                if (patch.changesNothing()) {
                    close();
                    return;
                }
                result = clients.orders().update(existing.id(), patch);
            }
            close();
            Screens.success("Guardada " + result.code());
            saved.accept(result);
        } catch (ValidationApiException validation) {
            if (!assignedUserRejected(validation, assignedUser)) {
                Screens.showValidation(binder, validation);
            }
        } catch (BackofficeApiException failure) {
            UiErrors.show(failure);
        }
    }
}
