package com.alejandro.mtobackoffice.ui.maintenance;

import com.alejandro.mtobackoffice.client.dto.maintenance.TeamDto;
import com.alejandro.mtobackoffice.client.dto.maintenance.TeamVehicleRefDto;
import com.alejandro.mtobackoffice.client.error.BackofficeApiException;
import com.alejandro.mtobackoffice.client.dto.resources.PersonSummaryDto;
import com.alejandro.mtobackoffice.configuration.security.MaintenanceRoles;
import com.alejandro.mtobackoffice.configuration.security.ResourcesRoles;
import com.alejandro.mtobackoffice.ui.MainLayout;
import com.alejandro.mtobackoffice.ui.resources.UnitDetailView;
import com.alejandro.mtobackoffice.ui.resources.VehicleDetailView;
import com.alejandro.mtobackoffice.ui.support.Screens;
import com.alejandro.mtobackoffice.ui.support.UiErrors;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.data.renderer.ComponentRenderer;
import com.vaadin.flow.router.Menu;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.security.AuthenticationContext;
import jakarta.annotation.security.RolesAllowed;

import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Los equipos de mantenimiento, sin paginar (son pocos) y de solo lectura para todos: un equipo se crea
 * y se cambia en Recursos > Organigrama, y aqui llega por evento con su jefe, su supervisor, sus linemen
 * y sus vehiculos. La fila lleva a su unidad del organigrama y a su vehiculo principal (con
 * {@code resources-read}). Uno local, de antes de mto-resources, se sigue viendo, marcado.
 */
@Route(value = MaintenanceRoutes.TEAMS, layout = MainLayout.class)
@PageTitle("Equipos")
@Menu(title = "Equipos", order = 66, icon = "vaadin:specialist")
@RolesAllowed(MaintenanceRoles.MAINTENANCE_READ)
public class TeamsView extends VerticalLayout {

    public static final String ACTIONS_COLUMN = "actions";
    /** Un equipo de antes de mto-resources: se lee, y ya no se da a ordenes ni a turnos nuevos. */
    public static final String LOCAL = "Local (ya no se usa)";

    private final MaintenanceClients clients;
    private final MaintenanceNames names;
    private final boolean readsResources;
    private final Span count = new Span();
    private final Grid<TeamDto> grid = new Grid<>();

    public TeamsView(MaintenanceClients clients, AuthenticationContext authentication) {
        this.clients = clients;
        this.names = MaintenanceNames.of(clients, authentication);
        this.readsResources = authentication.hasRole(ResourcesRoles.RESOURCES_READ);
        setSizeFull();

        HorizontalLayout toolbar = new HorizontalLayout(count);
        toolbar.setAlignItems(FlexComponent.Alignment.BASELINE);
        toolbar.setWidthFull();
        toolbar.expand(count);

        grid.setId("teams-grid");
        grid.addColumn(TeamDto::code).setHeader("Codigo").setKey("code").setAutoWidth(true);
        grid.addColumn(TeamDto::name).setHeader("Nombre").setKey("name").setAutoWidth(true);
        grid.addColumn(team -> team.fromResources() ? "mto-resources" : LOCAL).setHeader("Origen").setKey("origin").setAutoWidth(true);
        grid.addColumn(team -> label(team.leader())).setHeader("Jefe").setKey("leader").setAutoWidth(true);
        grid.addColumn(team -> label(team.supervisor())).setHeader("Supervisor").setKey("supervisor").setAutoWidth(true);
        grid.addColumn(team -> team.fromResources() ? String.valueOf(team.members().size()) : "").setHeader("Linemen").setKey("members")
                .setAutoWidth(true);
        grid.addColumn(TeamDto::baseName).setHeader("Base").setKey("baseName").setAutoWidth(true);
        grid.addColumn(TeamsView::vehiclesText).setHeader("Vehiculos").setKey("vehicle").setAutoWidth(true);
        grid.addColumn(team -> team.executionPackageIds().stream().sorted().map(names::packageName).collect(Collectors.joining(", ")))
                .setHeader("Paquetes").setKey("packages").setFlexGrow(1);
        grid.addColumn(team -> team.isActive() ? "Activo" : "Retirado").setHeader("Estado").setKey("active").setAutoWidth(true);
        grid.addColumn(new ComponentRenderer<>(this::rowActions)).setHeader("").setKey(ACTIONS_COLUMN).setAutoWidth(true).setFlexGrow(0);
        grid.setSizeFull();

        add(new H2("Equipos"), toolbar, grid);
        expand(grid);
        refresh();
    }

    private Component rowActions(TeamDto team) {
        HorizontalLayout actions = new HorizontalLayout();
        actions.setSpacing(false);
        // Ningun equipo se cambia aqui: se ofrece ir a Recursos, si se puede leer.
        if (team.fromResources() && readsResources && team.sourceEntityId() != null) {
            actions.add(Screens.rowButton("team-unit-" + team.id(), VaadinIcon.SITEMAP, "Abrir en el organigrama",
                    click -> UI.getCurrent().navigate(UnitDetailView.class, UnitDetailView.parametersOf(team.sourceEntityId()))));
        }
        UUID mainVehicle = mainVehicleId(team);
        if (team.fromResources() && readsResources && mainVehicle != null) {
            actions.add(Screens.rowButton("team-vehicle-" + team.id(), VaadinIcon.TRUCK, "Abrir su vehiculo principal",
                    click -> UI.getCurrent().navigate(VehicleDetailView.class, VehicleDetailView.parametersOf(mainVehicle))));
        }
        return actions;
    }

    /** El principal de sus vehiculos; si ninguno lo dice, el de por defecto. */
    private static UUID mainVehicleId(TeamDto team) {
        return team.teamVehicles().stream().filter(TeamVehicleRefDto::isMain).map(TeamVehicleRefDto::id).findFirst()
                .orElse(team.defaultVehicleId());
    }

    /**
     * Los codigos de sus vehiculos, el principal marcado. De un equipo local, o de un servicio anterior
     * que no los dice, el texto de siempre.
     */
    static String vehiclesText(TeamDto team) {
        if (team.vehicles() == null) {
            return team.vehicle();
        }
        return team.teamVehicles().stream().map(vehicle -> vehicle.isMain() ? vehicle.label() + " (principal)" : vehicle.label())
                .collect(Collectors.joining(", "));
    }

    private static String label(PersonSummaryDto person) {
        return person == null ? "" : person.label();
    }

    void refresh() {
        try {
            List<TeamDto> teams = clients.catalog().teams().stream().sorted(Comparator.comparing(TeamDto::code)).toList();
            grid.setItems(teams);
            count.setText(teams.size() + " equipos");
        } catch (BackofficeApiException failure) {
            UiErrors.show(failure);
        }
    }
}
