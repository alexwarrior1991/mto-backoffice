package com.alejandro.mtobackoffice.ui.maintenance;

import com.alejandro.mtobackoffice.client.dto.maintenance.AssetSummaryDto;
import com.alejandro.mtobackoffice.client.dto.maintenance.CatenaryAssetType;
import com.alejandro.mtobackoffice.client.dto.MergePatch;
import com.alejandro.mtobackoffice.client.dto.maintenance.PossessionType;
import com.alejandro.mtobackoffice.client.dto.maintenance.ShiftDto;
import com.alejandro.mtobackoffice.client.dto.maintenance.ShiftUpdateRequest;
import com.alejandro.mtobackoffice.client.dto.maintenance.ShiftVehicleDto;
import com.alejandro.mtobackoffice.client.dto.maintenance.TeamSummaryDto;
import com.alejandro.mtobackoffice.client.dto.resources.InstrumentSummaryDto;
import com.alejandro.mtobackoffice.client.dto.resources.OrganizationUnitKind;
import com.alejandro.mtobackoffice.client.dto.resources.PersonCategory;
import com.alejandro.mtobackoffice.client.dto.resources.PersonSummaryDto;
import com.alejandro.mtobackoffice.client.dto.resources.VehicleSummaryDto;
import com.alejandro.mtobackoffice.client.error.BackofficeApiException;
import com.alejandro.mtobackoffice.client.error.ValidationApiException;
import com.alejandro.mtobackoffice.ui.master.Pickers;
import com.alejandro.mtobackoffice.ui.master.RefItem;
import com.alejandro.mtobackoffice.ui.resources.ResourcesPickers;
import com.alejandro.mtobackoffice.ui.support.DateTimeFields;
import com.alejandro.mtobackoffice.ui.support.Numbers;
import com.alejandro.mtobackoffice.ui.support.Screens;
import com.alejandro.mtobackoffice.ui.support.UiErrors;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.combobox.MultiSelectComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.datetimepicker.DateTimePicker;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.textfield.BigDecimalField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.Binder;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.function.Consumer;
import java.util.stream.Collectors;

/**
 * Alta y modificacion de un turno planificado o en curso: fecha, posesion y vias (al menos una) son
 * obligatorias; los seccionadores que se abren se buscan en el servidor. La modificacion manda solo
 * lo que cambio, con vias y seccionadores enteros si cambiaron; lo que tenia valor y el
 * {@code PUT} parcial no sabe vaciar no se deja vaciar. Que una via desviada pida posesion total lo
 * dice el servicio al trabajar sus tareas.
 *
 * <p>La dotacion y los vehiculos son de mto-resources y se buscan alli con {@code resources-read}: el
 * jefe, cualquiera menos un operario; el supervisor, de supervisor para arriba; los linemen, operarios o
 * jefes de equipo; los vehiculos, activos y disponibles. En el alta, lo que se deje vacio lo copia el
 * servicio del equipo si es de mto-resources. Las demas reglas (de 2 a 6 linemen para iniciar, las plazas,
 * el remolque, una persona o un vehiculo en otro turno del dia) las dice el servicio con 409
 * {@code SHF-001}, con el dialogo abierto. Sin {@code resources-read} la dotacion se lee y no viaja.</p>
 *
 * <p>Los instrumentos (pertigas, detectores, equipos de medida) tambien son de mto-resources: se eligen
 * los activos, con hasta cuando estan calibrados, y como los linemen y los vehiculos son un conjunto que,
 * vaciado, viaja a {@code null}. Lo caducado a la fecha del turno (una cualificacion de la dotacion, un
 * documento de un vehiculo, la calibracion de un instrumento) no entra: lo dice el servicio con 409
 * {@code SHF-001}, y un instrumento que todavia no ha llegado a mantenimiento, con 404
 * {@code MSI-404}.</p>
 */
public class ShiftEditorDialog extends Dialog {

    public static final String SAVE_ID = "shift-save";
    /** El jefe de un turno es cualquiera menos un operario. */
    static final List<PersonCategory> LEADER_CATEGORIES = PersonCategory.atLeast(PersonCategory.TEAM_LEADER.rank());
    static final List<PersonCategory> SUPERVISOR_CATEGORIES = PersonCategory.atLeast(PersonCategory.SUPERVISOR.rank());
    static final int TEXT_LENGTH = 120;

    private final Binder<ShiftForm> binder = new Binder<>(ShiftForm.class);
    private final ShiftForm form;
    private final boolean readsResources;

