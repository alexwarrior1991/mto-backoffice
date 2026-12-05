package com.alejandro.mtobackoffice.ui.production;

import com.alejandro.mtobackoffice.client.dto.production.ActivityDto;
import com.alejandro.mtobackoffice.client.dto.production.TargetDto;
import com.alejandro.mtobackoffice.client.dto.production.TargetRequest;
import com.alejandro.mtobackoffice.client.error.BackofficeApiException;
import com.alejandro.mtobackoffice.configuration.security.ProductionRoles;
import com.alejandro.mtobackoffice.ui.MainLayout;
import com.alejandro.mtobackoffice.ui.master.Pickers;
import com.alejandro.mtobackoffice.ui.master.RefItem;
import com.alejandro.mtobackoffice.ui.support.Screens;
import com.alejandro.mtobackoffice.ui.support.UiErrors;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.data.renderer.ComponentRenderer;
import com.vaadin.flow.router.Menu;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.security.AuthenticationContext;
import jakarta.annotation.security.RolesAllowed;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * La planificacion, como en mto-frontend: de un paquete, cuando empieza y cuando acaba cada actividad; con
 * eso el panel dice si va adelantada, en plazo o atrasada. Es simple a proposito: lo previsto a una fecha es
 * lineal entre las dos. Poner y cambiar un objetivo pide {@code production-supervise} y
 * {@code production-write}; quitarlo, {@code production-delete}. Una actividad sin objetivo no se compara
 * con nada.
 */
@Route(value = ProductionRoutes.TARGETS, layout = MainLayout.class)
@PageTitle("Planificacion")
@Menu(title = "Planificacion", order = 79.3, icon = "vaadin:calendar")
@RolesAllowed(ProductionRoles.PRODUCTION_READ)
public class TargetsView extends VerticalLayout {

    public static final String SAVE_ID = "target-save";
    static final String CHOOSE = "Los objetivos son de un paquete de ejecucion: elige uno.";

    /** Una actividad activa con su objetivo en el paquete elegido, o sin el. */
    record Row(ActivityDto activity, TargetDto target) {
    }

    private final ProductionClients clients;
    private final boolean canWrite;
    private final boolean canDelete;
    private final ComboBox<RefItem> executionPackage;
    private final Span hint = new Span(CHOOSE);
    private final Grid<Row> grid = new Grid<>();

    public TargetsView(ProductionClients clients, AuthenticationContext authentication) {
        this.clients = clients;
        this.canWrite = authentication.hasAllRoles(ProductionRoles.PRODUCTION_SUPERVISE, ProductionRoles.PRODUCTION_WRITE);
        this.canDelete = authentication.hasRole(ProductionRoles.PRODUCTION_DELETE);
        setSizeFull();
        executionPackage = Pickers.reference("Paquete de ejecucion", ProductionNames.of(clients, authentication).packages());
        executionPackage.setId("targets-package");
        executionPackage.setPlaceholder("Elige un paquete");
        executionPackage.addValueChangeListener(change -> refresh());
        hint.setId("targets-hint");

        grid.setId("targets-grid");
        grid.addColumn(row -> row.activity().name()).setHeader("Actividad").setKey("activity").setAutoWidth(true);
        grid.addColumn(row -> row.activity().scope() == null ? "" : row.activity().scope().label()).setHeader("Se mide sobre").setKey("scope")
                .setAutoWidth(true);
        grid.addColumn(row -> row.target() == null ? "" : ProductionFormats.date(row.target().plannedStart())).setHeader("Inicio previsto")
                .setKey("plannedStart").setAutoWidth(true);
        grid.addColumn(row -> row.target() == null ? "" : ProductionFormats.date(row.target().plannedEnd())).setHeader("Fin previsto")
                .setKey("plannedEnd").setAutoWidth(true);
        grid.addColumn(row -> row.target() == null ? "Sin objetivo" : "").setHeader("").setKey("state").setAutoWidth(true);
        grid.addColumn(new ComponentRenderer<>(this::rowActions)).setHeader("").setKey("actions").setAutoWidth(true).setFlexGrow(0);
        grid.getColumnByKey("actions").setVisible(canWrite || canDelete);
        grid.setSizeFull();
        grid.setVisible(false);
        add(new H2("Planificacion"), executionPackage, hint, grid);
        expand(grid);
    }

