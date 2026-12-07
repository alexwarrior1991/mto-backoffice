package com.alejandro.mtobackoffice.ui.production;

import com.alejandro.mtobackoffice.client.configuration.MasterFilters;
import com.alejandro.mtobackoffice.client.dto.production.WireRunDto;
import com.alejandro.mtobackoffice.client.dto.production.WorkUnit;
import com.alejandro.mtobackoffice.client.error.BackofficeApiException;
import com.alejandro.mtobackoffice.configuration.security.ProductionRoles;
import com.alejandro.mtobackoffice.ui.MainLayout;
import com.alejandro.mtobackoffice.ui.master.EnabledFilter;
import com.alejandro.mtobackoffice.ui.master.Pickers;
import com.alejandro.mtobackoffice.ui.master.RefItem;
import com.alejandro.mtobackoffice.ui.support.LazyPages;
import com.alejandro.mtobackoffice.ui.support.RevisionsDialog;
import com.alejandro.mtobackoffice.ui.support.Screens;
import com.alejandro.mtobackoffice.ui.support.UiErrors;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.HasValue;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.provider.QuerySortOrder;
import com.vaadin.flow.data.renderer.ComponentRenderer;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.Menu;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.security.AuthenticationContext;
import jakarta.annotation.security.RolesAllowed;

import java.util.List;

/**
 * Los cantones, el tramo de hilo entre dos anclajes de una via, como en mto-frontend: sobre ellos se miden
 * en metros el tendido, el pendolado y la regulacion. Son de mto-production (mto-configuration no los
 * tiene). Paginados, buscados y filtrados en el servidor. Escribirlos pide {@code production-supervise} y
 * {@code production-write} ({@code hasAllRoles}). «Proponer desde los anclajes» pide al servicio los que
 * saldrian de los perfiles con anclaje de una via: no guarda nada, y cada uno se da de alta con su boton.
 * Borrar pide {@code production-delete}, y el que tiene avance no se borra (409 {@code PRG-001}): se
 * desactiva. El historial es lectura y lo ofrece toda fila.
 */
@Route(value = ProductionRoutes.WIRE_RUNS, layout = MainLayout.class)
@PageTitle("Cantones")
@Menu(title = "Cantones", order = 79.2, icon = "vaadin:line-h")
@RolesAllowed(ProductionRoles.PRODUCTION_READ)
public class WireRunsView extends VerticalLayout {

    static final int PAGE_SIZE = 50;

    private final ProductionClients clients;
    private final ProductionNames names;
    private final boolean canWrite;
    private final boolean canDelete;
    private final TextField search = new TextField("Buscar");
    private final ComboBox<RefItem> track;
    private final Select<EnabledFilter> state = EnabledFilter.select("Estado", "Todos", "Activos", "Desactivados");
    private final Span count = new Span();
    private final Grid<WireRunDto> grid = new Grid<>();
    private LazyPages<WireRunDto> pages;

    public WireRunsView(ProductionClients clients, AuthenticationContext authentication) {
        this.clients = clients;
        this.names = ProductionNames.of(clients, authentication);
        this.canWrite = authentication.hasAllRoles(ProductionRoles.PRODUCTION_SUPERVISE, ProductionRoles.PRODUCTION_WRITE);
        this.canDelete = authentication.hasRole(ProductionRoles.PRODUCTION_DELETE);
        setSizeFull();

        search.setId("wire-runs-search");
        search.setPlaceholder("Codigo");
        search.setClearButtonVisible(true);
        search.setValueChangeMode(ValueChangeMode.LAZY);
        track = Pickers.reference("Via", names.tracks(null));
        track.setId("wire-runs-track");
        track.setPlaceholder("Todas");
        state.setId("wire-runs-state");
        for (HasValue<?, ?> filter : List.<HasValue<?, ?>>of(search, track, state)) {
            filter.addValueChangeListener(change -> refresh());
        }

        Button propose = new Button("Proponer desde los anclajes", VaadinIcon.MAGIC.create(),
                click -> new WireRunProposalsDialog(clients, names, track.getValue(), this::refresh).open());
        propose.setId("wire-runs-propose");
        propose.setVisible(canWrite);
        Button create = new Button("Nuevo canton", VaadinIcon.PLUS.create(),
                click -> new WireRunEditorDialog(null, clients, names, track.getValue(), this::refresh).open());
        create.setId("wire-run-create");
        create.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        create.setVisible(canWrite);

        HorizontalLayout filters = new HorizontalLayout(search, track, state);
        filters.setAlignItems(FlexComponent.Alignment.BASELINE);
        HorizontalLayout toolbar = new HorizontalLayout(count, propose, create);
        toolbar.setAlignItems(FlexComponent.Alignment.BASELINE);
        toolbar.setWidthFull();
        toolbar.expand(count);
        add(new H2("Cantones"), filters, toolbar, buildGrid());
        expand(grid);
    }