    public ShiftEditorDialog(ShiftDto existing, MaintenanceClients clients, MaintenanceNames names, MaintenanceCatalogs catalogs,
                             Consumer<ShiftDto> saved) {
        boolean creating = existing == null;
        this.form = ShiftForm.of(existing, names);
        this.readsResources = names.readsResources();
        setHeaderTitle(creating ? "Nuevo turno" : "Modificar " + existing.code());
        setCloseOnOutsideClick(false);
        setWidth("min(95vw, 820px)");

        DatePicker shiftDate = new DatePicker("Fecha");
        shiftDate.setId("shift-date");
        ComboBox<PossessionType> possession = new ComboBox<>("Posesion", PossessionType.selectable());
        possession.setId("shift-possession");
        possession.setItemLabelGenerator(PossessionType::label);
        possession.setHelperText("Parcial entre semana; los grupos 3 y 5 y las vias desviadas piden total");
        ComboBox<TeamSummaryDto> team = MaintenancePickers.team("Equipo", catalogs.assignableTeams());
        team.setId("shift-team");
        MultiSelectComboBox<RefItem> tracks = Pickers.references("Vias", names.tracks());
        tracks.setId("shift-tracks");
        tracks.setRequiredIndicatorVisible(true);
        ComboBox<RefItem> executionPackage = Pickers.reference("Paquete de ejecucion", names.packages());
        executionPackage.setId("shift-package");
        BigDecimalField startKp = new BigDecimalField("KP inicial");
        startKp.setId("shift-start-kp");
        BigDecimalField endKp = new BigDecimalField("KP final");
        endKp.setId("shift-end-kp");
        DateTimePicker plannedStart = DateTimeFields.picker("Inicio previsto");
        plannedStart.setId("shift-planned-start");
        DateTimePicker plannedEnd = DateTimeFields.picker("Fin previsto");
        plannedEnd.setId("shift-planned-end");
        MultiSelectComboBox<AssetSummaryDto> disconnectors = MaintenancePickers.assets("Seccionadores que se abren", clients.assets(),
                CatenaryAssetType.DISCONNECTOR);
        disconnectors.setId("shift-disconnectors");
        TextField baseName = new TextField("Base");
        baseName.setId("shift-base");
        baseName.setMaxLength(TEXT_LENGTH);
        baseName.setHelperText("Vacia en el alta: la del equipo");
        TextField vehicle = new TextField("Vehiculo");
        vehicle.setId("shift-vehicle");
        vehicle.setMaxLength(TEXT_LENGTH);
        TextField earthingPoints = new TextField("Puntos de puesta a tierra");
        earthingPoints.setId("shift-earthing");
        earthingPoints.setMaxLength(500);
        TextField parkingPlace = new TextField("Estacionamiento");
        parkingPlace.setId("shift-parking");
        parkingPlace.setMaxLength(255);
        TextArea personnel = new TextArea("Personal");
        personnel.setId("shift-personnel");
        TextField measurementEquipment = new TextField("Equipos de medida");
        measurementEquipment.setId("shift-measurement");
        measurementEquipment.setMaxLength(500);
        TextArea observations = new TextArea("Observaciones");
        observations.setId("shift-observations");

        binder.forField(shiftDate).asRequired("La fecha es obligatoria").bind("shiftDate");
        binder.forField(possession).asRequired("La posesion es obligatoria").bind("possessionType");
        binder.forField(team).bind("teamId");
        binder.forField(tracks).withValidator(selected -> !selected.isEmpty(), "Al menos una via").bind("trackIds");
        binder.forField(executionPackage).bind("executionPackageId");
        binder.forField(startKp).withValidator(Numbers.kp()).bind("startKp");
        Binder.Binding<ShiftForm, BigDecimal> end = binder.forField(endKp)
                .withValidator(Numbers.kp())
                .withValidator(kp -> kp == null || startKp.getValue() == null || kp.compareTo(startKp.getValue()) > 0,
                        "El KP final tiene que ser mayor que el inicial")
                .bind("endKp");
        startKp.addValueChangeListener(change -> end.validate());
        binder.forField(plannedStart).bind("plannedStart");
        Binder.Binding<ShiftForm, LocalDateTime> finish = binder.forField(plannedEnd)
                .withValidator(time -> time == null || plannedStart.getValue() == null || time.isAfter(plannedStart.getValue()),
                        "El fin previsto tiene que ser posterior al inicio")
                .bind("plannedEnd");
        plannedStart.addValueChangeListener(change -> finish.validate());
        binder.forField(disconnectors).bind("blockingDisconnectorIds");
        binder.forField(baseName).bind("baseName");
        binder.forField(vehicle).bind("vehicle");
        binder.forField(earthingPoints).bind("earthingPoints");
        binder.forField(parkingPlace).bind("parkingPlace");
        binder.forField(personnel).bind("personnel");
        binder.forField(measurementEquipment).bind("measurementEquipment");
        binder.forField(observations).bind("observations");

        FormLayout layout = new FormLayout(shiftDate, possession, tracks, team, executionPackage, startKp, endKp, plannedStart, plannedEnd,
                disconnectors);
        layout.setResponsiveSteps(new FormLayout.ResponsiveStep("0", 1), new FormLayout.ResponsiveStep("520px", 2));
        layout.setColspan(tracks, 2);
        layout.setColspan(disconnectors, 2);
        if (readsResources) {
            String fromTeam = creating ? "Vacio: el del equipo, si es de mto-resources" : null;
            ComboBox<PersonSummaryDto> leader = ResourcesPickers.person("Jefe del turno", clients.people(), () -> LEADER_CATEGORIES);
            leader.setId("shift-leader");
            leader.setHelperText(fromTeam);
            ComboBox<PersonSummaryDto> supervisor = ResourcesPickers.person("Supervisor", clients.people(), () -> SUPERVISOR_CATEGORIES);
            supervisor.setId("shift-supervisor");
            supervisor.setHelperText(fromTeam);
            MultiSelectComboBox<PersonSummaryDto> linemen = ResourcesPickers.people("Linemen", clients.people(),
                    () -> OrganizationUnitKind.LINEMAN_CATEGORIES);
            linemen.setId("shift-linemen");
            linemen.setHelperText(creating ? "Vacio: los del equipo, si es de mto-resources. Para iniciar, de 2 a 6" : "Para iniciar, de 2 a 6");
            MultiSelectComboBox<VehicleSummaryDto> vehicles = ResourcesPickers.vehicles("Vehiculos", clients.vehicles());
            vehicles.setId("shift-vehicles");
            vehicles.setHelperText(creating ? "Vacio: el del equipo, si es de mto-resources" : null);
            binder.forField(leader).bind("teamLeaderPersonId");
            binder.forField(supervisor).bind("supervisorPersonId");
            binder.forField(linemen).bind("linemanPersonIds");
            binder.forField(vehicles).bind("vehicleIds");
            MultiSelectComboBox<InstrumentSummaryDto> instruments = ResourcesPickers.instruments("Instrumentos", clients.instruments());
            instruments.setId("shift-instruments");
            instruments.setHelperText("Los activos; la calibracion tiene que valer en la fecha del turno");
            binder.forField(instruments).bind("instrumentIds");
            layout.add(leader, supervisor, linemen, vehicles, instruments);
            layout.setColspan(linemen, 2);
            layout.setColspan(vehicles, 2);
            layout.setColspan(instruments, 2);
        } else if (existing != null) {
            // Sin resources-read la dotacion no se puede elegir: se lee como esta y no viaja.
            Div crew = new Div(crewText(existing));
            crew.setId("shift-crew-readonly");
            layout.add(crew);
            layout.setColspan(crew, 2);
        }
        layout.add(baseName, vehicle, earthingPoints, parkingPlace, measurementEquipment, personnel, observations);
        layout.setColspan(observations, 2);
        binder.readBean(form);
        add(layout);

        Button save = new Button("Guardar", click -> save(existing, clients, saved));
        save.setId(SAVE_ID);
        save.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        getFooter().add(new Button("Cancelar", click -> close()), save);
    }

