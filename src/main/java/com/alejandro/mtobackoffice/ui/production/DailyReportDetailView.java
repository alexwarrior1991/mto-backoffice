package com.alejandro.mtobackoffice.ui.production;

import java.util.List;
import java.util.stream.Collectors;
import com.alejandro.mtobackoffice.client.dto.production.ReportVehicleDto;
import com.alejandro.mtobackoffice.client.dto.production.FleetVehicleDto;
import com.alejandro.mtobackoffice.client.dto.production.DailyReportDto;
import com.alejandro.mtobackoffice.client.dto.production.MaterialUsageDto;
import com.alejandro.mtobackoffice.client.dto.production.ProgressEntryDto;
import com.alejandro.mtobackoffice.client.dto.production.ReportPersonDto;
import com.alejandro.mtobackoffice.client.error.BackofficeApiException;
import com.alejandro.mtobackoffice.client.error.NotFoundApiException;
import com.alejandro.mtobackoffice.configuration.security.ProductionRoles;
import com.alejandro.mtobackoffice.configuration.security.StockRoles;
import com.alejandro.mtobackoffice.ui.MainLayout;
import com.alejandro.mtobackoffice.ui.support.Formats;
import com.alejandro.mtobackoffice.ui.support.RevisionsDialog;
import com.alejandro.mtobackoffice.ui.support.Screens;
import com.alejandro.mtobackoffice.ui.support.UiErrors;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.data.renderer.ComponentRenderer;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.HasDynamicTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouteParameters;
import com.vaadin.flow.spring.security.AuthenticationContext;
import jakarta.annotation.security.RolesAllowed;

import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * La ficha de un parte diario, como en mto-frontend: su cabecera, lo que se hizo y quien trabajo. Solo un
 * borrador se edita ({@code production-write}): sus datos, sus personas y sus lineas, y se envia. Uno
 * enviado se aprueba o se rechaza con su motivo, que lo devuelve a borrador ({@code production-supervise} y
 * {@code production-write}, {@code hasAllRoles}). Uno aprobado ya no cambia. Borrar un borrador pide
 * {@code production-delete}. Solo se ofrece lo que el estado admite; decide el servicio (409 {@code RPT-001}),
 * y que el parte sea del ambito de quien escribe, tambien (403 {@code SCP-403}). Es el enlace de los avisos
 * de mto-notification ({@code /produccion/partes/{id}}).
 *
 * <p>El material gastado se apunta en el borrador (con {@code stock-read}, para buscarlo en el almacen) y sale de
 * mto-stock al enviar el parte: cada linea dice como fue su salida, y la que quedo sin respuesta o rechazada se
 * vuelve a pedir con su boton. Lo que ya salio no se quita.</p>
 */
@Route(value = ProductionRoutes.REPORTS + "/:" + DailyReportDetailView.REPORT_ID_PARAMETER, layout = MainLayout.class)
@RolesAllowed(ProductionRoles.PRODUCTION_READ)
public class DailyReportDetailView extends VerticalLayout implements BeforeEnterObserver, HasDynamicTitle {

    public static final String REPORT_ID_PARAMETER = "reportId";
    public static final String VEHICLES_ID = "report-vehicles";
    public static final String CHANGE_VEHICLES_ID = "report-change-vehicles";
    static final String NO_VEHICLES = "Este parte no tiene vehiculos.";

    private final ProductionClients clients;
    private final ProductionNames names;
    private final boolean canWrite;
    private final boolean canSupervise;
    private final boolean canDelete;
    /** Con stock-read se puede buscar el material y el almacen de una linea: sin el, no se ofrece apuntar. */
    private final boolean readsStock;

    private final H2 title = new H2();
    private final HorizontalLayout heading = new HorizontalLayout(title);
    private final Div summary = new Div();
    private final Div rejection = new Div();
    private final HorizontalLayout buttons = new HorizontalLayout();
    private final HorizontalLayout entriesBar = new HorizontalLayout();
    private final HorizontalLayout peopleBar = new HorizontalLayout();
    private final HorizontalLayout vehiclesBar = new HorizontalLayout();
    private final Span vehicles = new Span();
    /** La flota activa, leida la primera vez que hace falta; {@code null} mientras no se sabe. */
    private List<FleetVehicleDto> fleet;
    /** Un servicio anterior no tiene la flota (404) ni la ruta de los vehiculos de un parte: no se ofrece cambiarlos. */
    private boolean fleetMissing;
    private final HorizontalLayout materialsBar = new HorizontalLayout();
    private final Grid<MaterialUsageDto> materials = new Grid<>();
    private final Grid<ProgressEntryDto> entries = new Grid<>();
    private final Grid<ReportPersonDto> people = new Grid<>();
    private DailyReportDto report;

