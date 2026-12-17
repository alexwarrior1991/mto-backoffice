package com.alejandro.mtobackoffice.ui.master;

import com.alejandro.mtobackoffice.client.configuration.BusinessEntityClient;
import com.alejandro.mtobackoffice.client.configuration.ExecutionPackageClient;
import com.alejandro.mtobackoffice.client.configuration.MasterResource;
import com.alejandro.mtobackoffice.client.configuration.StationClient;
import com.alejandro.mtobackoffice.client.configuration.TrackClient;
import com.alejandro.mtobackoffice.client.dto.master.TrackDto;
import com.alejandro.mtobackoffice.configuration.security.ProductionRoles;
import com.alejandro.mtobackoffice.configuration.security.SecurityRoles;
import com.alejandro.mtobackoffice.ui.MainLayout;
import com.alejandro.mtobackoffice.ui.production.ProductionRoutes;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.router.Menu;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.spring.security.AuthenticationContext;
import jakarta.annotation.security.RolesAllowed;
import tools.jackson.databind.ObjectMapper;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import com.alejandro.mtobackoffice.client.error.BackofficeApiException;
import com.alejandro.mtobackoffice.ui.support.UiErrors;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;

/**
 * Las vias: nombre, paquete y las estaciones que atraviesa. Sus perfiles (cientos por via) no
 * viajan en la lista ni se tocan al guardar. Cada fila ofrece ademas, a quien solo lee tambien, el
 * esquema de la via ({@link TrackSchematicDialog}): una llamada a {@code GET /tracks/{id}/schematic}.
 *
 * <p>Se filtran arriba, todo en el servicio: el texto, «Paquete» ({@code executionPackageId}), «Estacion»
 * ({@code stationId}: con un paquete elegido, entre las suyas, y cambiar de paquete la conserva si el nuevo
 * la tiene y la vacia si no), «Estado» ({@code enabled}) y «Perfiles» ({@code hasProfiles}: con alguno sin
 * borrar, o sin ninguno). Lo que no se elige no viaja. Como en mto-frontend.</p>
 *
 * <p>«Borrar» no borra una via de la que cuelga algo (409 {@code BUS-002}, con que y cuanto). Para eso
 * esta, con el mismo permiso ({@code config-delete}), «Borrar la via entera»
 * ({@code delete-whole-<id>}), que se la lleva con todo lo suyo y tiene su propia confirmacion
 * ({@link TrackWholeDeleteDialog}).</p>
 */
@Route(value = MasterView.ROUTE_PREFIX + "/vias", layout = MainLayout.class)
@PageTitle("Vias")
@Menu(title = "Vias", order = 12, icon = "vaadin:road")
@RolesAllowed(SecurityRoles.CONFIG_READ)
public class TracksView extends MasterView<TrackDto> {

    private final TrackClient tracks;
    private final ReferenceCatalog catalog;
    /** Con production-read cada fila ofrece ademas «Avance»: el avance de la obra en esa via. */
    private final boolean seesProgress;
    private final ComboBox<RefItem> executionPackage;
    private final ComboBox<RefItem> station;
    private final Select<EnabledFilter> state = EnabledFilter.select("Estado", "Todas", "Activas", "Inactivas");
    private final Select<EnabledFilter> profiles = EnabledFilter.select("Perfiles", "Todas", "Con perfiles", "Sin perfiles");
    /** Mientras el paquete recoloca la estacion: una sola peticion por cambio, la del paquete. */
    private boolean narrowing;

    public TracksView(TrackClient client, ExecutionPackageClient packages, StationClient stations,
                      BusinessEntityClient companies, AuthenticationContext authentication, ObjectMapper objectMapper) {
        super(MasterResource.TRACKS, TrackDto.class, client, authentication, objectMapper);
        this.tracks = client;
        this.catalog = new ReferenceCatalog(packages, stations, client, companies);
        this.seesProgress = authentication.hasRole(ProductionRoles.PRODUCTION_READ);
        executionPackage = Pickers.reference("Paquete", catalog.packages());
        executionPackage.setId("tracks-package");
        station = Pickers.reference("Estacion", catalog.stations());
        station.setId("tracks-station");
        state.setId("tracks-state");
        profiles.setId("tracks-profiles");
        executionPackage.addValueChangeListener(change -> {
            narrowStations(change.getValue());
            refresh();
        });
        station.addValueChangeListener(change -> {
            if (!narrowing) {
                refresh();
            }
        });
        state.addValueChangeListener(change -> refresh());
        profiles.addValueChangeListener(change -> refresh());
        init();
    }

