package com.alejandro.mtobackoffice.ui.maintenance;

import com.alejandro.mtobackoffice.client.configuration.MasterFilters;
import com.alejandro.mtobackoffice.client.dto.maintenance.AssetDto;
import com.alejandro.mtobackoffice.client.dto.maintenance.AssetFilter;
import com.alejandro.mtobackoffice.client.dto.maintenance.AssetUpdateRequest;
import com.alejandro.mtobackoffice.client.dto.maintenance.CatenaryAssetType;
import com.alejandro.mtobackoffice.client.dto.MergePatch;
import com.alejandro.mtobackoffice.client.error.BackofficeApiException;
import com.alejandro.mtobackoffice.configuration.security.MaintenanceRoles;
import com.alejandro.mtobackoffice.ui.MainLayout;
import com.alejandro.mtobackoffice.ui.master.EnabledFilter;
import com.alejandro.mtobackoffice.ui.master.Pickers;
import com.alejandro.mtobackoffice.ui.master.RefItem;
import com.alejandro.mtobackoffice.ui.support.Formats;
import com.alejandro.mtobackoffice.ui.support.LazyPages;
import com.alejandro.mtobackoffice.ui.support.Screens;
import com.alejandro.mtobackoffice.ui.support.UiErrors;
import com.vaadin.flow.component.Component;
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
import com.vaadin.flow.component.tabs.Tab;
import com.vaadin.flow.component.tabs.Tabs;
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

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

/**
 * Los activos de catenaria, paginados y filtrados en el servidor. Un tramo de via se da de alta
 * aqui y se modifica entero; perfiles, seccionadores y aisladores llegan de mto-configuration y
 * aqui solo cambian descripcion e intervalo preventivo. Desactivar es un {@code DELETE}
 * ({@code maintenance-delete}) y reactivar, una modificacion con {@code enabled=true}
 * ({@code maintenance-write}), en cualquier activo: lo que decide mantenimiento no lo deshace ningun
 * evento de datos maestros. Solo se reactiva lo que se desactivo aqui, y no si mto-configuration lo
 * tiene desactivado (el servicio responderia 409 {@code AST-001}). El estado dice quien lo desactivo.
 *
 * <p>Se buscan como se piensan, igual que en mto-frontend: que es ({@link Kind}, a un toque), de que paquete y, entre lo
 * de ese paquete, su via o su estacion. Hasta que no se elige el paquete la via no se ofrece: «TRACK 1» existe en casi
 * todos. Un perfil no es de una estacion, asi que con ellos ese filtro no sale. Esas cuatro cosas viajan en la URL
 * ({@code ?type=PROFILE&executionPackageId=4&trackId=7}): al volver de una orden se sigue donde se estaba, y «Abrir en
 * mto-frontend» lleva a la misma lista. Una via trae tambien lo que la une con otra: lo decide el servicio.</p>
 */
@Route(value = MaintenanceRoutes.ASSETS, layout = MainLayout.class)
@PageTitle("Activos")
@Menu(title = "Activos", order = 61, icon = "vaadin:flash")
@RolesAllowed(MaintenanceRoles.MAINTENANCE_READ)
public class AssetsView extends VerticalLayout implements BeforeEnterObserver {

    static final int PAGE_SIZE = 50;
    public static final String ACTIONS_COLUMN = "actions";
    private static final List<String> DEFAULT_SORT = List.of("trackId,asc", "startKp,asc");
    private static final String TYPE_PARAMETER = "type";
    private static final String PACKAGE_PARAMETER = "executionPackageId";
    private static final String TRACK_PARAMETER = "trackId";
    private static final String STATION_PARAMETER = "stationId";
    private static final String PACKAGE_FIRST = "Elige antes el paquete";
    private static final String ALL_OF_THE_PACKAGE = "Todas las del paquete";

