package com.alejandro.mtobackoffice.ui.stock;

import com.alejandro.mtobackoffice.client.configuration.MasterFilters;
import com.alejandro.mtobackoffice.client.dto.PageResponse;
import com.alejandro.mtobackoffice.client.dto.stock.MaterialSummaryDto;
import com.alejandro.mtobackoffice.client.dto.stock.ProjectSummaryDto;
import com.alejandro.mtobackoffice.client.dto.stock.ReservationDto;
import com.alejandro.mtobackoffice.client.dto.stock.ReservationStatus;
import com.alejandro.mtobackoffice.client.dto.stock.WarehouseSummaryDto;
import com.alejandro.mtobackoffice.client.error.BackofficeApiException;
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
import com.alejandro.mtobackoffice.ui.support.RevisionsDialog;
import com.alejandro.mtobackoffice.ui.support.UiErrors;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.confirmdialog.ConfirmDialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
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
import java.util.UUID;
import java.util.function.Function;

/**
 * Las reservas de material para un proyecto, paginadas en el servidor con sus filtros. Solo una
 * reserva activa cambia: se modifica, se libera (vuelve al disponible sin movimiento), se consume
 * (baja el fisico) o se cancela (pide {@code stock-delete}); tambien se consume con una salida,
 * que ademas lleva referencia y notas. Nada de eso lo decide la pantalla: si la reserva ya no esta
 * activa, el servicio responde 422 {@code RES-001}. Cualquier fila tiene su historial. «Origen» dice de que
 * orden de mantenimiento o de que parte de produccion viene cada una ({@link StockOrigins}), y se filtra por
 * su codigo, entero y exacto.
 */
@Route(value = StockRoutes.RESERVATIONS, layout = MainLayout.class)
@PageTitle("Reservas")
@Menu(title = "Reservas", order = 56, icon = "vaadin:bookmark")
@RolesAllowed(StockRoles.STOCK_READ)
public class ReservationsView extends VerticalLayout {

    static final int PAGE_SIZE = 50;
    public static final String ACTIONS_COLUMN = "actions";
    private static final List<String> DEFAULT_SORT = List.of("reservedAt,desc");

    private final StockClients clients;
    private final boolean canWrite;
    private final boolean canCancel;

    private final ComboBox<ReservationStatus> status = new ComboBox<>("Estado");
    private final ComboBox<WarehouseSummaryDto> warehouse;
    private final ComboBox<MaterialSummaryDto> material;
    private final ComboBox<ProjectSummaryDto> project;
    private final TextField origin = new TextField(StockOrigins.HEADER);
    private final StockOrigins origins;
    private final Span count = new Span();
    private final Grid<ReservationDto> grid = new Grid<>();
    private LazyPages<ReservationDto> pages;

    public ReservationsView(MaterialClient materials, WarehouseClient warehouses, SupplierClient suppliers, ProjectClient projects,
                            MovementClient movements, ReservationClient reservations, AssemblyClient assemblies, AuthenticationContext authentication) {
        this.clients = new StockClients(materials, warehouses, suppliers, projects, movements, reservations, assemblies);
        this.canWrite = authentication.hasRole(StockRoles.STOCK_WRITE);
        this.canCancel = authentication.hasRole(StockRoles.STOCK_DELETE);
        this.origins = new StockOrigins(authentication);
        setSizeFull();
        status.setId("reservations-status");
        status.setItems(ReservationStatus.selectable());
        status.setItemLabelGenerator(ReservationStatus::label);
        status.setClearButtonVisible(true);
        status.setValue(ReservationStatus.ACTIVE);
        warehouse = StockPickers.warehouse("Almacen", warehouses, true);
        warehouse.setId("reservations-warehouse");
        material = StockPickers.material("Material", materials, true);
        material.setId("reservations-material");
        project = StockPickers.project("Proyecto", projects, true);
        project.setId("reservations-project");
        // El codigo de la orden o del parte, entero y exacto: lo compara el servicio, y aqui solo se recorta.
        origin.setId("reservations-origin");
        origin.setClearButtonVisible(true);
        origin.setPlaceholder(StockOrigins.FILTER_PLACEHOLDER);
        origin.setHelperText(StockOrigins.FILTER_HELP);
        origin.setValueChangeMode(ValueChangeMode.LAZY);
        for (Component filter : List.of(status, warehouse, material, project, origin)) {
            ((com.vaadin.flow.component.HasValue<?, ?>) filter).addValueChangeListener(change -> refresh());
        }
        Button create = new Button("Nueva reserva", VaadinIcon.PLUS.create(), click -> new ReservationDialog(null, clients, this::refresh).open());
        create.setId("reservation-create");
        create.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        create.setVisible(canWrite);
        HorizontalLayout toolbar = new HorizontalLayout(status, warehouse, material, project, origin, count, create);
        toolbar.setAlignItems(FlexComponent.Alignment.BASELINE);
        toolbar.setWidthFull();
        // Con un filtro mas no caben en una linea: se parten, para que ni el filtro ni «Nueva reserva» queden fuera.
        toolbar.setWrap(true);
        toolbar.expand(count);
        add(new H2("Reservas"), toolbar, buildGrid());
        expand(grid);
    }