    public static RouteParameters parametersOf(UUID reportId) {
        return new RouteParameters(REPORT_ID_PARAMETER, reportId.toString());
    }

    public DailyReportDetailView(ProductionClients clients, AuthenticationContext authentication) {
        this.clients = clients;
        this.names = ProductionNames.of(clients, authentication);
        this.canWrite = authentication.hasRole(ProductionRoles.PRODUCTION_WRITE);
        this.canSupervise = authentication.hasAllRoles(ProductionRoles.PRODUCTION_SUPERVISE, ProductionRoles.PRODUCTION_WRITE);
        this.canDelete = authentication.hasRole(ProductionRoles.PRODUCTION_DELETE);
        this.readsStock = authentication.hasRole(StockRoles.STOCK_READ);
        setSizeFull();

        heading.setAlignItems(FlexComponent.Alignment.BASELINE);
        summary.setId("report-summary");
        rejection.setId("report-rejection");
        rejection.getStyle().set("color", "var(--lumo-error-text-color)");
        buttons.setAlignItems(FlexComponent.Alignment.BASELINE);
        buttons.getStyle().set("flex-wrap", "wrap");
        entriesBar.setAlignItems(FlexComponent.Alignment.BASELINE);
        peopleBar.setAlignItems(FlexComponent.Alignment.BASELINE);
        vehiclesBar.setAlignItems(FlexComponent.Alignment.BASELINE);
        vehicles.setId(VEHICLES_ID);
        materialsBar.setAlignItems(FlexComponent.Alignment.BASELINE);

        entries.setId("report-entries-grid");
        entries.addColumn(ProgressEntryDto::activityName).setHeader("Actividad").setKey("activity").setAutoWidth(true);
        entries.addColumn(DailyReportDetailView::target).setHeader("Sobre").setKey("target").setAutoWidth(true);
        entries.addColumn(entry -> names.trackName(entry.trackId())).setHeader("Via").setKey("track").setAutoWidth(true);
        entries.addColumn(entry -> ProductionFormats.quantity(entry.quantity(), entry.unit())).setHeader("Cantidad").setKey("quantity")
                .setAutoWidth(true);
        entries.addColumn(entry -> entry.notes() == null ? "" : entry.notes()).setHeader("Notas").setKey("notes").setAutoWidth(true);
        entries.addColumn(new ComponentRenderer<>(this::entryActions)).setHeader("").setKey("actions").setAutoWidth(true).setFlexGrow(0);
        entries.setAllRowsVisible(true);

        materials.setId("report-materials-grid");
        materials.addColumn(MaterialUsageDto::materialLabel).setHeader("Material").setKey("material").setAutoWidth(true);
        materials.addColumn(line -> names.warehouseName(line.warehouseId())).setHeader("Almacen").setKey("warehouse").setAutoWidth(true);
        materials.addColumn(line -> (ProductionFormats.number(line.quantity()) + " " + (line.unitOfMeasure() == null ? "" : line.unitOfMeasure()))
                .trim()).setHeader("Cantidad").setKey("quantity").setAutoWidth(true);
        materials.addColumn(line -> line.notes() == null ? "" : line.notes()).setHeader("Notas").setKey("notes").setAutoWidth(true);
        materials.addColumn(DailyReportDetailView::stockState).setHeader("Salida del almacen").setKey("stock").setAutoWidth(true);
        materials.addColumn(new ComponentRenderer<>(this::materialActions)).setHeader("").setKey("actions").setAutoWidth(true).setFlexGrow(0);
        materials.setAllRowsVisible(true);

        people.setId("report-people-grid");
        people.addColumn(ReportPersonDto::label).setHeader("Persona").setKey("person").setAutoWidth(true);
        people.addColumn(person -> person.role() == null ? "" : person.role().label()).setHeader("Como").setKey("role").setAutoWidth(true);
        people.addColumn(person -> ProductionFormats.number(person.hours())).setHeader("Horas").setKey("hours").setAutoWidth(true);
        people.setAllRowsVisible(true);

        add(heading, summary, rejection, buttons, entriesBar, entries, materialsBar, materials, peopleBar, people, vehiclesBar, vehicles);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        String id = event.getRouteParameters().get(REPORT_ID_PARAMETER).orElse("");
        load(id, target -> event.forwardTo(target));
    }

