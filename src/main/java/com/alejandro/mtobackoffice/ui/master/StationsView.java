package com.alejandro.mtobackoffice.ui.master;

import com.alejandro.mtobackoffice.client.configuration.BusinessEntityClient;
import com.alejandro.mtobackoffice.client.configuration.ExecutionPackageClient;
import com.alejandro.mtobackoffice.client.configuration.MasterResource;
import com.alejandro.mtobackoffice.client.configuration.StationClient;
import com.alejandro.mtobackoffice.client.configuration.TrackClient;
import com.alejandro.mtobackoffice.client.dto.master.StationDto;
import com.alejandro.mtobackoffice.configuration.security.SecurityRoles;
import com.alejandro.mtobackoffice.ui.MainLayout;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.router.Menu;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.security.AuthenticationContext;
import jakarta.annotation.security.RolesAllowed;
import tools.jackson.databind.ObjectMapper;

import java.util.List;
import java.util.Map;

/**
 * Las estaciones: su codigo (MOM), su nombre completo (Modi'n Merkaz, V34 de mto-configuration) y su
 * paquete de ejecucion. Se filtran en el servicio por el texto, que mira tambien el nombre completo, y
 * por el paquete, que viaja por su id: las del EP6 y ninguna mas. Sus vias, seccionadores y aisladores
 * se editan en su pantalla.
 */
@Route(value = MasterView.ROUTE_PREFIX + "/estaciones", layout = MainLayout.class)
@PageTitle("Estaciones")
@Menu(title = "Estaciones", order = 11, icon = "vaadin:building")
@RolesAllowed(SecurityRoles.CONFIG_READ)
public class StationsView extends MasterView<StationDto> {

    private final ReferenceCatalog catalog;
    private final ComboBox<RefItem> executionPackage;

    public StationsView(StationClient client, ExecutionPackageClient packages, TrackClient tracks,
                        BusinessEntityClient companies, AuthenticationContext authentication, ObjectMapper objectMapper) {
        super(MasterResource.STATIONS, StationDto.class, client, authentication, objectMapper);
        this.catalog = new ReferenceCatalog(packages, client, tracks, companies);
        executionPackage = Pickers.reference("Paquete", catalog.packages());
        executionPackage.setId("stations-package");
        executionPackage.addValueChangeListener(change -> refresh());
        init();
    }

    @Override
    protected List<Component> extraFilters() {
        return List.of(executionPackage);
    }

    @Override
    protected void addFilters(Map<String, Object> filter) {
        if (executionPackage.getValue() != null) {
            filter.put("executionPackageId", executionPackage.getValue().id());
        }
    }

    @Override
    protected void configureColumns(Grid<StationDto> grid) {
        // De izquierda a derecha, el nombre completo y luego el codigo, como en mto-frontend.
        grid.addColumn(StationDto::getFullName).setHeader("Nombre").setKey("fullName").setSortProperty("fullName").setSortable(true)
                .setFlexGrow(1);
        grid.addColumn(StationDto::getName).setHeader("Codigo").setKey("name").setSortProperty("name").setSortable(true).setAutoWidth(true);
        grid.addColumn(dto -> catalog.packageName(dto.getExecutionPackageId())).setHeader("Paquete de ejecucion").setKey("executionPackage")
                .setSortProperty("executionPackage.name").setSortable(true).setAutoWidth(true);
    }

    @Override
    protected StationDto newDto() {
        return new StationDto();
    }

    @Override
    protected MasterEditorDialog<StationDto> editor(StationDto dto) {
        return new StationEditor(dto, catalog, this::save, this::onSaved);
    }

    @Override
    protected void onSaved(StationDto saved) {
        catalog.invalidate();
        super.onSaved(saved);
    }

    @Override
    protected String describe(StationDto dto) {
        return MasterHistory.station(dto, catalog);
    }

    @Override
    protected String deleteConsequences() {
        return " Si tiene vias enlazadas, seccionadores, aisladores o accesos a via, el servicio no la borra.";
    }

    @Override
    protected String labelOf(StationDto dto) {
        return dto.getName() == null ? super.labelOf(dto) : dto.getName();
    }
}