    private Component buildGrid() {
        grid.setId("reservations-grid");
        grid.addColumn(dto -> StockFormats.dateTime(dto.reservedAt())).setHeader("Reservada").setKey("reservedAt").setSortProperty("reservedAt").setSortable(true).setAutoWidth(true);
        grid.addColumn(dto -> dto.material() == null ? "" : dto.material().label()).setHeader("Material").setKey("material").setWidth(StockFormats.MATERIAL_WIDTH).setFlexGrow(1).setResizable(true);
        grid.addColumn(dto -> dto.warehouse() == null ? "" : dto.warehouse().code()).setHeader("Almacen").setKey("warehouse").setAutoWidth(true);
        // El nombre de un proyecto puede ser largo: la columna no crece con el, lo corta, y el tooltip lo dice entero.
        grid.addColumn(dto -> StockFormats.reference(dto.project())).setHeader("Proyecto").setKey("project")
                .setTooltipGenerator(dto -> StockFormats.reference(dto.project())).setWidth(StockFormats.REFERENCE_WIDTH).setFlexGrow(1).setResizable(true);
        grid.addColumn(new ComponentRenderer<>(dto -> origins.cell(dto.origin()))).setHeader(StockOrigins.HEADER).setKey(StockOrigins.COLUMN).setAutoWidth(true);
        grid.addColumn(dto -> StockFormats.quantity(dto.quantity())).setHeader("Cantidad").setKey("quantity").setSortProperty("quantity").setSortable(true).setAutoWidth(true);
        grid.addColumn(dto -> dto.status() == null ? "" : dto.status().label()).setHeader("Estado").setKey("status").setSortProperty("status").setSortable(true).setAutoWidth(true);
        grid.addColumn(dto -> StockFormats.dateTime(dto.releasedAt())).setHeader("Cerrada").setKey("releasedAt").setAutoWidth(true);
        grid.addColumn(dto -> dto.audit() == null || dto.audit().createdBy() == null ? "" : dto.audit().createdBy()).setHeader("Por").setKey("createdBy").setAutoWidth(true);
        grid.addColumn(new ComponentRenderer<>(this::rowActions)).setHeader("").setKey(ACTIONS_COLUMN).setAutoWidth(true).setFlexGrow(0).setFrozenToEnd(true);
        grid.setPageSize(PAGE_SIZE);
        grid.setMultiSort(false);
        grid.setSizeFull();
        pages = LazyPages.of(grid, this::load, total -> count.setText(total + " reservas"));
        return grid;
    }

    /** Solo una reserva activa cambia; el historial lo tiene cualquiera, y es lectura. */
    private Component rowActions(ReservationDto reservation) {
        HorizontalLayout actions = new HorizontalLayout();
        actions.setSpacing(false);
        if (!reservation.isActive()) {
            actions.add(historyButton(reservation));
            return actions;
        }
        String name = label(reservation);
        String named = capitalized(name) + ". ";
        if (canWrite) {
            actions.add(action("edit-", reservation, VaadinIcon.EDIT, "Modificar " + name, click -> new ReservationDialog(reservation, clients, this::refresh).open()));
            actions.add(action("output-", reservation, VaadinIcon.ARROW_UP, "Salida con " + name, click -> outputFrom(reservation)));
            actions.add(action("consume-", reservation, VaadinIcon.CHECK, "Consumir " + name, click -> confirm("Consumir la reserva",
                    named + "Baja el fisico ademas del reservado: el material sale del almacen. Sin referencia ni notas; para eso, la salida.",
                    "Consumir", () -> call(clients.reservations()::consume, reservation, "Reserva consumida"))));
            actions.add(action("release-", reservation, VaadinIcon.UNLOCK, "Liberar " + name, click -> confirm("Liberar la reserva",
                    named + "El material vuelve al disponible sin ningun movimiento.", "Liberar",
                    () -> call(clients.reservations()::release, reservation, "Reserva liberada"))));
        }
        if (canCancel) {
            Button cancel = action("cancel-", reservation, VaadinIcon.TRASH, "Cancelar " + name, click -> confirm("Cancelar la reserva",
                    named + "Queda cancelada y el material vuelve al disponible. No se puede deshacer.", "Cancelar la reserva",
                    () -> call(clients.reservations()::cancel, reservation, "Reserva cancelada")));
            cancel.addThemeVariants(ButtonVariant.LUMO_ERROR);
            actions.add(cancel);
        }
        actions.add(historyButton(reservation));
        return actions;
    }