    /** Los tipos, en el orden en que se ofrecen, con como se cuentan y un nombre de ejemplo. */
    public enum Kind {
        ALL(null, "Todos", "activo", "activos", "12-2.27, HSA-NS5"),
        PROFILE(CatenaryAssetType.PROFILE, "Perfiles", "perfil", "perfiles", "12-2.27"),
        SECTION_INSULATOR(CatenaryAssetType.SECTION_INSULATOR, "Aisladores de seccion", "aislador", "aisladores", "SI W31-W41"),
        DISCONNECTOR(CatenaryAssetType.DISCONNECTOR, "Seccionadores", "seccionador", "seccionadores", "HSA-NS5"),
        TRACK_SECTION(CatenaryAssetType.TRACK_SECTION, "Tramos de via", "tramo", "tramos", "Tramo norte");

        private final CatenaryAssetType type;
        private final String label;
        private final String one;
        private final String many;
        private final String example;

        Kind(CatenaryAssetType type, String label, String one, String many, String example) {
            this.type = type;
            this.label = label;
            this.one = one;
            this.many = many;
            this.example = example;
        }

        public CatenaryAssetType type() {
            return type;
        }

        /** Un perfil no lleva estacion en mto-maintenance: filtrar por ella no daria ninguno. */
        boolean hasStation() {
            return this != PROFILE;
        }

        private static Kind of(String value) {
            return Stream.of(values()).filter(kind -> kind.type != null && kind.type.name().equals(value)).findFirst().orElse(ALL);
        }
    }

    /** Lo que se busca y viaja en la URL. */
    private record Selection(Kind kind, Long packageId, Long trackId, Long stationId) {

        private static final Selection NONE = new Selection(Kind.ALL, null, null, null);

        private Selection {
            stationId = kind.hasStation() ? stationId : null;
        }

        private static Selection of(QueryParameters query) {
            return new Selection(Kind.of(query.getSingleParameter(TYPE_PARAMETER).orElse(null)), idOf(query, PACKAGE_PARAMETER),
                    idOf(query, TRACK_PARAMETER), idOf(query, STATION_PARAMETER));
        }

        private static Long idOf(QueryParameters query, String name) {
            return query.getSingleParameter(name).filter(value -> value.matches("\\d{1,15}")).map(Long::valueOf).orElse(null);
        }

        private QueryParameters query() {
            Map<String, String> parameters = new LinkedHashMap<>();
            if (kind.type != null) {
                parameters.put(TYPE_PARAMETER, kind.type.name());
            }
            put(parameters, PACKAGE_PARAMETER, packageId);
            put(parameters, TRACK_PARAMETER, trackId);
            put(parameters, STATION_PARAMETER, stationId);
            return QueryParameters.simple(parameters);
        }

        private static void put(Map<String, String> parameters, String name, Long value) {
            if (value != null) {
                parameters.put(name, String.valueOf(value));
            }
        }
    }

    private final MaintenanceClients clients;
    private final MaintenanceNames names;
    private final boolean canWrite;
    private final boolean canDelete;

    private final Tabs kinds = new Tabs();
    private final ComboBox<RefItem> track;
    private final ComboBox<RefItem> station;
    private final ComboBox<RefItem> executionPackage;
    private final Select<EnabledFilter> state = EnabledFilter.select("Estado", "Todos", "Activos", "Desactivados");
    private final TextField name = new TextField("Nombre");
    private final DatePicker dueBy = new DatePicker("Preventivo vence hasta");
    private final Button clear = new Button("Quitar filtros", VaadinIcon.ERASER.create());
    private final Span count = new Span();
    private final Grid<AssetDto> grid = new Grid<>();
    private LazyPages<AssetDto> pages;
    private Selection selection = Selection.NONE;
    /** Mientras se ponen los valores que llegaron en la URL, los controles no navegan ni releen. */
    private boolean applying;

