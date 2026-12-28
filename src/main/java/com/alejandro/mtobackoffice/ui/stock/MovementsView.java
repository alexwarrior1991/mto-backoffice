package com.alejandro.mtobackoffice.ui.stock;

import com.alejandro.mtobackoffice.client.configuration.MasterFilters;
import com.alejandro.mtobackoffice.client.dto.PageResponse;
import com.alejandro.mtobackoffice.client.dto.stock.MaterialSummaryDto;
import com.alejandro.mtobackoffice.client.dto.stock.MovementDto;
import com.alejandro.mtobackoffice.client.dto.stock.MovementType;
import com.alejandro.mtobackoffice.client.dto.stock.ProjectSummaryDto;
import com.alejandro.mtobackoffice.client.dto.stock.WarehouseSummaryDto;
import com.alejandro.mtobackoffice.client.stock.AssemblyClient;
import com.alejandro.mtobackoffice.client.stock.MaterialClient;
import com.alejandro.mtobackoffice.client.stock.MovementClient;
import com.alejandro.mtobackoffice.client.stock.ProjectClient;
import com.alejandro.mtobackoffice.client.stock.ReservationClient;
import com.alejandro.mtobackoffice.client.stock.SupplierClient;
import com.alejandro.mtobackoffice.client.stock.WarehouseClient;
import com.alejandro.mtobackoffice.configuration.security.StockRoles;
import com.alejandro.mtobackoffice.ui.MainLayout;
import com.alejandro.mtobackoffice.ui.support.LazyPages;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.provider.QuerySortOrder;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.Menu;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.security.AuthenticationContext;
import jakarta.annotation.security.RolesAllowed;

import java.util.List;
import java.util.UUID;

/**
 * El libro de movimientos entero, paginado en el servidor con sus filtros (tipo, almacen,
 * material, proyecto, fechas inclusivas y quien lo registro), y los botones de operar. Solo se
 * anade y se lee: un apunte equivocado se corrige con un ajuste.
 *
 * <p>«Registrado por» es el nombre de usuario entero y exacto, con sus mayusculas, como sale en la
 * columna del usuario de cada apunte ({@code audit.createdBy}): mto-stock lo compara tal cual, y un
 * trozo o con otras mayusculas no encuentra nada. Aqui no se comprueba contra nada: viaja recortado
 * tras la pausa al escribir, como los tipos y los origenes del registro de actividad. «Origen» es igual:
 * el codigo entero y exacto de la orden o del parte del que viene el apunte ({@code originCode}).</p>
 */
@Route(value = StockRoutes.MOVEMENTS, layout = MainLayout.class)
@PageTitle("Movimientos")
@Menu(title = "Movimientos", order = 55, icon = "vaadin:exchange")
@RolesAllowed(StockRoles.STOCK_READ)
public class MovementsView extends VerticalLayout {

    static final int PAGE_SIZE = 50;
    public static final String USER_HELP = "El nombre de usuario entero y exacto, con sus mayusculas";
    private static final List<String> DEFAULT_SORT = List.of("occurredAt,desc");

    private final StockClients clients;
    private final ComboBox<MovementType> type = new ComboBox<>("Tipo");
    private final ComboBox<WarehouseSummaryDto> warehouse;
    private final ComboBox<MaterialSummaryDto> material;
    private final ComboBox<ProjectSummaryDto> project;
    private final DatePicker from = new DatePicker("Desde");
    private final DatePicker to = new DatePicker("Hasta");
    private final TextField user = new TextField("Registrado por");
    private final TextField origin = new TextField(StockOrigins.HEADER);
    private final Span count = new Span();
    private final MovementGrid grid;
    private LazyPages<MovementDto> pages;

    public MovementsView(MaterialClient materials, WarehouseClient warehouses, SupplierClient suppliers, ProjectClient projects,
                         MovementClient movements, ReservationClient reservations, AssemblyClient assemblies, AuthenticationContext authentication) {
        this.clients = new StockClients(materials, warehouses, suppliers, projects, movements, reservations, assemblies);
        this.grid = new MovementGrid(true, authentication);
        setSizeFull();
        type.setId("movements-type");
        type.setItems(MovementType.selectable());
        type.setItemLabelGenerator(MovementType::label);
        type.setClearButtonVisible(true);
        warehouse = StockPickers.warehouse("Almacen", warehouses, true);
        warehouse.setId("movements-warehouse");
        material = StockPickers.material("Material", materials, true);
        material.setId("movements-material");
        project = StockPickers.project("Proyecto", projects, true);
        project.setId("movements-project");
        from.setId("movements-from");
        to.setId("movements-to");
        user.setId("movements-user");
        user.setClearButtonVisible(true);
        user.setPlaceholder("almacen.operario");
        user.setHelperText(USER_HELP);
        user.setValueChangeMode(ValueChangeMode.LAZY);
        origin.setId("movements-origin");
        origin.setClearButtonVisible(true);
        origin.setPlaceholder(StockOrigins.FILTER_PLACEHOLDER);
        origin.setHelperText(StockOrigins.FILTER_HELP);
        origin.setValueChangeMode(ValueChangeMode.LAZY);
        for (Component filter : List.of(type, warehouse, material, project, from, to, user, origin)) {
            ((com.vaadin.flow.component.HasValue<?, ?>) filter).addValueChangeListener(change -> refresh());
        }
        HorizontalLayout filters = new HorizontalLayout(type, warehouse, material, project, from, to, user, origin);
        filters.setAlignItems(FlexComponent.Alignment.BASELINE);
        filters.setWidthFull();
        // Ocho filtros no caben en una linea: se parten, para que ninguno quede fuera de la pantalla.
        filters.setWrap(true);
        HorizontalLayout actions = new HorizontalLayout(count, StockOperations.buttons(authentication, clients, this::prefill, movement -> refresh()));
        actions.setAlignItems(FlexComponent.Alignment.BASELINE);
        actions.setWidthFull();
        actions.expand(count);
        grid.setId("movements-grid");
        grid.setPageSize(PAGE_SIZE);
        grid.setSizeFull();
        pages = LazyPages.of(grid, this::load, total -> count.setText(total + " movimientos"));
        add(new H2("Movimientos"), filters, actions, grid);
        expand(grid);
    }

    private MovementForm prefill() {
        MovementForm form = new MovementForm();
        form.setMaterialId(material.getValue());
        form.setWarehouseId(warehouse.getValue());
        form.setProjectId(project.getValue());
        return form;
    }

    void refresh() {
        pages.refresh();
    }

    private PageResponse<MovementDto> search(int page, int size, List<String> sort) {
        String who = user.getValue() == null || user.getValue().isBlank() ? null : user.getValue().trim();
        return clients.movements().search(type.getValue(), id(warehouse.getValue()), project.getValue() == null ? null : project.getValue().id(),
                material.getValue() == null ? null : material.getValue().id(), StockFormats.startOfDay(from.getValue()),
                StockFormats.endOfDay(to.getValue()), who, StockOrigins.filter(origin.getValue()), page, size, sort);
    }

    private static UUID id(WarehouseSummaryDto warehouse) {
        return warehouse == null ? null : warehouse.id();
    }

    /** Una pagina del libro con su total: una peticion ({@link LazyPages}). */
    private LazyPages.Page<MovementDto> load(int offset, int limit, List<QuerySortOrder> sort) {
        int size = Math.max(1, limit);
        return LazyPages.Page.of(search(offset / size, size, MasterFilters.sort(sort, DEFAULT_SORT, MasterFilters.BY_ID)));
    }
}
