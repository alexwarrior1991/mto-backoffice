package com.alejandro.mtobackoffice.ui.production;

import com.alejandro.mtobackoffice.client.configuration.MasterFilters;
import com.alejandro.mtobackoffice.client.dto.production.DailyReportSummaryDto;
import com.alejandro.mtobackoffice.client.dto.production.ProductionTeamDto;
import com.alejandro.mtobackoffice.client.dto.production.ReportFilter;
import com.alejandro.mtobackoffice.client.dto.production.ReportStatus;
import com.alejandro.mtobackoffice.client.dto.production.WorkShift;
import com.alejandro.mtobackoffice.client.error.BackofficeApiException;
import com.alejandro.mtobackoffice.configuration.security.ProductionRoles;
import com.alejandro.mtobackoffice.ui.MainLayout;
import com.alejandro.mtobackoffice.ui.master.Pickers;
import com.alejandro.mtobackoffice.ui.master.RefItem;
import com.alejandro.mtobackoffice.ui.support.LazyPages;
import com.alejandro.mtobackoffice.ui.support.QueryValues;
import com.alejandro.mtobackoffice.ui.support.RowActions;
import com.vaadin.flow.component.HasValue;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.FlexLayout;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.provider.QuerySortOrder;
import com.vaadin.flow.data.renderer.ComponentRenderer;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.Menu;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.QueryParameters;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.security.AuthenticationContext;
import jakarta.annotation.security.RolesAllowed;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Los partes diarios de mto-production, paginados, filtrados y ordenados en el servidor como en
 * mto-frontend, el mas reciente primero. Una fila se abre con doble clic o con su boton. «Nuevo parte» pide
 * {@code production-write}; que el equipo sea de quien escribe lo dice el servicio (403 {@code SCP-403}).
 *
 * <p>El panel enlaza aqui con los filtros en la URL ({@link #query}), que se aplican al entrar: lo que no se conoce se ignora, y
 * lo que no viene se queda vacio, aunque la pantalla ya estuviera abierta con otros.</p>
 */
@Route(value = ProductionRoutes.REPORTS, layout = MainLayout.class)
@PageTitle("Partes diarios")
@Menu(title = "Partes diarios", order = 79.1, icon = "vaadin:clipboard-text")
@RolesAllowed(ProductionRoles.PRODUCTION_READ)
public class DailyReportsView extends VerticalLayout implements BeforeEnterObserver {

    static final int PAGE_SIZE = 20;

    private static final String PACKAGE_PARAMETER = "executionPackageId";
    private static final String STATUS_PARAMETER = "status";
    private static final String FROM_PARAMETER = "from";
    private static final String TO_PARAMETER = "to";

    private final ProductionClients clients;
    private final ProductionNames names;
    private final TextField search = new TextField("Buscar");
    private final ComboBox<ProductionTeamDto> team = new ComboBox<>("Equipo");
    private final ComboBox<RefItem> executionPackage;
    private final Select<ReportStatus> status = new Select<>();
    private final Select<WorkShift> shift = new Select<>();
    private final DatePicker from = new DatePicker("Desde");
    private final DatePicker to = new DatePicker("Hasta");
    private final Span count = new Span();
    private final Grid<DailyReportSummaryDto> grid = new Grid<>();
    private LazyPages<DailyReportSummaryDto> pages;

    public DailyReportsView(ProductionClients clients, AuthenticationContext authentication) {
        this.clients = clients;
        this.names = ProductionNames.of(clients, authentication);
        setSizeFull();

        search.setId("reports-search");
        search.setPlaceholder("Codigo");
        search.setClearButtonVisible(true);
        search.setValueChangeMode(ValueChangeMode.LAZY);
        team.setId("reports-team");
        team.setItemLabelGenerator(ProductionTeamDto::label);
        team.setItems(teams());
        team.setClearButtonVisible(true);
        team.setPlaceholder("Todos");
        executionPackage = Pickers.reference("Paquete de ejecucion", names.packages());
        executionPackage.setId("reports-package");
        executionPackage.setPlaceholder("Todos");
        status.setLabel("Estado");
        status.setId("reports-status");
        status.setItems(ReportStatus.selectable());
        status.setItemLabelGenerator(value -> value == null ? "Todos" : value.label());
        status.setEmptySelectionAllowed(true);
        status.setEmptySelectionCaption("Todos");
        shift.setLabel("Turno");
        shift.setId("reports-shift");
        shift.setItems(WorkShift.selectable());
        shift.setItemLabelGenerator(value -> value == null ? "Todos" : value.label());
        shift.setEmptySelectionAllowed(true);
        shift.setEmptySelectionCaption("Todos");
        from.setId("reports-from");
        from.setClearButtonVisible(true);
        to.setId("reports-to");
        to.setClearButtonVisible(true);
        for (HasValue<?, ?> filter : List.<HasValue<?, ?>>of(search, team, executionPackage, status, shift, from, to)) {
            filter.addValueChangeListener(change -> refresh());
        }

        Button create = new Button("Nuevo parte", VaadinIcon.PLUS.create(),
                click -> new ReportEditorDialog(null, clients, names, saved -> open(saved.id())).open());
        create.setId("report-create");
        create.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        create.setVisible(authentication.hasRole(ProductionRoles.PRODUCTION_WRITE));

        FlexLayout filters = new FlexLayout(search, team, executionPackage, status, shift, from, to);
        filters.setFlexWrap(FlexLayout.FlexWrap.WRAP);
        filters.setAlignItems(FlexComponent.Alignment.BASELINE);
        filters.getStyle().set("gap", "var(--lumo-space-s)");
        HorizontalLayout toolbar = new HorizontalLayout(count, create);
        toolbar.setAlignItems(FlexComponent.Alignment.BASELINE);
        toolbar.setWidthFull();
        toolbar.expand(count);
        add(new H2("Partes diarios"), filters, toolbar, buildGrid());
        expand(grid);
    }

    /** La query con la que esta lista se abre ya filtrada. */
    public static QueryParameters query(Long packageId, ReportStatus status, LocalDate from, LocalDate to) {
        Map<String, Object> values = new LinkedHashMap<>();
        values.put(PACKAGE_PARAMETER, packageId);
        values.put(STATUS_PARAMETER, status);
        values.put(FROM_PARAMETER, from);
        values.put(TO_PARAMETER, to);
        return QueryValues.of(values);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        QueryValues query = new QueryValues(event.getLocation().getQueryParameters());
        search.clear();
        team.clear();
        shift.clear();
        executionPackage.setValue(names.packageRef(query.id(PACKAGE_PARAMETER).orElse(null)));
        status.setValue(query.values(STATUS_PARAMETER, ReportStatus.selectable()).stream().findFirst().orElse(null));
        from.setValue(query.date(FROM_PARAMETER).orElse(null));
        to.setValue(query.date(TO_PARAMETER).orElse(null));
    }

    private List<ProductionTeamDto> teams() {
        try {
            return clients.catalog().teams(null, null);
        } catch (BackofficeApiException failure) {
            // El filtro se queda sin equipos; la lista lo dira si el servicio sigue sin responder.
            return List.of();
        }
    }

    private Grid<DailyReportSummaryDto> buildGrid() {
        grid.setId("reports-grid");
        grid.addColumn(DailyReportSummaryDto::code).setHeader("Parte").setKey("code").setSortProperty("code").setSortable(true).setAutoWidth(true);
        grid.addColumn(report -> ProductionFormats.date(report.reportDate())).setHeader("Fecha").setKey("reportDate").setSortProperty("reportDate")
                .setSortable(true).setAutoWidth(true);
        grid.addColumn(report -> report.shift() == null ? "" : report.shift().label()).setHeader("Turno").setKey("shift").setSortProperty("shift")
                .setSortable(true).setAutoWidth(true);
        grid.addColumn(DailyReportSummaryDto::teamLabel).setHeader("Equipo").setKey("team").setAutoWidth(true);
        grid.addColumn(report -> names.packageName(report.executionPackageId())).setHeader("Paquete").setKey("package")
                .setSortProperty("executionPackageId").setSortable(true).setAutoWidth(true);
        grid.addColumn(DailyReportSummaryDto::entries).setHeader("Lineas").setKey("entries").setAutoWidth(true);
        grid.addColumn(DailyReportSummaryDto::people).setHeader("Personas").setKey("people").setAutoWidth(true);
        grid.addColumn(report -> ProductionFormats.number(report.personHours())).setHeader("Horas").setKey("hours").setAutoWidth(true);
        grid.addColumn(new ComponentRenderer<>(report -> ProductionFormats.statusBadge(report.status()))).setHeader("Estado").setKey("status")
                .setSortProperty("status").setSortable(true).setAutoWidth(true);
        RowActions.openWithDoubleClickOrButton(grid, DailyReportSummaryDto::id, report -> "Abrir " + report.code(), report -> open(report.id()));
        grid.setPageSize(PAGE_SIZE);
        grid.setMultiSort(false);
        grid.setSizeFull();
        pages = LazyPages.of(grid, this::load, total -> count.setText(total == 1 ? "1 parte" : total + " partes"));
        return grid;
    }

    private static void open(UUID id) {
        UI.getCurrent().navigate(DailyReportDetailView.class, DailyReportDetailView.parametersOf(id));
    }

    void refresh() {
        pages.refresh();
    }

    private ReportFilter filter() {
        return new ReportFilter(search.getValue(), team.getValue() == null ? null : team.getValue().id(),
                executionPackage.getValue() == null ? null : executionPackage.getValue().id(), status.getValue(), shift.getValue(),
                from.getValue(), to.getValue());
    }

    private LazyPages.Page<DailyReportSummaryDto> load(int offset, int limit, List<QuerySortOrder> sort) {
        int size = Math.max(1, limit);
        return LazyPages.Page.of(clients.reports().search(filter(), offset / size, size, MasterFilters.sort(sort)));
    }
}