    public AssetsView(MaintenanceClients clients, AuthenticationContext authentication) {
        this.clients = clients;
        this.names = MaintenanceNames.of(clients, authentication);
        this.canWrite = authentication.hasRole(MaintenanceRoles.MAINTENANCE_WRITE);
        this.canDelete = authentication.hasRole(MaintenanceRoles.MAINTENANCE_DELETE);
        setSizeFull();

        kinds.setId("assets-kinds");
        kinds.getElement().setAttribute("aria-label", "Tipo");
        kinds.setWidthFull();
        for (Kind kind : Kind.values()) {
            Tab tab = new Tab(kind.label);
            tab.setId("assets-kind-" + kind.name());
            kinds.add(tab);
        }
        kinds.addSelectedChangeListener(change -> go(new Selection(Kind.values()[kinds.getSelectedIndex()], selection.packageId(),
                selection.trackId(), selection.stationId())));
        executionPackage = Pickers.reference("Paquete", names.packages());
        executionPackage.setId("assets-package");
        executionPackage.setPlaceholder("Todos");
        executionPackage.addValueChangeListener(change -> {
            Long packageId = idOf(change.getValue());
            // La via y la estacion elegidas se quedan si el paquete nuevo las tiene; si no, se vacian.
            go(new Selection(selection.kind(), packageId, kept(selection.trackId(), packageId == null ? List.of() : names.tracksIn(packageId)),
                    kept(selection.stationId(), packageId == null ? List.of() : names.stationsIn(packageId))));
        });
        track = Pickers.reference("Via", List.of());
        track.setId("assets-track");
        track.addValueChangeListener(change -> go(new Selection(selection.kind(), selection.packageId(), idOf(change.getValue()),
                selection.stationId())));
        station = Pickers.reference("Estacion", List.of());
        station.setId("assets-station");
        station.addValueChangeListener(change -> go(new Selection(selection.kind(), selection.packageId(), selection.trackId(),
                idOf(change.getValue()))));
        state.setId("assets-state");
        name.setId("assets-name");
        name.setClearButtonVisible(true);
        name.setValueChangeMode(ValueChangeMode.LAZY);
        dueBy.setId("assets-due");
        dueBy.setClearButtonVisible(true);
        dueBy.setWidth("14rem");
        for (HasValue<?, ?> filter : List.<HasValue<?, ?>>of(state, name, dueBy)) {
            filter.addValueChangeListener(change -> {
                if (!applying) {
                    refresh();
                }
            });
        }
        clear.setId("assets-clear");
        clear.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        clear.addClickListener(click -> clearFilters());

        Button create = new Button("Nuevo tramo", VaadinIcon.PLUS.create(),
                click -> new AssetEditorDialog(null, clients, names, this::refresh).open());
        create.setId("asset-create");
        create.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        // Sin config-read no hay vias entre las que elegir, y la via es obligatoria.
        create.setVisible(canWrite && names.readsConfiguration());

        FlexLayout filters = new FlexLayout(executionPackage, track, station, name, state, dueBy, clear);
        filters.setFlexWrap(FlexLayout.FlexWrap.WRAP);
        filters.setAlignItems(FlexComponent.Alignment.BASELINE);
        filters.getStyle().set("gap", "var(--lumo-space-s)");
        HorizontalLayout toolbar = new HorizontalLayout(count, create);
        toolbar.setAlignItems(FlexComponent.Alignment.BASELINE);
        toolbar.setWidthFull();
        toolbar.expand(count);
        add(new H2("Activos"), kinds, filters, toolbar, buildGrid());
        expand(grid);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        selection = Selection.of(event.getLocation().getQueryParameters());
        boolean withPackage = selection.packageId() != null;
        applying = true;
        try {
            kinds.setSelectedIndex(selection.kind().ordinal());
            executionPackage.setValue(names.packageRef(selection.packageId()));
            offer(track, withPackage ? names.tracksIn(selection.packageId()) : names.tracks(), names.trackRef(selection.trackId()));
            offer(station, withPackage ? names.stationsIn(selection.packageId()) : names.stations(), names.stationRef(selection.stationId()));
            station.setVisible(selection.kind().hasStation());
            name.setPlaceholder(selection.kind().example);
        } finally {
            applying = false;
        }
        refresh();
        // Los nombres de un aislador son mas largos que los de un perfil: las columnas se ajustan a lo que hay ahora.
        grid.recalculateColumnWidths();
    }

