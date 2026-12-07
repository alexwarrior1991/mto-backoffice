package com.alejandro.mtobackoffice.ui.production;

import com.alejandro.mtobackoffice.client.dto.MergePatch;
import com.alejandro.mtobackoffice.client.dto.production.ActivityDto;
import com.alejandro.mtobackoffice.client.dto.production.ActivityUpdateRequest;
import com.alejandro.mtobackoffice.client.error.BackofficeApiException;
import com.alejandro.mtobackoffice.client.error.ValidationApiException;
import com.alejandro.mtobackoffice.configuration.security.ProductionRoles;
import com.alejandro.mtobackoffice.ui.MainLayout;
import com.alejandro.mtobackoffice.ui.support.Changes;
import com.alejandro.mtobackoffice.ui.support.Numbers;
import com.alejandro.mtobackoffice.ui.support.RevisionsDialog;
import com.alejandro.mtobackoffice.ui.support.Screens;
import com.alejandro.mtobackoffice.ui.support.UiErrors;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.HasValidation;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.BigDecimalField;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.ValueContext;
import com.vaadin.flow.data.renderer.ComponentRenderer;
import com.vaadin.flow.router.Menu;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.security.AuthenticationContext;
import jakarta.annotation.security.RolesAllowed;

import java.util.List;
import java.util.Map;

/**
 * El catalogo de actividades de la obra, en su orden habitual de montaje, como en mto-frontend. Llega
 * entero. Quien supervisa ({@code production-supervise} y {@code production-write}, {@code hasAllRoles})
 * cambia de cada una su nombre, su orden, su peso en el avance total y si esta activa; su codigo, sobre que
 * se mide y a que aplica no cambian nunca, porque lo ya registrado se mide con ellos. El orden es
 * orientativo: registrar una actividad sin la anterior avisa, no bloquea. Tiene historial.
 */
@Route(value = ProductionRoutes.ACTIVITIES, layout = MainLayout.class)
@PageTitle("Actividades de obra")
@Menu(title = "Actividades", order = 79.5, icon = "vaadin:list-ol")
@RolesAllowed(ProductionRoles.PRODUCTION_READ)
public class ActivitiesView extends VerticalLayout {

    public static final String SAVE_ID = "activity-save";
    static final int NAME_LENGTH = 150;

    private final ProductionClients clients;
    private final boolean canWrite;
    private final Grid<ActivityDto> grid = new Grid<>();

    public ActivitiesView(ProductionClients clients, AuthenticationContext authentication) {
        this.clients = clients;
        this.canWrite = authentication.hasAllRoles(ProductionRoles.PRODUCTION_SUPERVISE, ProductionRoles.PRODUCTION_WRITE);
        setSizeFull();

        grid.setId("activities-grid");
        grid.addColumn(ActivityDto::sortOrder).setHeader("Orden").setKey("sortOrder").setAutoWidth(true).setFlexGrow(0);
        grid.addColumn(ActivityDto::name).setHeader("Actividad").setKey("name").setAutoWidth(true);
        grid.addColumn(ActivityDto::code).setHeader("Codigo").setKey("code").setAutoWidth(true);
        grid.addColumn(activity -> activity.stage() == null ? "" : activity.stage().label()).setHeader("Fase").setKey("stage").setAutoWidth(true);
        grid.addColumn(activity -> activity.scope() == null ? "" : activity.scope().label()).setHeader("Se mide sobre").setKey("scope")
                .setAutoWidth(true);
        grid.addColumn(activity -> activity.unit() == null ? "" : activity.unit().label()).setHeader("Unidad").setKey("unit").setAutoWidth(true);
        grid.addColumn(activity -> activity.applicability() == null ? "" : activity.applicability().label()).setHeader("Aplica a")
                .setKey("applicability").setAutoWidth(true);
        grid.addColumn(activity -> ProductionFormats.number(activity.weight())).setHeader("Peso").setKey("weight").setAutoWidth(true);
        grid.addColumn(activity -> activity.isActive() ? "Activa" : "Inactiva").setHeader("Estado").setKey("active").setAutoWidth(true);
        grid.addColumn(new ComponentRenderer<>(this::rowActions)).setHeader("").setKey("actions").setAutoWidth(true).setFlexGrow(0);
        if (canWrite) {
            grid.addItemDoubleClickListener(event -> edit(event.getItem()));
        }
        grid.setSizeFull();
        add(new H2("Actividades de obra"), new Span("El orden es el habitual de montaje y es orientativo: registrar una actividad sin la anterior "
                + "avisa, no bloquea. El peso es lo que cuenta cada actividad en el avance total."), grid);
        expand(grid);
        refresh();
    }