    private Button historyButton(ReservationDto reservation) {
        String name = label(reservation);
        return action("history-", reservation, VaadinIcon.CLOCK, "Historial de " + name, click -> new RevisionsDialog<>(name,
                (page, size) -> clients.reservations().revisions(reservation.id(), page, size), ReservationsView::describe).open());
    }

    /**
     * Como se nombra una reserva en un titulo, un tooltip o una confirmacion: «la reserva de MAT-001 para
     * EP-8 - EP6», con el proyecto como lo nombra el almacen (codigo y nombre; sin nombre, el codigo) y,
     * sin proyecto, sin el.
     */
    static String label(ReservationDto reservation) {
        return "la reserva de " + code(reservation.material() == null ? null : reservation.material().code()) + forProject(reservation);
    }

    /** Una linea con la reserva tal como esta, o como quedo en una revision. */
    public static String describe(ReservationDto reservation) {
        String unit = reservation.material() == null || reservation.material().unitOfMeasure() == null ? "" : " " + reservation.material().unitOfMeasure();
        return StockFormats.quantity(reservation.quantity()) + unit + " de " + code(reservation.material() == null ? null : reservation.material().code())
                + " en " + code(reservation.warehouse() == null ? null : reservation.warehouse().code())
                + forProject(reservation)
                + " · " + (reservation.status() == null ? "" : reservation.status().label())
                + (StockOrigins.code(reservation.origin()).isEmpty() ? "" : " · Origen " + StockOrigins.code(reservation.origin()));
    }

    /** « para EP-8 - EP6»; sin proyecto, nada. */
    static String forProject(ReservationDto reservation) {
        String project = StockFormats.reference(reservation.project());
        return project.isEmpty() ? "" : " para " + project;
    }

    private static String capitalized(String text) {
        return Character.toUpperCase(text.charAt(0)) + text.substring(1);
    }

    private static String code(String value) {
        return value == null ? "?" : value;
    }

    private static Button action(String prefix, ReservationDto reservation, VaadinIcon icon, String tooltip,
                                 com.vaadin.flow.component.ComponentEventListener<com.vaadin.flow.component.ClickEvent<Button>> listener) {
        Button button = new Button(icon.create(), listener);
        button.addThemeVariants(ButtonVariant.LUMO_TERTIARY_INLINE, ButtonVariant.LUMO_SMALL);
        button.setTooltipText(tooltip);
        button.setId(prefix + reservation.id());
        return button;
    }

    private static void confirm(String header, String text, String confirmText, Runnable action) {
        ConfirmDialog dialog = new ConfirmDialog(header, text, confirmText, confirm -> action.run(), "Volver", cancel -> { });
        dialog.setConfirmButtonTheme("primary");
        dialog.open();
    }

    private void call(Function<UUID, ReservationDto> operation, ReservationDto reservation, String done) {
        try {
            ReservationDto result = operation.apply(reservation.id());
            Notification.show(done + ": " + StockFormats.quantity(result.quantity()) + " de " + result.material().code(), 3000,
                    Notification.Position.BOTTOM_START).addThemeVariants(NotificationVariant.LUMO_SUCCESS);
        } catch (BackofficeApiException failure) {
            UiErrors.show(failure);
        }
        refresh();
    }

    /** Una salida que consume la reserva: material, almacen y cantidad fijos, referencia y notas libres. */
    private void outputFrom(ReservationDto reservation) {
        MovementForm form = new MovementForm();
        form.setMaterialId(reservation.material());
        form.setWarehouseId(reservation.warehouse());
        form.setProjectId(reservation.project());
        form.setQuantity(reservation.quantity());
        form.setReservationId(reservation.id());
        new MovementDialog(MovementDialog.Kind.OUTPUT, form, clients, movement -> refresh()).open();
    }

    void refresh() {
        pages.refresh();
    }

    private PageResponse<ReservationDto> search(int page, int size, List<String> sort) {
        return clients.reservations().search(warehouse.getValue() == null ? null : warehouse.getValue().id(), status.getValue(),
                project.getValue() == null ? null : project.getValue().id(), material.getValue() == null ? null : material.getValue().id(),
                StockOrigins.filter(origin.getValue()), page, size, sort);
    }

    /** Una pagina de reservas con su total: una peticion ({@link LazyPages}). */
    private LazyPages.Page<ReservationDto> load(int offset, int limit, List<QuerySortOrder> sort) {
        int size = Math.max(1, limit);
        return LazyPages.Page.of(search(offset / size, size, MasterFilters.sort(sort, DEFAULT_SORT, MasterFilters.BY_ID)));
    }
}