    /** Lo de un paquete, con lo elegido; sin paquete no se elige nada, salvo que la URL ya lo traiga. */
    private void offer(ComboBox<RefItem> field, List<RefItem> items, RefItem chosen) {
        field.setItems(items);
        field.setWidth("15rem");
        field.setValue(chosen);
        field.setPlaceholder(ALL_OF_THE_PACKAGE);
        boolean usable = selection.packageId() != null || chosen != null;
        field.setEnabled(usable);
        // En la ayuda y no dentro del campo: Vaadin no ensena el texto de ejemplo de un campo desactivado.
        field.setHelperText(usable ? null : PACKAGE_FIRST);
    }

    private static Long kept(Long id, List<RefItem> offered) {
        return offered.stream().anyMatch(item -> item.id().equals(id)) ? id : null;
    }

    private void go(Selection next) {
        if (!applying) {
            UI.getCurrent().navigate(AssetsView.class, next.query());
        }
    }

    private void clearFilters() {
        applying = true;
        try {
            state.setValue(EnabledFilter.ALL);
            name.clear();
            dueBy.clear();
        } finally {
            applying = false;
        }
        go(Selection.NONE);
    }

    private Grid<AssetDto> buildGrid() {
        grid.setId("assets-grid");
        grid.addColumn(AssetDto::code).setHeader("Codigo").setKey("code").setSortProperty("code").setSortable(true).setAutoWidth(true);
        grid.addColumn(AssetDto::name).setHeader("Nombre").setKey("name").setSortProperty("name").setSortable(true).setAutoWidth(true);
        grid.addColumn(asset -> asset.type() == null ? "" : asset.type().label()).setHeader("Tipo").setKey("type")
                .setSortProperty("type").setSortable(true).setAutoWidth(true);
        grid.addColumn(asset -> names.trackName(asset.trackId())).setHeader("Via").setKey("track").setAutoWidth(true);
        grid.addColumn(asset -> MaintenanceFormats.kpRange(asset.startKp(), asset.endKp())).setHeader("KP").setKey("kp")
                .setSortProperty("startKp").setSortable(true).setAutoWidth(true);
        grid.addColumn(asset -> names.packageName(asset.executionPackageId())).setHeader("Paquete").setKey("package").setAutoWidth(true);
        grid.addColumn(AssetDto::sectioning).setHeader("Seccionamiento").setKey("sectioning").setAutoWidth(true);
        grid.addColumn(asset -> asset.preventiveIntervalDays() == null ? "" : asset.preventiveIntervalDays() + " d")
                .setHeader("Intervalo").setKey("interval").setSortProperty("preventiveIntervalDays").setSortable(true).setAutoWidth(true);
        grid.addColumn(asset -> Formats.dateTime(asset.nextPreventiveDueAt())).setHeader("Proximo preventivo").setKey("nextPreventive")
                .setAutoWidth(true);
        grid.addColumn(MaintenanceFormats::assetState).setHeader("Estado").setKey("enabled")
                .setSortProperty("enabled").setSortable(true).setAutoWidth(true);
        grid.addColumn(asset -> asset.isSynchronized() ? "mto-configuration" : "Mantenimiento").setHeader("Origen").setKey("source")
                .setAutoWidth(true);
        grid.addColumn(new ComponentRenderer<>(this::rowActions)).setHeader("").setKey(ACTIONS_COLUMN).setAutoWidth(true).setFlexGrow(0);
        grid.setPageSize(PAGE_SIZE);
        grid.setMultiSort(false);
        grid.setSizeFull();
        pages = LazyPages.of(grid, this::load, total -> count.setText(total + " "
                + (total == 1 ? selection.kind().one : selection.kind().many)));
        return grid;
    }