    private Component rowActions(Row row) {
        HorizontalLayout actions = new HorizontalLayout();
        actions.setSpacing(false);
        String name = row.activity().name();
        if (canWrite) {
            actions.add(Screens.rowButton("target-edit-" + row.activity().code(), row.target() == null ? VaadinIcon.CALENDAR : VaadinIcon.EDIT,
                    (row.target() == null ? "Poner" : "Cambiar") + " el objetivo de " + name, click -> edit(row)));
        }
        if (canDelete && row.target() != null) {
            Button remove = Screens.rowButton("target-remove-" + row.activity().code(), VaadinIcon.TRASH, "Quitar el objetivo de " + name,
                    click -> Screens.confirm("Quitar el objetivo de " + name,
                            "La actividad se queda sin previsto en este paquete: el panel deja de decir si va adelantada o atrasada.", "Quitar",
                            () -> remove(row)));
            remove.addThemeVariants(ButtonVariant.LUMO_ERROR);
            actions.add(remove);
        }
        return actions;
    }

    /** El inicio y el fin previstos de una actividad en el paquete. El fin no es anterior al inicio. */
    private void edit(Row row) {
        RefItem chosen = executionPackage.getValue();
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle("Objetivo de " + row.activity().name());
        dialog.setCloseOnOutsideClick(false);
        DatePicker start = new DatePicker("Inicio previsto");
        start.setId("target-start");
        DatePicker end = new DatePicker("Fin previsto");
        end.setId("target-end");
        if (row.target() != null) {
            start.setValue(row.target().plannedStart());
            end.setValue(row.target().plannedEnd());
        }
        dialog.add(new VerticalLayout(new Span("Paquete: " + chosen.label()), start, end));
        Button save = new Button("Guardar", click -> {
            start.setInvalid(start.getValue() == null);
            start.setErrorMessage(start.getValue() == null ? "El inicio es obligatorio" : null);
            String problem = end.getValue() == null ? "El fin es obligatorio"
                    : start.getValue() != null && end.getValue().isBefore(start.getValue()) ? "El fin no puede ser anterior al inicio" : null;
            end.setInvalid(problem != null);
            end.setErrorMessage(problem);
            if (start.isInvalid() || end.isInvalid()) {
                return;
            }
            try {
                clients.catalog().putTarget(chosen.id(), row.activity().code(),
                        new TargetRequest(start.getValue(), end.getValue(), row.target() == null ? null : row.target().version()));
                dialog.close();
                Screens.success("Guardado el objetivo de " + row.activity().name());
                refresh();
            } catch (BackofficeApiException failure) {
                UiErrors.show(failure);
            }
        });
        save.setId(SAVE_ID);
        save.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        dialog.getFooter().add(new Button("Cancelar", click -> dialog.close()), save);
        dialog.open();
    }

    private void remove(Row row) {
        try {
            clients.catalog().removeTarget(executionPackage.getValue().id(), row.activity().code());
            Screens.success("Quitado el objetivo de " + row.activity().name());
        } catch (BackofficeApiException failure) {
            UiErrors.show(failure);
        }
        refresh();
    }

    void refresh() {
        RefItem chosen = executionPackage.getValue();
        hint.setVisible(chosen == null);
        grid.setVisible(chosen != null);
        if (chosen == null) {
            grid.setItems(List.of());
            return;
        }
        try {
            Map<String, TargetDto> targets = clients.catalog().targets(chosen.id()).stream()
                    .collect(Collectors.toMap(TargetDto::activityCode, Function.identity(), (first, second) -> first));
            grid.setItems(clients.catalog().activities().stream().filter(ActivityDto::isActive)
                    .map(activity -> new Row(activity, targets.get(activity.code()))).toList());
        } catch (BackofficeApiException failure) {
            UiErrors.show(failure);
            grid.setItems(List.of());
        }
    }
}