    /** La dotacion, los vehiculos y, si los lleva, los instrumentos de un turno, para quien no puede elegirlos. */
    static String crewText(ShiftDto shift) {
        return "Jefe: " + (shift.teamLeader() == null ? "-" : shift.teamLeader().label())
                + " · Supervisor: " + (shift.supervisor() == null ? "-" : shift.supervisor().label())
                + " · Linemen: " + (shift.linemen().isEmpty() ? "-" : shift.linemen().stream().map(PersonSummaryDto::label).collect(Collectors.joining(", ")))
                + " · Vehiculos: " + (shift.vehicles().isEmpty() ? "-" : shift.vehicles().stream().map(ShiftVehicleDto::label).collect(Collectors.joining(", ")))
                + (shift.instruments().isEmpty() ? "" : " · Instrumentos: " + shift.instruments().stream().map(InstrumentSummaryDto::label)
                        .collect(Collectors.joining(", ")));
    }

    /** Un valor que habia no se deja vaciar; {@code wasEmpty} dice si se puede. */
    private void save(ShiftDto existing, MaintenanceClients clients, Consumer<ShiftDto> saved) {
        if (!binder.writeBeanIfValid(form)) {
            return;
        }
        try {
            ShiftDto result;
            if (existing == null) {
                result = clients.shifts().create(form.toRequest(readsResources));
            } else {
                MergePatch<ShiftUpdateRequest> patch = form.toPatch(existing, readsResources);
                if (patch.changesNothing()) {
                    close();
                    return;
                }
                result = clients.shifts().update(existing.id(), patch);
            }
            close();
            Screens.success("Guardado " + result.code());
            saved.accept(result);
        } catch (ValidationApiException validation) {
            Screens.showValidation(binder, validation);
        } catch (BackofficeApiException failure) {
            UiErrors.show(failure);
        }
    }
}