    @Override
    public String getPageTitle() {
        return report == null ? "Parte diario" : report.code();
    }

    /** Lee la ficha y la pinta. Si no existe, se dice y de vuelta a la lista; otro fallo deja el motivo y «Reintentar». */
    private void load(String id, Consumer<Class<? extends Component>> toList) {
        try {
            Screens.clearLoadFailure(this);
            paint(clients.reports().findById(UUID.fromString(id)));
        } catch (IllegalArgumentException | NotFoundApiException missing) {
            Notification.show("No existe el parte " + id, 5000, Notification.Position.BOTTOM_START).addThemeVariants(NotificationVariant.LUMO_ERROR);
            toList.accept(DailyReportsView.class);
        } catch (BackofficeApiException failure) {
            UiErrors.show(failure);
            Screens.showLoadFailure(this, "el parte", failure, () -> UI.getCurrent().navigate(DailyReportsView.class),
                    () -> load(id, target -> UI.getCurrent().navigate(target)));
        }
    }

    /** Tras una escritura que no devuelve el parte entero: se relee. */
    private void reload() {
        try {
            paint(clients.reports().findById(report.id()));
        } catch (BackofficeApiException failure) {
            UiErrors.show(failure);
        }
    }

    static String target(ProgressEntryDto entry) {
        if (entry.element() != null) {
            ProgressEntryDto.ElementRef element = entry.element();
            String kp = element.kp() == null ? "" : " (kp " + ProductionFormats.number(element.kp()) + ")";
            return (element.type() == null ? "" : element.type().label() + " ") + element.code() + kp
                    + (Boolean.FALSE.equals(element.enabled()) ? " (retirado)" : "");
        }
        return ProductionFormats.join("Canton " + entry.targetCode(), entry.hasStretch()
                ? "KP " + ProductionFormats.number(entry.fromKp()) + " a " + ProductionFormats.number(entry.toKp()) : null);
    }

    private void paint(DailyReportDto loaded) {
        report = loaded;
        boolean editable = loaded.isDraft() && canWrite;
        title.setText(loaded.code());
        Span badge = ProductionFormats.statusBadge(loaded.status());
        badge.setId("report-status");
        heading.removeAll();
        heading.add(title, badge);

        summary.removeAll();
        summary.add(new Div(ProductionFormats.join("Fecha: " + ProductionFormats.date(loaded.reportDate()),
                "Turno: " + (loaded.shift() == null ? "" : loaded.shift().label()), "Equipo: " + loaded.teamLabel(),
                "Paquete: " + names.packageName(loaded.executionPackageId()), "Horas-persona: " + ProductionFormats.number(loaded.personHours()))));
        if (loaded.notes() != null && !loaded.notes().isBlank()) {
            summary.add(new Div("Notas: " + loaded.notes()));
        }
        if (loaded.incidents() != null && !loaded.incidents().isBlank()) {
            summary.add(new Div("Incidencias: " + loaded.incidents()));
        }
        if (loaded.submittedAt() != null) {
            summary.add(new Div("Enviado por " + loaded.submittedBy() + " el " + Formats.dateTime(loaded.submittedAt())));
        }
        if (loaded.approvedAt() != null) {
            summary.add(new Div("Aprobado por " + loaded.approvedBy() + " el " + Formats.dateTime(loaded.approvedAt())));
        }
        boolean rejected = loaded.isDraft() && loaded.rejectionReason() != null && !loaded.rejectionReason().isBlank();
        rejection.setVisible(rejected);
        rejection.setText(rejected ? "Rechazado por " + loaded.rejectedBy() + " el " + Formats.dateTime(loaded.rejectedAt()) + ": "
                + loaded.rejectionReason() : "");

        paintButtons(loaded, editable);
        entriesBar.removeAll();
        entriesBar.add(new H3("Avance registrado"), new Span(loaded.entries().size() == 1 ? "1 linea" : loaded.entries().size() + " lineas"));
        if (editable) {
            Button add = new Button("Registrar avance", VaadinIcon.PLUS.create(),
                    click -> new AddEntriesDialog(loaded, clients, names, this::reload).open());
            add.setId("report-add-entries");
            entriesBar.add(add);
        }
        materialsBar.removeAll();
        materialsBar.add(new H3("Material gastado"), new Span(loaded.materials().size() == 1 ? "1 linea" : loaded.materials().size() + " lineas"));
        if (editable && readsStock) {
            Button material = new Button("Apuntar material", VaadinIcon.PACKAGE.create(),
                    click -> new AddMaterialDialog(loaded, clients, this::reload).open());
            material.setId("report-add-material");
            materialsBar.add(material);
        }
        materials.setItems(loaded.materials());
        materials.getColumnByKey("actions").setVisible(canWrite);
        peopleBar.removeAll();
        peopleBar.add(new H3("Quien trabajo"), new Span(loaded.people().size() == 1 ? "1 persona" : loaded.people().size() + " personas"));
        if (editable) {
            Button change = new Button("Cambiar", VaadinIcon.USERS.create(), click -> new ReportPeopleDialog(loaded, clients, this::paint).open());
            change.setId("report-change-people");
            peopleBar.add(change);
        }
        vehiclesBar.removeAll();
        vehiclesBar.add(new H3("Vehiculos"), new Span(loaded.vehicles().size() == 1 ? "1 vehiculo" : loaded.vehicles().size() + " vehiculos"));
        if (editable && offersVehicles()) {
            Button change = new Button("Vehiculos", VaadinIcon.TRUCK.create(),
                    click -> new ReportVehiclesDialog(loaded, fleet == null ? List.of() : fleet, clients, this::paint).open());
            change.setId(CHANGE_VEHICLES_ID);
            vehiclesBar.add(change);
        }
        vehicles.setText(loaded.vehicles().isEmpty() ? NO_VEHICLES
                : loaded.vehicles().stream().map(ReportVehicleDto::label).collect(Collectors.joining(", ")));
        entries.setItems(loaded.entries());
        entries.getColumnByKey("actions").setVisible(editable);
        people.setItems(loaded.people());
    }

