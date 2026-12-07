package com.alejandro.mtobackoffice.ui.production;

import com.alejandro.mtobackoffice.client.dto.production.ActivityDto;
import com.alejandro.mtobackoffice.client.dto.production.DailyReportDto;
import com.alejandro.mtobackoffice.client.dto.production.ProgressEntriesRequest;
import com.alejandro.mtobackoffice.client.dto.production.ProgressEntryDto;
import com.alejandro.mtobackoffice.client.dto.production.WireRunDto;
import com.alejandro.mtobackoffice.client.dto.production.WorkElementDto;
import com.alejandro.mtobackoffice.client.dto.production.WorkElementType;
import com.alejandro.mtobackoffice.client.dto.production.WorkUnit;
import com.alejandro.mtobackoffice.client.error.BackofficeApiException;
import com.alejandro.mtobackoffice.ui.master.Pickers;
import com.alejandro.mtobackoffice.ui.master.RefItem;
import com.alejandro.mtobackoffice.ui.support.Numbers;
import com.alejandro.mtobackoffice.ui.support.Screens;
import com.alejandro.mtobackoffice.ui.support.UiErrors;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.combobox.MultiSelectComboBox;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.BigDecimalField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.data.binder.ValueContext;

import java.math.BigDecimal;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;

/**
 * Registrar avance en un borrador, como en mto-frontend: una actividad activa, una via del paquete del
 * parte y, segun sobre que se mide, varios elementos de una vez (una unidad cada uno) o unos metros sobre un
 * canton. Solo se ofrece lo activo de esa via y de ese paquete. Que el elemento ya este hecho, que no le
 * aplique la actividad o que los metros pasen de la longitud del canton lo dice el servicio (409
 * {@code PRG-001} o 400), con el dialogo abierto. Una actividad registrada sin su anterior se guarda y se
 * avisa: el orden de montaje avisa, no bloquea.
 */
public class AddEntriesDialog extends Dialog {

    public static final String SAVE_ID = "report-entries-save";
    static final int NOTES_LENGTH = 500;

    private final DailyReportDto report;
    private final ProductionClients clients;
    private final ComboBox<ActivityDto> activity = new ComboBox<>("Actividad");
    private final ComboBox<RefItem> track;
    private final MultiSelectComboBox<WorkElementDto> elements = new MultiSelectComboBox<>("Elementos");
    private final ComboBox<WireRunDto> wireRun = new ComboBox<>("Canton");
    private final BigDecimalField metres = new BigDecimalField("Metros");
    private final BigDecimalField fromKp = new BigDecimalField("Desde KP");
    private final BigDecimalField toKp = new BigDecimalField("Hasta KP");
    private final HorizontalLayout stretch = new HorizontalLayout(fromKp, toKp);
    private final TextArea notes = new TextArea("Notas");

    public AddEntriesDialog(DailyReportDto report, ProductionClients clients, ProductionNames names, Runnable saved) {
        this.report = report;
        this.clients = clients;
        setHeaderTitle("Registrar avance en " + report.code());
        setCloseOnOutsideClick(false);
        setWidth("min(90vw, 640px)");

        activity.setId("report-entry-activity");
        activity.setItemLabelGenerator(ActivityDto::name);
        activity.setItems(activeActivities());
        activity.setWidthFull();
        track = Pickers.reference("Via", names.tracks(report.executionPackageId()));
        track.setId("report-entry-track");
        track.setHelperText("Del paquete del parte");
        track.setWidthFull();
        elements.setId("report-entry-elements");
        elements.setItemLabelGenerator(WorkElementDto::label);
        elements.setHelperText("Uno o varios: una unidad cada uno");
        elements.setWidthFull();
        wireRun.setId("report-entry-wire-run");
        wireRun.setItemLabelGenerator(WireRunDto::code);
        wireRun.setWidthFull();
        wireRun.addValueChangeListener(change -> {
            WireRunDto chosen = change.getValue();
            wireRun.setHelperText(chosen == null ? null : ProductionFormats.join(chosen.systemOrDefault().label(),
                    "Longitud: " + ProductionFormats.quantity(chosen.lengthM(), WorkUnit.METRE)));
            fromKp.setHelperText(chosen == null ? "En metros" : "El canton empieza en " + ProductionFormats.number(chosen.startKp()));
            toKp.setHelperText(chosen == null ? "En metros" : "y acaba en " + ProductionFormats.number(chosen.endKp()));
        });
        fromKp.setId("report-entry-from-kp");
        toKp.setId("report-entry-to-kp");
        fromKp.setHelperText("En metros");
        toKp.setHelperText("En metros");
        metres.setId("report-entry-metres");
        metres.setHelperText("Los de este parte. Con el tramo entre dos KP pueden ir vacios: son su distancia");
        notes.setId("report-entry-notes");
        notes.setMaxLength(NOTES_LENGTH);
        notes.setWidthFull();
        // Otra actividad u otra via son otros elementos: lo elegido se vacia y se vuelve a pedir.
        activity.addValueChangeListener(change -> offer());
        track.addValueChangeListener(change -> offer());

        VerticalLayout layout = new VerticalLayout(activity, track, elements, wireRun, stretch, metres, notes);
        layout.setPadding(false);
        add(layout);
        offer();

        Button save = new Button("Registrar", click -> save(saved));
        save.setId(SAVE_ID);
        save.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        getFooter().add(new Button("Cancelar", click -> close()), save);
    }

