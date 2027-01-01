package com.alejandro.mtobackoffice.ui.maintenance.overview;

import com.alejandro.mtobackoffice.client.dto.maintenance.overview.DashboardDto;
import com.alejandro.mtobackoffice.client.dto.DashboardQuery;
import com.alejandro.mtobackoffice.client.error.BackofficeApiException;
import com.alejandro.mtobackoffice.configuration.security.MaintenanceRoles;
import com.alejandro.mtobackoffice.ui.MainLayout;
import com.alejandro.mtobackoffice.ui.dashboard.DashboardScopeBar;
import com.alejandro.mtobackoffice.ui.dashboard.DashboardSelection;
import com.alejandro.mtobackoffice.ui.dashboard.DashboardSelection.Scope;
import com.alejandro.mtobackoffice.ui.dashboard.DashboardTexts;
import com.alejandro.mtobackoffice.ui.dashboard.PeriodOptions;
import com.alejandro.mtobackoffice.ui.dashboard.PlaceNames;
import com.alejandro.mtobackoffice.ui.dashboard.ReportDownloads;
import com.alejandro.mtobackoffice.ui.maintenance.MaintenanceClients;
import com.alejandro.mtobackoffice.ui.maintenance.MaintenanceNames;
import com.alejandro.mtobackoffice.ui.maintenance.MaintenanceRoutes;
import com.alejandro.mtobackoffice.ui.support.Formats;
import com.alejandro.mtobackoffice.ui.support.UiErrors;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.dependency.CssImport;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.Menu;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.security.AuthenticationContext;
import jakarta.annotation.security.RolesAllowed;

/**
 * El panel de mantenimiento, como {@code MaintenanceDashboardPage} de mto-frontend: como va la revision de un periodo y sus
 * defectos, de toda la obra, de un paquete o de una via. Todas las cifras son del servicio. Lo que se mira viaja en la URL
 * ({@link DashboardSelection}), y cada grafica lleva a lo suyo: un paquete, a sus vias; una via, a su mapa.
 */
@Route(value = MaintenanceRoutes.DASHBOARD, layout = MainLayout.class)
@PageTitle("Panel de mantenimiento")
@Menu(title = "Panel", order = 60.1, icon = "vaadin:pie-chart")
@RolesAllowed(MaintenanceRoles.MAINTENANCE_READ)
@CssImport("./dashboard/dashboard.css")
@CssImport("./dashboard/controls.css")
public class MaintenanceDashboardView extends VerticalLayout implements BeforeEnterObserver {

    private static final PeriodOptions PERIODS = PeriodOptions.YEARLY;

    private final MaintenanceClients clients;
    private final OverviewNames overviewNames;
    private final DashboardScopeBar scope;
    private final ReportDownloads downloads = new ReportDownloads("dashboard", "panel-mantenimiento");
    private final Span summary = new Span();
    private final Div content = new Div();
    private DashboardSelection selection = DashboardSelection.initial(PERIODS);

    public MaintenanceDashboardView(MaintenanceClients clients, AuthenticationContext authentication) {
        this.clients = clients;
        MaintenanceNames names = MaintenanceNames.of(clients, authentication);
        this.overviewNames = new OverviewNames(names);
        this.scope = new DashboardScopeBar(new PlaceNames(names.configuration().orElse(null)), PERIODS, MaintenanceDashboardView::go);
        Button refresh = new Button("Actualizar", VaadinIcon.REFRESH.create(), click -> load());
        refresh.setId("dashboard-refresh");
        summary.setId("dashboard-summary");
        summary.addClassName("mto-ov-summary");
        Div toolbar = new Div(new Div(new H2("Panel de mantenimiento"), summary), actions(refresh));
        toolbar.addClassName("mto-ov-toolbar");
        content.setId("dashboard-content");
        content.setWidthFull();
        addClassName("mto-ov-page");
        add(toolbar, scope, content);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        selection = DashboardSelection.read(event.getLocation().getQueryParameters(), PERIODS);
        scope.show(selection);
        load();
    }

    private Div actions(Button refresh) {
        Div actions = new Div(downloads, refresh);
        actions.addClassName("mto-ov-actions");
        return actions;
    }

    private static void go(DashboardSelection next) {
        UI.getCurrent().navigate(MaintenanceDashboardView.class, next.parameters(PERIODS));
    }

    private void load() {
        DashboardQuery query = selection.query(Formats.today());
        content.removeAll();
        summary.setText("");
        downloads.removeAll();
        try {
            DashboardDto dashboard = overviewNames.complete(clients.overview().dashboard(query));
            summary.setText("Lo revisado y los defectos " + DashboardTexts.period(dashboard.from(), dashboard.to()));
            downloads.offer(format -> clients.overview().dashboardFile(query, format));
            content.add(new DashboardCharts(dashboard, selection.scope() == Scope.EVERYTHING, destinations()));
        } catch (BackofficeApiException failure) {
            UiErrors.show(failure);
            Span message = new Span("No se ha podido leer el panel: " + UiErrors.message(failure));
            message.setId("dashboard-failure");
            message.getElement().setAttribute("role", "alert");
            content.add(message);
        }
    }

    /** Las graficas llevan a lo suyo con el mismo periodo. */
    private DashboardCharts.Destinations destinations() {
        return new DashboardCharts.Destinations() {
            @Override
            public void tracksOf(Long packageId) {
                go(selection.of(packageId, null));
            }

            @Override
            public void map(Long packageId, Long trackId) {
                UI.getCurrent().navigate(MaintenanceMapView.class, MapSelection.of(packageId, trackId, selection.period()).parameters());
            }
        };
    }
}