    /**
     * Si se ofrece cambiar los vehiculos: la flota activa se pide una vez, cuando un borrador la necesita. Un
     * 404 es un servicio anterior, sin flota ni ruta de vehiculos: no se ofrece. Otro fallo se avisa, y se
     * ofrece igual (con lo que ya lleva el parte) y se vuelve a pedir la proxima vez.
     */
    private boolean offersVehicles() {
        if (fleetMissing) {
            return false;
        }
        if (fleet == null) {
            try {
                List<FleetVehicleDto> read = clients.catalog().vehicles(true);
                fleet = read == null ? List.of() : read;
            } catch (NotFoundApiException missing) {
                fleetMissing = true;
                return false;
            } catch (BackofficeApiException failure) {
                UiErrors.show(failure);
            }
        }
        return true;
    }

    private void paintButtons(DailyReportDto loaded, boolean editable) {
        buttons.removeAll();
        buttons.add(new Button("Volver a los partes", VaadinIcon.ARROW_LEFT.create(), click -> UI.getCurrent().navigate(DailyReportsView.class)));
        if (editable) {
            Button edit = new Button("Modificar", VaadinIcon.EDIT.create(), click -> new ReportEditorDialog(loaded, clients, names, this::paint).open());
            edit.setId("report-edit");
            Button submit = new Button("Enviar", VaadinIcon.PAPERPLANE.create(), click -> Screens.confirm("Enviar " + ProductionFormats.reportLabel(loaded),
                    "Desde que se envia, lo registrado cuenta en el avance y el parte deja de poder cambiarse, salvo que se rechace.", "Enviar",
                    () -> transition(() -> clients.reports().submit(loaded.id()), "Enviado el parte " + loaded.code())));
            submit.setId("report-submit");
            submit.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
            buttons.add(edit, submit);
        }
        if (loaded.isSubmitted() && canSupervise) {
            Button approve = new Button("Aprobar", VaadinIcon.CHECK.create(), click -> Screens.confirm("Aprobar " + ProductionFormats.reportLabel(loaded),
                    "Un parte aprobado ya no cambia.", "Aprobar",
                    () -> transition(() -> clients.reports().approve(loaded.id()), "Aprobado el parte " + loaded.code())));
            approve.setId("report-approve");
            approve.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_SUCCESS);
            Button reject = new Button("Rechazar", VaadinIcon.CLOSE.create(), click -> new RejectReportDialog(loaded, clients, this::paint).open());
            reject.setId("report-reject");
            buttons.add(approve, reject);
        }
        Button history = new Button("Historial", VaadinIcon.CLOCK.create(), click -> new RevisionsDialog<>(loaded.code(),
                (page, size) -> clients.reports().revisions(loaded.id(), page, size), ProductionFormats::describe).open());
        history.setId("report-history");
        buttons.add(history);
        if (loaded.isDraft() && canDelete) {
            Button delete = new Button("Borrar", VaadinIcon.TRASH.create(), click -> Screens.confirm("Borrar " + ProductionFormats.reportLabel(loaded),
                    "Se borra el borrador con sus personas y sus lineas; lo que tenia registrado vuelve a estar pendiente.", "Borrar", this::delete));
            delete.setId("report-delete");
            delete.addThemeVariants(ButtonVariant.LUMO_ERROR);
            buttons.add(delete);
        }
    }

    /** Como fue la salida de una linea; si el almacen dijo que no, con su motivo. */
    static String stockState(MaterialUsageDto line) {
        String state = line.stockStatus() == null ? "" : line.stockStatus().label();
        return line.stockError() == null || line.stockError().isBlank() ? state : state + ": " + line.stockError();
    }

    /**
     * Lo que admite una linea de material, y solo a quien escribe: quitarla de un borrador si seguro que no
     * salio del almacen (la que se quedo sin respuesta pudo salir), y volver a pedir su salida en un parte enviado o aprobado. Lo que ya salio, nada.
     */
    private Component materialActions(MaterialUsageDto line) {
        HorizontalLayout actions = new HorizontalLayout();
        actions.setSpacing(false);
        if (!canWrite || !line.isOutstanding()) {
            return actions;
        }
        if (report.sendsMaterials()) {
            actions.add(Screens.rowButton("report-material-sync-" + line.id(), VaadinIcon.REFRESH, "Volver a pedir la salida al almacen",
                    click -> syncMaterial(line)));
        } else if (report.isDraft() && line.isRemovable()) {
            Button remove = Screens.rowButton("report-material-remove-" + line.id(), VaadinIcon.TRASH, "Quitar " + line.materialLabel(),
                    click -> removeMaterial(line));
            remove.addThemeVariants(ButtonVariant.LUMO_ERROR);
            actions.add(remove);
        }
        return actions;
    }

    private void syncMaterial(MaterialUsageDto line) {
        try {
            MaterialUsageDto synced = clients.reports().syncMaterial(report.id(), line.id());
            if (synced.isOutstanding()) {
                Notification.show("El almacen no ha hecho la salida: " + stockState(synced), 8000, Notification.Position.BOTTOM_START)
                        .addThemeVariants(NotificationVariant.LUMO_WARNING);
            } else {
                Screens.success("Material sacado del almacen");
            }
        } catch (BackofficeApiException failure) {
            UiErrors.show(failure);
        }
        reload();
    }

    private void removeMaterial(MaterialUsageDto line) {
        try {
            clients.reports().removeMaterial(report.id(), line.id());
            Screens.success("Material quitado");
        } catch (BackofficeApiException failure) {
            UiErrors.show(failure);
        }
        reload();
    }

    private Component entryActions(ProgressEntryDto entry) {
        Button remove = Screens.rowButton("report-entry-remove-" + entry.id(), VaadinIcon.TRASH, "Quitar " + entry.activityName() + " de "
                + entry.targetCode(), click -> Screens.confirm("Quitar la linea", entry.activityName() + " sobre " + entry.targetCode()
                + " deja de estar registrado y se puede volver a registrar.", "Quitar", () -> removeEntry(entry)));
        remove.addThemeVariants(ButtonVariant.LUMO_ERROR);
        return remove;
    }

    /** Una transicion pinta lo que devuelve el servicio; si la rechaza, se dice y se relee, porque el estado pudo cambiar. */
    private void transition(Supplier<DailyReportDto> call, String done) {
        try {
            paint(call.get());
            Screens.success(done);
        } catch (BackofficeApiException failure) {
            UiErrors.show(failure);
            reload();
        }
    }

    private void removeEntry(ProgressEntryDto entry) {
        try {
            clients.reports().removeEntry(report.id(), entry.id());
            Screens.success("Linea quitada");
        } catch (BackofficeApiException failure) {
            UiErrors.show(failure);
        }
        reload();
    }

    private void delete() {
        try {
            clients.reports().delete(report.id());
            Screens.success("Borrado el parte " + report.code());
            UI.getCurrent().navigate(DailyReportsView.class);
        } catch (BackofficeApiException failure) {
            UiErrors.show(failure);
            reload();
        }
    }
}