    /** La columna existe siempre: el historial es lectura. */
    private Component rowActions(ActivityDto activity) {
        HorizontalLayout actions = new HorizontalLayout();
        actions.setSpacing(false);
        actions.add(Screens.rowButton("activity-history-" + activity.code(), VaadinIcon.CLOCK, "Historial de " + activity.name(),
                click -> new RevisionsDialog<>(activity.name(), (page, size) -> clients.catalog().activityRevisions(activity.code(), page, size),
                        ProductionFormats::describe).open()));
        if (canWrite) {
            actions.add(Screens.rowButton("activity-edit-" + activity.code(), VaadinIcon.EDIT, "Modificar " + activity.name(),
                    click -> edit(activity)));
        }
        return actions;
    }

    /** Lo unico que cambia de una actividad. Merge-patch con la version leida; sin cambios, se cierra sin llamar. */
    private void edit(ActivityDto activity) {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle("Modificar " + activity.name());
        dialog.setCloseOnOutsideClick(false);
        TextField name = new TextField("Nombre");
        name.setId("activity-name");
        name.setMaxLength(NAME_LENGTH);
        name.setValue(activity.name() == null ? "" : activity.name());
        name.setWidthFull();
        IntegerField sortOrder = new IntegerField("Orden");
        sortOrder.setId("activity-sort-order");
        sortOrder.setValue(activity.sortOrder());
        BigDecimalField weight = new BigDecimalField("Peso");
        weight.setId("activity-weight");
        weight.setHelperText("Lo que cuenta en el avance total; 0 la deja fuera");
        weight.setValue(activity.weight());
        Checkbox active = new Checkbox("Activa", activity.isActive());
        active.setId("activity-active");
        active.setHelperText("Inactiva no se ofrece al registrar ni cuenta en el avance");
        dialog.add(new VerticalLayout(name, sortOrder, weight, active));

        Button save = new Button("Guardar", click -> {
            boolean valid = check(name, name.getValue() == null || name.getValue().isBlank() ? "El nombre es obligatorio" : null);
            valid &= check(sortOrder, sortOrder.getValue() == null ? "El orden es un numero entero" : null);
            valid &= check(weight, weight.getValue() == null ? "El peso es obligatorio" : weight.getValue().signum() < 0 ? "No puede ser negativo"
                    : Numbers.digits(4, 2).apply(weight.getValue(), new ValueContext(weight)).isError() ? "Como mucho 4 enteros y 2 decimales" : null);
            if (!valid) {
                return;
            }
            Changes changes = new Changes();
            MergePatch<ActivityUpdateRequest> patch = changes.patch(new ActivityUpdateRequest(
                    changes.text("name", name.getValue(), activity.name()),
                    changes.value("sortOrder", sortOrder.getValue(), activity.sortOrder()),
                    changes.number("weight", weight.getValue(), activity.weight()),
                    changes.value("active", active.getValue(), activity.isActive())), activity.version());
            if (patch.changesNothing()) {
                dialog.close();
                return;
            }
            try {
                ActivityDto saved = clients.catalog().updateActivity(activity.code(), patch);
                dialog.close();
                Screens.success("Guardada " + saved.name());
                refresh();
            } catch (ValidationApiException validation) {
                Screens.showValidation(Map.of("name", name, "sortOrder", sortOrder, "weight", weight), validation);
            } catch (BackofficeApiException failure) {
                UiErrors.show(failure);
            }
        });
        save.setId(SAVE_ID);
        save.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        dialog.getFooter().add(new Button("Cancelar", click -> dialog.close()), save);
        dialog.open();
    }

    private static boolean check(HasValidation field, String problem) {
        field.setInvalid(problem != null);
        field.setErrorMessage(problem);
        return problem == null;
    }

    void refresh() {
        try {
            grid.setItems(clients.catalog().activities());
        } catch (BackofficeApiException failure) {
            UiErrors.show(failure);
            grid.setItems(List.of());
        }
    }
}