    private List<ActivityDto> activeActivities() {
        try {
            return clients.catalog().activities().stream().filter(ActivityDto::isActive).toList();
        } catch (BackofficeApiException failure) {
            UiErrors.show(failure);
            return List.of();
        }
    }

    /** Lo que se ofrece con la actividad y la via elegidas: sus elementos de ese tipo, o sus cantones. */
    private void offer() {
        ActivityDto chosen = activity.getValue();
        Long trackId = track.getValue() == null ? null : track.getValue().id();
        boolean ready = chosen != null && trackId != null;
        boolean onWireRuns = chosen != null && chosen.isMeasuredOnWireRuns();
        activity.setHelperText(chosen == null || chosen.scope() == null ? null : "Se mide sobre: " + chosen.scope().label());
        elements.clear();
        wireRun.clear();
        elements.setVisible(ready && !onWireRuns);
        wireRun.setVisible(ready && onWireRuns);
        metres.setVisible(ready && onWireRuns);
        stretch.setVisible(ready && onWireRuns);
        if (!ready) {
            return;
        }
        try {
            if (onWireRuns) {
                // Solo los tramos del sistema de la actividad: en los demas el servicio la rechaza.
                wireRun.setItems(clients.wireRuns().enabledOnTrack(trackId).stream().filter(chosen::appliesTo).toList());
            } else {
                elements.setLabel(chosen.scope().label());
                elements.setItems(clients.catalog().enabledOnTrack(elementType(chosen), trackId, report.executionPackageId()));
            }
        } catch (BackofficeApiException failure) {
            UiErrors.show(failure);
        }
    }

    /** El tipo de elemento sobre el que se mide la actividad: se llaman igual que su alcance. */
    static WorkElementType elementType(ActivityDto activity) {
        return activity.scope() == null ? WorkElementType.UNKNOWN : WorkElementType.of(activity.scope().name());
    }

    /** Un KP de un tramo: con signo, 9 enteros y 3 decimales; vacio vale, porque el tramo es opcional. */
    private static String kpProblem(BigDecimalField field, BigDecimal value) {
        return value != null && Numbers.digits(9, 3).apply(value.abs(), new ValueContext(field)).isError() ? "Como mucho 9 enteros y 3 decimales" : null;
    }

    private static boolean required(com.vaadin.flow.component.HasValidation field, boolean missing, String message) {
        field.setInvalid(missing);
        field.setErrorMessage(missing ? message : null);
        return !missing;
    }

    private void save(Runnable saved) {
        ActivityDto chosen = activity.getValue();
        boolean valid = required(activity, chosen == null, "La actividad es obligatoria");
        valid &= required(track, track.getValue() == null, "La via es obligatoria");
        if (!valid) {
            return;
        }
        ProgressEntriesRequest request;
        if (chosen.isMeasuredOnWireRuns()) {
            valid = required(wireRun, wireRun.getValue() == null, "El canton es obligatorio");
            // El tramo, como en mto-frontend: los dos KP o ninguno, y distintos. Que caiga dentro del canton lo dice el servicio.
            BigDecimal from = fromKp.getValue();
            BigDecimal to = toKp.getValue();
            String fromProblem = kpProblem(fromKp, from);
            String toProblem = kpProblem(toKp, to);
            if (fromProblem == null && toProblem == null && (from == null) != (to == null)) {
                if (from == null) {
                    fromProblem = "Con un KP va tambien el otro";
                } else {
                    toProblem = "Con un KP va tambien el otro";
                }
            }
            if (fromProblem == null && toProblem == null && from != null && from.compareTo(to) == 0) {
                toProblem = "Tiene que ser otro KP";
            }
            valid &= required(fromKp, fromProblem != null, fromProblem);
            valid &= required(toKp, toProblem != null, toProblem);
            boolean stretched = from != null && to != null && fromProblem == null && toProblem == null;
            // Con el tramo dicho, los metros pueden ir vacios: son su distancia, y los pone el servicio.
            BigDecimal value = metres.getValue();
            String problem = value == null ? (stretched ? null : "Los metros son obligatorios, o el tramo entre dos KP")
                    : value.signum() <= 0 ? "Tiene que ser mayor que cero"
                    : Numbers.digits(9, 3).apply(value, new ValueContext(metres)).isError() ? "Como mucho 9 enteros y 3 decimales" : null;
            valid &= required(metres, problem != null, problem);
            if (!valid) {
                return;
            }
            request = ProgressEntriesRequest.onWireRun(chosen.code(), wireRun.getValue().id(), value, notes.getValue(), from, to);
        } else {
            if (!required(elements, elements.getValue().isEmpty(), "Elige al menos uno")) {
                return;
            }
            request = ProgressEntriesRequest.onElements(chosen.code(), elements.getValue().stream().map(WorkElementDto::id).toList(), notes.getValue());
        }
        try {
            List<ProgressEntryDto> created = clients.reports().addEntries(report.id(), request);
            close();
            Screens.success("Registrado: " + (created.size() == 1 ? "1 linea" : created.size() + " lineas"));
            // El orden de montaje avisa y no bloquea: la linea esta guardada.
            for (String warning : new LinkedHashSet<>(created.stream().map(ProgressEntryDto::warning).filter(Objects::nonNull).toList())) {
                Notification.show(warning, 10000, Notification.Position.BOTTOM_START).addThemeVariants(NotificationVariant.LUMO_WARNING);
            }
            saved.run();
        } catch (BackofficeApiException failure) {
            UiErrors.show(failure);
        }
    }
}