    /**
     * Las estaciones que ofrece «Estacion»: las del paquete elegido, o todas sin paquete. La elegida se queda si
     * el paquete nuevo la tiene; si no, se vacia, para que nunca viaje una estacion que el desplegable no ofrece.
     */
    private void narrowStations(RefItem pkg) {
        List<RefItem> offered = pkg == null ? catalog.stations() : catalog.stationsIn(pkg.id());
        RefItem chosen = station.getValue();
        narrowing = true;
        try {
            station.setItems(offered);
            station.setValue(chosen != null && offered.contains(chosen) ? chosen : null);
        } finally {
            narrowing = false;
        }
    }

    @Override
    protected List<Component> extraFilters() {
        return List.of(executionPackage, station, state, profiles);
    }

    @Override
    protected void addFilters(Map<String, Object> filter) {
        if (executionPackage.getValue() != null) {
            filter.put("executionPackageId", executionPackage.getValue().id());
        }
        if (station.getValue() != null) {
            filter.put("stationId", station.getValue().id());
        }
        if (state.getValue() != null && state.getValue().value() != null) {
            filter.put("enabled", state.getValue().value());
        }
        if (profiles.getValue() != null && profiles.getValue().value() != null) {
            filter.put("hasProfiles", profiles.getValue().value());
        }
    }

    @Override
    protected void configureColumns(Grid<TrackDto> grid) {
        grid.addColumn(TrackDto::getName).setHeader("Nombre").setKey("name").setSortProperty("name").setSortable(true).setFlexGrow(1);
        grid.addColumn(dto -> catalog.packageName(dto.getExecutionPackageId())).setHeader("Paquete de ejecucion").setKey("executionPackage")
                .setSortProperty("executionPackage.name").setSortable(true).setAutoWidth(true);
        grid.addColumn(this::stationNames).setHeader("Estaciones").setKey("stations").setFlexGrow(1);
        grid.addColumn(dto -> yesNo(dto.getEnabled())).setHeader("Activa").setKey("enabled").setSortProperty("enabled").setSortable(true).setAutoWidth(true);
    }

    private String stationNames(TrackDto dto) {
        if (dto.getStationIds() == null) {
            return "";
        }
        return dto.getStationIds().stream().map(id -> catalog.stationRef(id).map(RefItem::label).orElse("#" + id))
                .collect(Collectors.joining(", "));
    }

    @Override
    protected void addRowActions(TrackDto row, HorizontalLayout actions) {
        actions.add(rowButton("schematic-" + row.getId(), VaadinIcon.SPLINE_CHART, "Esquema", click -> openSchematic(row)));
        if (seesProgress) {
            actions.add(rowButton("progress-" + row.getId(), VaadinIcon.BAR_CHART, "Avance de la obra",
                    click -> UI.getCurrent().navigate(ProductionRoutes.TRACKS + "/" + row.getId())));
        }
    }

    @Override
    protected void addDeleteActions(TrackDto row, HorizontalLayout actions) {
        Button whole = rowButton("delete-whole-" + row.getId(), VaadinIcon.ERASER, "Borrar la via entera",
                click -> new TrackWholeDeleteDialog(labelOf(row), () -> deleteWhole(row)).open());
        whole.addThemeVariants(ButtonVariant.LUMO_ERROR);
        actions.add(whole);
    }

    /**
     * La via con todo lo suyo, en una llamada que puede tardar. Si algo de otra via la usa, el servicio
     * no borra nada y su 409 lo dice. La lista se relee salga bien o no: de una respuesta que no llego
     * (el gateway corta a los 15 s) no se sabe si el servicio termino.
     */
    private void deleteWhole(TrackDto row) {
        try {
            tracks.deleteWhole(row.getId());
            Notification.show("Borrada la via entera " + labelOf(row), 3000, Notification.Position.BOTTOM_START)
                    .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
        } catch (BackofficeApiException failure) {
            UiErrors.show(failure);
        }
        catalog.invalidate();
        refresh();
    }

    /** Una llamada, y el servicio decide: la proyeccion ya viene ordenada y cacheada alli. */
    private void openSchematic(TrackDto row) {
        try {
            new TrackSchematicDialog(tracks.schematic(row.getId())).open();
        } catch (BackofficeApiException failure) {
            UiErrors.show(failure);
        }
    }

    @Override
    protected TrackDto newDto() {
        return new TrackDto();
    }

    @Override
    protected MasterEditorDialog<TrackDto> editor(TrackDto dto) {
        return new TrackEditor(dto, catalog, this::save, this::onSaved);
    }

    @Override
    protected void onSaved(TrackDto saved) {
        catalog.invalidate();
        super.onSaved(saved);
    }

    @Override
    protected String describe(TrackDto dto) {
        return MasterHistory.track(dto, catalog);
    }

    @Override
    protected String deleteConsequences() {
        return " Si tiene perfiles, seccionadores, aisladores o accesos a via, el servicio no la borra: para borrarla con todo lo suyo esta «Borrar la via entera».";
    }

    @Override
    protected String labelOf(TrackDto dto) {
        return dto.getName() == null ? super.labelOf(dto) : dto.getName();
    }
}