    private Grid<WireRunDto> buildGrid() {
        grid.setId("wire-runs-grid");
        grid.addColumn(WireRunDto::code).setHeader("Canton").setKey("code").setSortProperty("code").setSortable(true).setAutoWidth(true);
        grid.addColumn(run -> names.trackName(run.trackId())).setHeader("Via").setKey("track").setSortProperty("trackId").setSortable(true)
                .setAutoWidth(true);
        grid.addColumn(run -> run.systemOrDefault().label()).setHeader("Sistema").setKey("system").setAutoWidth(true);
        grid.addColumn(run -> ProductionFormats.number(run.startKp())).setHeader("KP inicial").setKey("startKp").setSortProperty("startKp")
                .setSortable(true).setAutoWidth(true);
        grid.addColumn(run -> ProductionFormats.number(run.endKp())).setHeader("KP final").setKey("endKp").setSortProperty("endKp")
                .setSortable(true).setAutoWidth(true);
        grid.addColumn(run -> ProductionFormats.quantity(run.lengthM(), WorkUnit.METRE)).setHeader("Longitud").setKey("lengthM")
                .setSortProperty("lengthM").setSortable(true).setAutoWidth(true);
        grid.addColumn(run -> run.notes() == null ? "" : run.notes()).setHeader("Notas").setKey("notes").setAutoWidth(true);
        grid.addColumn(run -> run.isEnabled() ? "Activo" : "Desactivado").setHeader("Estado").setKey("enabled").setSortProperty("enabled")
                .setSortable(true).setAutoWidth(true);
        grid.addColumn(new ComponentRenderer<>(this::rowActions)).setHeader("").setKey("actions").setAutoWidth(true).setFlexGrow(0);
        if (canWrite) {
            grid.addItemDoubleClickListener(event -> edit(event.getItem()));
        }
        grid.setPageSize(PAGE_SIZE);
        grid.setMultiSort(false);
        grid.setSizeFull();
        pages = LazyPages.of(grid, this::load, total -> count.setText(total == 1 ? "1 canton" : total + " cantones"));
        return grid;
    }

    private void edit(WireRunDto run) {
        new WireRunEditorDialog(run, clients, names, null, this::refresh).open();
    }

    /** La columna existe siempre: el historial es lectura. */
    private Component rowActions(WireRunDto run) {
        HorizontalLayout actions = new HorizontalLayout();
        actions.setSpacing(false);
        actions.add(Screens.rowButton("wire-run-history-" + run.id(), VaadinIcon.CLOCK, "Historial de " + run.code(),
                click -> new RevisionsDialog<>(run.code(), (page, size) -> clients.wireRuns().revisions(run.id(), page, size),
                        ProductionFormats::describe).open()));
        if (canWrite) {
            actions.add(Screens.rowButton("wire-run-edit-" + run.id(), VaadinIcon.EDIT, "Modificar " + run.code(), click -> edit(run)));
        }
        if (canDelete) {
            Button delete = Screens.rowButton("wire-run-delete-" + run.id(), VaadinIcon.TRASH, "Borrar " + run.code(),
                    click -> Screens.confirm("Borrar el canton " + run.code(),
                            "Se borra de verdad. Si ya tiene avance registrado el servicio no lo borra: desactivalo desde «Modificar».",
                            "Borrar", () -> delete(run)));
            delete.addThemeVariants(ButtonVariant.LUMO_ERROR);
            actions.add(delete);
        }
        return actions;
    }

    private void delete(WireRunDto run) {
        try {
            clients.wireRuns().delete(run.id());
            Screens.success("Borrado el canton " + run.code());
        } catch (BackofficeApiException failure) {
            UiErrors.show(failure);
        }
        refresh();
    }

    void refresh() {
        pages.refresh();
    }

    private LazyPages.Page<WireRunDto> load(int offset, int limit, List<QuerySortOrder> sort) {
        int size = Math.max(1, limit);
        return LazyPages.Page.of(clients.wireRuns().find(search.getValue(), track.getValue() == null ? null : track.getValue().id(),
                state.getValue() == null ? null : state.getValue().value(), offset / size, size, MasterFilters.sort(sort)));
    }
}
