package com.alejandro.mtobackoffice.ui.production;

import com.alejandro.mtobackoffice.client.dto.production.TeamPerformanceDto;
import com.alejandro.mtobackoffice.client.error.BackofficeApiException;
import com.alejandro.mtobackoffice.configuration.security.ProductionRoles;
import com.alejandro.mtobackoffice.ui.MainLayout;
import com.alejandro.mtobackoffice.ui.master.Pickers;
import com.alejandro.mtobackoffice.ui.master.RefItem;
import com.alejandro.mtobackoffice.ui.support.UiErrors;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.Menu;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.security.AuthenticationContext;
import jakarta.annotation.security.RolesAllowed;

import java.util.List;

/**
 * Los rendimientos, como en mto-frontend: lo que hizo cada equipo de cada actividad entre dos fechas, por
 * dia trabajado y por hora-persona, de sus partes enviados y aprobados. Las cifras son del servicio.
 */
@Route(value = ProductionRoutes.PERFORMANCE, layout = MainLayout.class)
@PageTitle("Rendimientos")
@Menu(title = "Rendimientos", order = 79.4, icon = "vaadin:dashboard")
@RolesAllowed(ProductionRoles.PRODUCTION_READ)
public class PerformanceView extends VerticalLayout {

    private final ProductionClients clients;
    private final ComboBox<RefItem> executionPackage;
    private final DatePicker from = new DatePicker("Desde");
    private final DatePicker to = new DatePicker("Hasta");
    private final Grid<TeamPerformanceDto> grid = new Grid<>();

    public PerformanceView(ProductionClients clients, AuthenticationContext authentication) {
        this.clients = clients;
        setSizeFull();
        executionPackage = Pickers.reference("Paquete de ejecucion", ProductionNames.of(clients, authentication).packages());
        executionPackage.setId("performance-package");
        executionPackage.setPlaceholder("Toda la obra");
        from.setId("performance-from");
        from.setClearButtonVisible(true);
        to.setId("performance-to");
        to.setClearButtonVisible(true);
        // Como en mto-frontend: se consulta al pulsar, no al entrar ni con cada filtro.
        Button consult = new Button("Consultar", VaadinIcon.SEARCH.create(), click -> refresh());
        consult.setId("performance-consult");
        HorizontalLayout filters = new HorizontalLayout(executionPackage, from, to, consult);
        filters.setAlignItems(FlexComponent.Alignment.BASELINE);

        grid.setId("performance-grid");
        grid.addColumn(row -> row.teamName() == null ? row.teamCode() : row.teamCode() + " · " + row.teamName()).setHeader("Equipo").setKey("team")
                .setAutoWidth(true);
        grid.addColumn(TeamPerformanceDto::activityName).setHeader("Actividad").setKey("activity").setAutoWidth(true);
        grid.addColumn(row -> ProductionFormats.quantity(row.quantity(), row.unit())).setHeader("Hecho").setKey("quantity").setAutoWidth(true);
        grid.addColumn(TeamPerformanceDto::days).setHeader("Dias").setKey("days").setAutoWidth(true);
        grid.addColumn(row -> ProductionFormats.quantity(row.perDay(), row.unit())).setHeader("Por dia").setKey("perDay").setAutoWidth(true);
        grid.addColumn(row -> ProductionFormats.number(row.personHours())).setHeader("Horas-persona").setKey("personHours").setAutoWidth(true);
        grid.addColumn(row -> ProductionFormats.quantity(row.perPersonHour(), row.unit())).setHeader("Por hora-persona").setKey("perPersonHour")
                .setAutoWidth(true);
        grid.setSizeFull();
        add(new H2("Rendimientos"), filters, new Span("Elige las fechas y pulsa «Consultar». De los partes enviados y aprobados entre ellas, los dos dias incluidos."), grid);
        expand(grid);
    }

    void refresh() {
        boolean backwards = from.getValue() != null && to.getValue() != null && to.getValue().isBefore(from.getValue());
        to.setInvalid(backwards);
        to.setErrorMessage(backwards ? "No puede ser anterior al inicio" : null);
        if (backwards) {
            // Como en mto-frontend: unas fechas al reves no se piden.
            grid.setItems(List.of());
            return;
        }
        try {
            grid.setItems(clients.progress().teams(executionPackage.getValue() == null ? null : executionPackage.getValue().id(), from.getValue(),
                    to.getValue()));
        } catch (BackofficeApiException failure) {
            UiErrors.show(failure);
            grid.setItems(List.of());
        }
    }
}
