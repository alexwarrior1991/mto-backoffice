package com.alejandro.mtobackoffice.ui.production.dashboard;

import com.alejandro.mtobackoffice.client.dto.DashboardQuery;
import com.alejandro.mtobackoffice.client.dto.production.ProductionDashboardDto;
import com.alejandro.mtobackoffice.client.error.BackofficeApiException;
import com.alejandro.mtobackoffice.configuration.security.ProductionRoles;
import com.alejandro.mtobackoffice.ui.MainLayout;
import com.alejandro.mtobackoffice.ui.dashboard.DashboardPeriod.Kind;
import com.alejandro.mtobackoffice.ui.dashboard.DashboardScopeBar;
import com.alejandro.mtobackoffice.ui.dashboard.DashboardSelection;
import com.alejandro.mtobackoffice.ui.dashboard.DashboardTexts;
import com.alejandro.mtobackoffice.ui.dashboard.PeriodOptions;
import com.alejandro.mtobackoffice.ui.dashboard.PlaceNames;
import com.alejandro.mtobackoffice.ui.dashboard.ReportDownloads;
import com.alejandro.mtobackoffice.ui.production.PerformanceView;
import com.alejandro.mtobackoffice.ui.production.ProductionClients;
import com.alejandro.mtobackoffice.ui.production.ProductionFormats;
import com.alejandro.mtobackoffice.ui.production.ProductionMapView;
import com.alejandro.mtobackoffice.ui.production.ProductionNames;
import com.alejandro.mtobackoffice.ui.production.ProductionRoutes;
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
 * El panel de la obra, como {@code ProductionDashboardPage} de mto-frontend: como va toda ella, un paquete o una via, entera o
 * en un periodo. Todas las cifras son del servicio. Lo que se mira viaja en la URL ({@link DashboardSelection}), y cada grafica
 * lleva a lo suyo: un paquete, a sus vias; una via, a su mapa; los partes, a su lista, y un equipo, a los rendimientos.
 */
@Route(value = ProductionRoutes.DASHBOARD, layout = MainLayout.class)
@PageTitle("Panel de produccion")
@Menu(title = "Panel", order = 79.02, icon = "vaadin:pie-chart")
@RolesAllowed(ProductionRoles.PRODUCTION_READ)
@CssImport("./dashboard/dashboard.css")
@CssImport("./dashboard/controls.css")
public class ProductionDashboardView extends VerticalLayout implements BeforeEnterObserver {

    private static final PeriodOptions PERIODS = PeriodOptions.WORKS;

    private final ProductionClients clients;
    private final PlaceNames places;
    private final DashboardScopeBar scope;
    private final ReportDownloads downloads = new ReportDownloads("dashboard", "panel-produccion");
    private final Span summary = new Span();
    private final Div content = new Div();
    private DashboardSelection selection = DashboardSelection.initial(PERIODS);

    public ProductionDashboardView(ProductionClients clients, AuthenticationContext authentication) {
        this.clients = clients;
        this.places = new PlaceNames(ProductionNames.of(clients, authentication).configuration().orElse(null));
        this.scope = new DashboardScopeBar(places, PERIODS, ProductionDashboardView::go);
        Button refresh = new Button("Actualizar", VaadinIcon.REFRESH.create(), click -> load());
        refresh.setId("dashboard-refresh");
        summary.setId("dashboard-summary");
        summary.addClassName("mto-ov-summary");
        Div actions = new Div(downloads, refresh);
        actions.addClassName("mto-ov-actions");
        Div toolbar = new Div(new Div(new H2("Panel de produccion"), summary), actions);
        toolbar.addClassName("mto-ov-toolbar");
        content.setId("dashboard-content");
        content.setWidthFull();
        content.addClassName("mto-ov-page");
        addClassName("mto-ov-page");
        add(toolbar, scope, content);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        selection = DashboardSelection.read(event.getLocation().getQueryParameters(), PERIODS);
        scope.show(selection);
        load();
    }

    private static void go(DashboardSelection next) {
        UI.getCurrent().navigate(ProductionDashboardView.class, next.parameters(PERIODS));
    }

    private void load() {
        DashboardQuery query = selection.query(Formats.today());
        content.removeAll();
        summary.setText("");
        downloads.removeAll();
        try {
            ProductionDashboardDto dashboard = named(clients.progress().dashboard(query));
            scope.showing(dashboard.from(), dashboard.to());
            summary.setText(describe(dashboard));
            downloads.offer(format -> clients.progress().dashboardFile(query, format));
            show(dashboard, new ReportLinks(query));
        } catch (BackofficeApiException failure) {
            UiErrors.show(failure);
            Span message = new Span("No se ha podido leer el panel: " + UiErrors.message(failure));
            message.setId("dashboard-failure");
            message.getElement().setAttribute("role", "alert");
            content.add(message);
        }
    }

    private void show(ProductionDashboardDto dashboard, ReportLinks reports) {
        if (dashboard.activities().isEmpty()) {
            content.add(new Span("Aqui no hay nada que hacer: los postes y los equipos llegan de Infraestructura."));
            return;
        }
        content.add(new DashboardTiles(dashboard, reports), new DashboardCards(dashboard, reports, destinations(dashboard)));
    }

    /** Los nombres que el servicio no tenga, completados una vez y al leer la respuesta ({@link PlaceNames} dice por que faltan). */
    private ProductionDashboardDto named(ProductionDashboardDto dashboard) {
        return dashboard.named(places.packageName(dashboard.executionPackageId(), dashboard.executionPackageName()),
                places.trackName(dashboard.trackId(), dashboard.trackName()),
                place -> place.named(places.packageName(place.executionPackageId(), place.executionPackageName()), places.trackName(place.trackId(), place.trackName())));
    }

    /** «EP6 · como va a 30/12/2026», y los dias de los partes y de los meses si no son los de toda la obra. */
    private String describe(ProductionDashboardDto dashboard) {
        return ProductionFormats.join(placeOf(dashboard), "como va a " + Formats.date(dashboard.asOf()),
                selection.period().kind() == Kind.WHOLE ? null : "partes y meses " + DashboardTexts.period(dashboard.from(), dashboard.to()));
    }

    private static String placeOf(ProductionDashboardDto dashboard) {
        if (dashboard.trackId() != null) {
            return PlaceNames.trackOfPackage(dashboard.executionPackageId(), dashboard.executionPackageName(), dashboard.trackId(), dashboard.trackName());
        }
        return dashboard.executionPackageId() == null ? "Toda la obra"
                : PlaceNames.packageText(dashboard.executionPackageId(), dashboard.executionPackageName());
    }

    private DashboardCards.Destinations destinations(ProductionDashboardDto dashboard) {
        return new DashboardCards.Destinations() {
            @Override
            public void tracksOf(Long packageId) {
                go(selection.of(packageId, null));
            }

            @Override
            public void map(Long packageId, Long trackId) {
                UI.getCurrent().navigate(ProductionMapView.class, ProductionMapView.query(packageId, trackId));
            }

            /** Con los dias del panel, tambien los de toda la obra: asi salen ya consultados. */
            @Override
            public void performance() {
                UI.getCurrent().navigate(PerformanceView.class, PerformanceView.query(dashboard.executionPackageId(), dashboard.from(), dashboard.to()));
            }
        };
    }
}