    /** La columna existe siempre: ver las ordenes de un activo y su historial es lectura. */
    private Component rowActions(AssetDto asset) {
        HorizontalLayout actions = new HorizontalLayout();
        actions.setSpacing(false);
        actions.add(Screens.rowButton("asset-orders-" + asset.id(), VaadinIcon.LIST, "Ordenes",
                click -> new AssetOrdersDialog(asset, clients).open()));
        actions.add(Screens.rowButton("asset-history-" + asset.id(), VaadinIcon.CLOCK, "Historial",
                click -> MaintenanceHistory.dialog(asset.code(), (page, size) -> clients.assets().revisions(asset.id(), page, size),
                        MaintenanceHistory::asset).open()));
        if (canWrite) {
            actions.add(Screens.rowButton("asset-edit-" + asset.id(), VaadinIcon.EDIT, "Modificar",
                    click -> new AssetEditorDialog(asset, clients, names, this::refresh).open()));
        }
        if (!asset.isDisabledLocally() && canDelete) {
            Button disable = Screens.rowButton("asset-disable-" + asset.id(), VaadinIcon.BAN, "Desactivar",
                    click -> Screens.confirm("Desactivar " + asset.label(), disableWarning(asset), "Desactivar",
                            () -> disable(asset)));
            disable.addThemeVariants(ButtonVariant.LUMO_ERROR);
            actions.add(disable);
        } else if (asset.isDisabledLocally() && !asset.isDisabledAtSource() && canWrite) {
            actions.add(Screens.rowButton("asset-enable-" + asset.id(), VaadinIcon.CHECK_CIRCLE, "Reactivar",
                    click -> enable(asset)));
        }
        return actions;
    }

    /** Uno sincronizado sigue desactivado aunque mto-configuration lo mande activo: es lo que lo diferencia de antes. */
    private static String disableWarning(AssetDto asset) {
        String survives = asset.isSynchronized() ? " Sigue desactivado aunque mto-configuration lo mande activo." : "";
        return "Deja de admitir trabajo nuevo; las ordenes que tiene no cambian." + survives + " Se puede reactivar.";
    }

    private void disable(AssetDto asset) {
        try {
            clients.assets().disable(asset.id());
            Screens.success("Desactivado " + asset.label());
        } catch (BackofficeApiException failure) {
            UiErrors.show(failure);
        }
        refresh();
    }

    private void enable(AssetDto asset) {
        try {
            clients.assets().update(asset.id(), MergePatch.of(AssetUpdateRequest.enabled(true), asset.version()));
            Screens.success("Reactivado " + asset.label());
        } catch (BackofficeApiException failure) {
            UiErrors.show(failure);
        }
        refresh();
    }

    void refresh() {
        clear.setVisible(!filter().equals(AssetFilter.NONE));
        pages.refresh();
    }

    private AssetFilter filter() {
        return new AssetFilter(selection.kind().type(), selection.trackId(), selection.stationId(), selection.packageId(),
                state.getValue() == null ? null : state.getValue().value(), name.getValue(), Formats.endOfDay(dueBy.getValue()));
    }

    private static Long idOf(RefItem item) {
        return item == null ? null : item.id();
    }

    /** Una pagina con su total: una peticion ({@link LazyPages}). */
    private LazyPages.Page<AssetDto> load(int offset, int limit, List<QuerySortOrder> sort) {
        int size = Math.max(1, limit);
        List<String> order = MasterFilters.sort(sort);
        return LazyPages.Page.of(clients.assets().search(filter(), offset / size, size, order.isEmpty() ? DEFAULT_SORT : order));
    }
}
