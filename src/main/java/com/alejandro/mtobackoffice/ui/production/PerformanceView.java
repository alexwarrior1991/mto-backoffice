package com.alejandro.mtobackoffice.ui.production;

import com.alejandro.mtobackoffice.client.dto.production.TeamPerformanceDto;
import com.alejandro.mtobackoffice.client.error.BackofficeApiException;
import com.alejandro.mtobackoffice.configuration.security.ProductionRoles;
import com.alejandro.mtobackoffice.ui.MainLayout;
import com.alejandro.mtobackoffice.ui.master.Pickers;
import com.alejandro.mtobackoffice.ui.master.RefItem;
import com.alejandro.mtobackoffice.ui.support.QueryValues;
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

/**
 * Los rendimientos, como en mto-frontend: lo que hizo cada equipo de cada actividad entre dos fechas, por
 * dia trabajado y por hora-persona, de sus partes enviados y aprobados. Las cifras son del servicio. Quien llega desde el panel
 * trae sus filtros en la URL ({@link #query}), ya consultados.
 */
@Route(value = ProductionRoutes.PERFORMANCE, layout = MainLayout.class)
@PageTitle("Rendimientos")
@Menu(title = "Rendimientos", order = 79.4, icon = "vaadin:dashboard")
@RolesAllowed(ProductionRoles.PRODUCTION_READ)
public class PerformanceView extends VerticalLayout implements BeforeEnterObserver {

    private static final String PACKAGE_PARAMETER = "executionPackageId";
    private static final String FROM_PARAMETER = "from";
    private static final String TO_PARAMETER = "to";


    private final ProductionClients clients;
    private final ProductionNames names;
    private final ComboBox<RefItem> executionPackage;
    private final DatePicker from = new DatePicker("Desde");
    private final DatePicker to = new DatePicker("Hasta");
    private final Grid<TeamPerformanceDto> grid = new Grid<>();

    public PerformanceView(ProductionClients clients, AuthenticationContext authentication) {
        this.clients = clients;
        this.names = ProductionNames.of(clients, authentication);
        setSizeFull();
        executionPackage = Pickers.reference("Paquete de ejecucion", names.packages());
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

    /** La query con la que esta pantalla se abre ya consultada. */
    public static QueryParameters query(Long packageId, LocalDate from, LocalDate to) {
        Map<String, Object> values = new LinkedHashMap<>();
        values.put(PACKAGE_PARAMETER, packageId);
        values.put(FROM_PARAMETER, from);
        values.put(TO_PARAMETER, to);
        return QueryValues.of(values);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        QueryParameters parameters = event.getLocation().getQueryParameters();
        QueryValues query = new QueryValues(parameters);
        executionPackage.setValue(names.packageRef(query.id(PACKAGE_PARAMETER).orElse(null)));
        from.setValue(query.date(FROM_PARAMETER).orElse(null));
        to.setValue(query.date(TO_PARAMETER).orElse(null));
        if (!parameters.getParameters().isEmpty()) {
            refresh();
        }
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
