package com.alejandro.mtobackoffice.ui.production;

import com.alejandro.mtobackoffice.client.dto.production.DailyReportDto;
import com.alejandro.mtobackoffice.client.dto.production.ProductionTeamDto;
import com.alejandro.mtobackoffice.client.dto.production.ReportPeopleRequest;
import com.alejandro.mtobackoffice.client.dto.production.ReportPersonDto;
import com.alejandro.mtobackoffice.client.dto.production.ReportPersonRole;
import com.alejandro.mtobackoffice.client.dto.production.TeamPersonDto;
import com.alejandro.mtobackoffice.client.error.BackofficeApiException;
import com.alejandro.mtobackoffice.ui.support.Screens;
import com.alejandro.mtobackoffice.ui.support.UiErrors;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.BigDecimalField;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;

/**
 * Quien trabajo en un parte: la lista entera, que sustituye a la anterior. Se quita al ausente, se ajustan
 * las horas (de 0 a 24, con dos decimales) y se anade a alguien del equipo o un refuerzo de otro equipo de
 * construccion. No puede quedar vacia. Lo evidente se comprueba antes de llamar.
 */
public class ReportPeopleDialog extends Dialog {

    public static final String SAVE_ID = "report-people-save";
    static final BigDecimal MAX_HOURS = new BigDecimal("24");

    /** Una fila: la persona tal como se pinta y el campo con sus horas. */
    private record Row(UUID personId, String label, ReportPersonRole role, BigDecimalField hours) {
    }

    private final List<Row> rows = new ArrayList<>();
    private final VerticalLayout list = new VerticalLayout();
    private final Span error = new Span();
    private final ComboBox<Candidate> add = new ComboBox<>("Anadir a alguien");
    private final Map<UUID, Candidate> candidates = new LinkedHashMap<>();

    /** Alguien de un equipo de construccion que se puede anadir, con como entraria en el parte. */
    record Candidate(TeamPersonDto person, String teamCode, ReportPersonRole role) {
        String label() {
            return person.label() + " · " + teamCode;
        }
    }

    public ReportPeopleDialog(DailyReportDto report, ProductionClients clients, Consumer<DailyReportDto> saved) {
        setHeaderTitle("Quien trabajo en " + report.code());
        setCloseOnOutsideClick(false);
        setWidth("min(90vw, 640px)");
        list.setPadding(false);
        list.setSpacing(false);
        list.setId("report-people-rows");
        error.setId("report-people-error");
        error.getStyle().set("color", "var(--lumo-error-text-color)");
        for (ReportPersonDto person : report.people()) {
            rows.add(row(person.personId(), person.label(), person.role(), person.hours()));
        }
        loadCandidates(report, clients);
        add.setId("report-people-add");
        add.setPlaceholder("De este equipo o un refuerzo de otro");
        add.setItemLabelGenerator(Candidate::label);
        add.setWidthFull();
        add.addValueChangeListener(change -> {
            if (change.getValue() != null) {
                Candidate candidate = change.getValue();
                rows.add(row(candidate.person().personId(), candidate.person().label(), candidate.role(), new BigDecimal("8")));
                add.clear();
                repaint();
            }
        });
        add(list, add, error);
        repaint();

        Button save = new Button("Guardar", click -> save(report, clients, saved));
        save.setId(SAVE_ID);
        save.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        getFooter().add(new Button("Cancelar", click -> close()), save);
    }

    private static Row row(UUID personId, String label, ReportPersonRole role, BigDecimal hours) {
        BigDecimalField field = new BigDecimalField();
        field.setId("report-person-hours-" + personId);
        field.setAriaLabel("Horas de " + label);
        field.setWidth("7em");
        field.setValue(hours);
        return new Row(personId, label, role, field);
    }

    private void loadCandidates(DailyReportDto report, ProductionClients clients) {
        try {
            for (ProductionTeamDto team : clients.catalog().teams(true, null)) {
                boolean own = team.id().equals(report.teamId());
                for (TeamPersonDto person : team.crew()) {
                    ReportPersonRole role = !own ? ReportPersonRole.REINFORCEMENT
                            : team.leader() != null && person.personId().equals(team.leader().personId()) ? ReportPersonRole.LEADER
                            : ReportPersonRole.LINEMAN;
                    candidates.putIfAbsent(person.personId(), new Candidate(person, team.code(), role));
                }
            }
        } catch (BackofficeApiException failure) {
            // Sin equipos no hay a quien anadir; lo que ya esta en el parte se puede seguir ajustando.
            UiErrors.show(failure);
        }
    }

    private void repaint() {
        list.removeAll();
        for (Row row : rows) {
            Span label = new Span(row.label() + (row.role() == null ? "" : " · " + row.role().label()));
            Button remove = Screens.rowButton("report-person-remove-" + row.personId(), VaadinIcon.TRASH, "Quitar a " + row.label(), click -> {
                rows.remove(row);
                repaint();
            });
            remove.addThemeVariants(ButtonVariant.LUMO_ERROR);
            HorizontalLayout line = new HorizontalLayout(label, row.hours(), remove);
            line.setAlignItems(FlexComponent.Alignment.BASELINE);
            line.setWidthFull();
            line.expand(label);
            list.add(line);
        }
        List<UUID> present = rows.stream().map(Row::personId).toList();
        add.setItems(candidates.values().stream().filter(candidate -> !present.contains(candidate.person().personId())).toList());
    }

    /** Lo que impide guardar unas horas, o {@code null}: obligatorias, de 0 a 24, con dos decimales como mucho. */
    static String hoursProblem(BigDecimal hours) {
        if (hours == null) {
            return "Las horas son obligatorias";
        }
        if (hours.signum() < 0) {
            return "No puede ser negativo";
        }
        if (hours.compareTo(MAX_HOURS) > 0) {
            return "Como mucho 24 horas";
        }
        return hours.stripTrailingZeros().scale() > 2 ? "Como mucho 2 decimales" : null;
    }

    private void save(DailyReportDto report, ProductionClients clients, Consumer<DailyReportDto> saved) {
        error.setText("");
        if (rows.isEmpty()) {
            error.setText("Un parte tiene al menos una persona.");
            return;
        }
        boolean valid = true;
        for (Row row : rows) {
            String problem = hoursProblem(row.hours().getValue());
            row.hours().setInvalid(problem != null);
            row.hours().setErrorMessage(problem);
            valid &= problem == null;
        }
        if (!valid) {
            return;
        }
        try {
            DailyReportDto result = clients.reports().replacePeople(report.id(), new ReportPeopleRequest(rows.stream()
                    .map(row -> new ReportPeopleRequest.PersonHours(row.personId(), row.hours().getValue())).toList()));
            close();
            Screens.success("Guardado quien trabajo en " + report.code());
            saved.accept(result);
        } catch (BackofficeApiException failure) {
            UiErrors.show(failure);
        }
    }
}
