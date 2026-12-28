package com.alejandro.mtobackoffice.ui.production;

import com.alejandro.mtobackoffice.client.dto.master.KpFormat;
import com.alejandro.mtobackoffice.client.dto.production.MarkingRequest;
import com.alejandro.mtobackoffice.client.dto.production.TrackProgressDto;
import com.alejandro.mtobackoffice.client.error.BackofficeApiException;
import com.alejandro.mtobackoffice.ui.master.RefItem;
import com.alejandro.mtobackoffice.ui.support.LazyPanel;
import com.alejandro.mtobackoffice.ui.support.Numbers;
import com.alejandro.mtobackoffice.ui.support.Screens;
import com.alejandro.mtobackoffice.ui.support.TextMatching;
import com.alejandro.mtobackoffice.ui.support.UiErrors;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.combobox.MultiSelectComboBox;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.GridMultiSelectionModel;
import com.vaadin.flow.component.grid.GridVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.NativeButton;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.tabs.Tab;
import com.vaadin.flow.component.tabs.Tabs;
import com.vaadin.flow.component.textfield.BigDecimalField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.renderer.ComponentRenderer;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.RouteParameters;
import com.vaadin.flow.router.RouterLink;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

/**
 * Marcar uno a uno en una via, como en mto-frontend: una fila por poste (o mensula, seccionador, aislador o canton) y una
 * columna por actividad. Tocar una casilla vacia la marca, y tocar una puesta a mano la quita; lo de un parte lleva a su
 * parte y no se cambia aqui. Donde una actividad no aplica no hay casilla: lo dice el servicio.
 *
 * <p>Para varios de una vez se eligen las filas, una a una o «del poste tal al poste cual», y las actividades.</p>
 */
class MarkOneByOnePanel extends LazyPanel {

    /** Hasta aqui la tabla mide lo que sus filas; con mas, tiene su altura y se desplaza. */
    private static final int FEW_ROWS = 12;

    private final MarkingScope scope;
    private final ComboBox<RefItem> track = new ComboBox<>("Via");
    private final VerticalLayout content = new VerticalLayout();
    private Marks.Kind kind = Marks.Kind.PROFILE;
    /** La actividad con la que se llego desde «Elegir postes»: sale puesta en la barra de varios. */
    private String pickedCode;
    private TrackProgressDto progress;
    private Matrix matrix;

    MarkOneByOnePanel(MarkingScope scope) {
        this.scope = scope;
        setId("mark-one-by-one");
        track.setId("mark-track");
        track.setItemLabelGenerator(RefItem::label);
        track.setWidth("min(100%, 20rem)");
        List<RefItem> items = scope.tracks().stream().map(id -> new RefItem(id, scope.names().trackName(id))).toList();
        track.setItems(items);
        track.setValue(items.isEmpty() ? null : items.getFirst());
        track.setVisible(items.size() > 1);
        track.addValueChangeListener(change -> {
            if (change.getValue() == null) {
                // Siempre hay una via: vaciarla es quedarse con la que estaba.
                track.setValue(change.getOldValue());
            } else if (change.isFromClient()) {
                reload();
            }
        });
        content.setPadding(false);
        add(track, content);
    }

    /** Llegar desde una actividad: lo suyo, con ella puesta para marcar varios. */
    void pick(Marks.Kind kind, String activityCode) {
        this.kind = kind;
        this.pickedCode = activityCode;
        if (progress != null) {
            show();
        }
    }

    @Override
    protected void load() {
        progress = null;
        if (track.getValue() == null) {
            content.removeAll();
            content.add(new Span("Este paquete no tiene ninguna via con algo que construir: republica los perfiles en Trabajos."));
            return;
        }
        if (read()) {
            show();
        }
    }

    private boolean read() {
        try {
            progress = scope.clients().progress().track(track.getValue().id());
            return true;
        } catch (BackofficeApiException failure) {
            UiErrors.show(failure);
            Button retry = new Button("Reintentar", VaadinIcon.REFRESH.create(), click -> reload());
            retry.setId("mark-track-retry");
            content.removeAll();
            content.add(new Span("No se ha podido leer la via: " + UiErrors.message(failure)), retry);
            return false;
        }
    }

    private void show() {
        content.removeAll();
        List<Marks.Kind> kinds = Marks.kindsOf(progress);
        String trackName = scope.names().trackName(track.getValue().id());
        if (kinds.isEmpty()) {
            content.add(new Span("En " + trackName + " no hay nada que marcar."));
            return;
        }
        Marks.Kind active = kinds.contains(kind) ? kind : kinds.getFirst();
        Tabs tabs = new Tabs();
        tabs.setId("mark-kinds");
        tabs.setWidthFull();
        Map<Tab, Marks.Kind> byTab = new LinkedHashMap<>();
        for (Marks.Kind each : kinds) {
            Tab tab = new Tab(each.label() + " (" + Marks.rowsOf(progress, each).size() + ")");
            tab.setId("mark-kind-" + each.name());
            byTab.put(tab, each);
            tabs.add(tab);
            if (each == active) {
                tabs.setSelectedTab(tab);
            }
        }
        tabs.addSelectedChangeListener(change -> {
            kind = byTab.get(change.getSelectedTab());
            show();
        });
        content.add(tabs);
        if (active != kind) {
            content.add(new Span("En " + trackName + " no hay " + kind.many() + " que marcar."));
        }
        matrix = new Matrix(active);
        content.add(matrix);
    }

    /** Tras escribir se relee la via y se repintan las filas en su sitio, sin perder por donde se iba. */
    private void afterWriting() {
        if (read() && !matrix.repaint()) {
            show();
        }
    }

    /** La tabla de una cosa (postes, cantones...) con lo que la acompana. */
    private final class Matrix extends VerticalLayout {

        private final Marks.Kind of;
        private final boolean onRuns;
        /** La misma lista que lleva la tabla: al releer la via se cambian sus filas en su sitio. */
        private final List<Marks.Row> rows;
        private final List<TrackProgressDto.Activity> activities;
        private final Grid<Marks.Row> grid = new Grid<>();
        private final TextField search = new TextField();
        private final ComboBox<Marks.Row> from = new ComboBox<>();
        private final ComboBox<Marks.Row> to = new ComboBox<>();
        private final Button range = new Button("Elegir");
        private final Span selected = new Span();
        private final Button unselect = new Button("Quitar la seleccion");
        private final MultiSelectComboBox<TrackProgressDto.Activity> chosen = new MultiSelectComboBox<>();
        private final BigDecimalField fromKp = new BigDecimalField();
        private final BigDecimalField toKp = new BigDecimalField();
        private final Button mark = new Button("Marcar como hecho", VaadinIcon.CHECK.create());
        private final Button clear = new Button("Desmarcar", VaadinIcon.ERASER.create());

        private Matrix(Marks.Kind of) {
            this.of = of;
            this.onRuns = of == Marks.Kind.WIRE_RUN;
            this.rows = new ArrayList<>(Marks.rowsOf(progress, of));
            this.activities = Marks.activitiesOf(progress, of);
            setPadding(false);
            Div legend = new Div(legend(Marks.Mark.PENDING, null, "Falta: tocala para marcarla"),
                    legend(Marks.Mark.MANUAL, VaadinIcon.HAND, "Puesta a mano: tocala para quitarla"),
                    legend(Marks.Mark.REPORT, VaadinIcon.NOTEBOOK, "De un parte: se cambia en su parte"),
                    legend(Marks.Mark.DRAFT, VaadinIcon.NOTEBOOK, "En un parte en borrador"));
            legend.setId("mark-legend");
            legend.addClassNames("mto-marks-toolbar", "mto-marks-samples");
            add(toolbar(), legend, table(), bar());
            paintSelection();
        }

        private static Component legend(Marks.Mark mark, VaadinIcon icon, String text) {
            Span sample = icon == null ? new Span() : new Span(icon.create());
            sample.addClassNames("mto-mark", "mto-mark-legend");
            sample.getElement().setAttribute("data-mark", mark.name());
            sample.getElement().setAttribute("aria-hidden", "true");
            Div entry = new Div(sample, new Span(text));
            entry.addClassName("mto-marks-legend");
            return entry;
        }

        private Component toolbar() {
            search.setLabel("Buscar " + of.one());
            search.setId("mark-search");
            search.setPlaceholder("Su codigo");
            search.setClearButtonVisible(true);
            search.setValueChangeMode(ValueChangeMode.LAZY);
            search.addValueChangeListener(change -> grid.getListDataView().refreshAll());
            for (ComboBox<Marks.Row> end : List.of(from, to)) {
                end.setItemLabelGenerator(Marks.Row::label);
                end.setItems(rows);
                end.setClearButtonVisible(true);
                end.setPlaceholder("Escribe su codigo");
                end.addValueChangeListener(change -> paintRange());
            }
            from.setLabel(of.from());
            from.setId("mark-from");
            to.setLabel(of.to());
            to.setId("mark-to");
            range.setId("mark-range");
            range.addClickListener(click -> {
                grid.asMultiSelect().select(Marks.between(rows, from.getValue(), to.getValue()));
                from.clear();
                to.clear();
            });
            paintRange();
            Div toolbar = new Div(search, from, to, range);
            toolbar.addClassName("mto-marks-toolbar");
            return toolbar;
        }

        private void paintRange() {
            int count = Marks.between(rows, from.getValue(), to.getValue()).size();
            range.setText(count == 0 ? "Elegir" : "Elegir " + count);
            range.setEnabled(count > 0);
        }

        private Component table() {
            grid.setId("mark-grid");
            grid.addThemeVariants(GridVariant.LUMO_COMPACT, GridVariant.LUMO_COLUMN_BORDERS);
            GridMultiSelectionModel<Marks.Row> selection = (GridMultiSelectionModel<Marks.Row>) grid.setSelectionMode(Grid.SelectionMode.MULTI);
            selection.setSelectionColumnFrozen(true);
            grid.addColumn(new ComponentRenderer<>(this::name)).setHeader(of.label()).setKey("name").setAutoWidth(true).setFlexGrow(0).setFrozen(true);
            for (TrackProgressDto.Activity activity : activities) {
                Span header = new Span(activity.name());
                header.addClassName("mto-marks-head");
                grid.addColumn(new ComponentRenderer<>(row -> cell(row, activity))).setHeader(header).setKey(activity.code())
                        .setWidth(onRuns ? "13rem" : "8.5rem").setFlexGrow(1);
            }
            grid.setItems(rows).setFilter(row -> TextMatching.contains(row.name(), search.getValue()));
            grid.setEmptyStateText("Nada con ese codigo en esta via.");
            if (rows.size() <= FEW_ROWS) {
                // Unos pocos cantones no necesitan una tabla alta y medio vacia.
                grid.setAllRowsVisible(true);
            } else {
                grid.setHeight("min(65vh, 44rem)");
            }
            grid.addSelectionListener(change -> paintSelection());
            return grid;
        }

        private Component name(Marks.Row row) {
            Span kp = new Span(row.kp());
            kp.addClassName("mto-line-details");
            Div name = new Div(new Span(row.name()), kp);
            name.addClassName("mto-line-text");
            return name;
        }

        private Component cell(Marks.Row row, TrackProgressDto.Activity activity) {
            return onRuns ? runCell(row, activity) : elementCell(row, activity);
        }

        private Component elementCell(Marks.Row row, TrackProgressDto.Activity activity) {
            TrackProgressDto.Cell cell = row.element().cells().get(activity.code());
            Marks.Mark state = Marks.markOf(cell);
            String what = activity.name() + " en " + row.name();
            return switch (state) {
                case NONE -> new Span();
                case PENDING -> touchable(row, activity, state, what + ": pendiente", "Tocala para marcarla como hecha", null);
                case MANUAL -> touchable(row, activity, state, what + ": puesta a mano", "Puesta a mano: tocala para quitarla", null);
                case REPORT, DRAFT -> {
                    Icon icon = VaadinIcon.NOTEBOOK.create();
                    if (cell.reportId() == null) {
                        // Hecha sin parte ni marca: no deberia haberla, pero no es de aqui.
                        yield new Span(icon);
                    }
                    RouterLink link = new RouterLink();
                    link.setRoute(DailyReportDetailView.class, new RouteParameters(DailyReportDetailView.REPORT_ID_PARAMETER, cell.reportId().toString()));
                    link.add(icon);
                    link.addClassName("mto-mark");
                    link.setId(cellId(row, activity));
                    link.getElement().setAttribute("data-mark", state.name());
                    link.getElement().setAttribute("title", cell.reportCode() + " (" + ProductionFormats.date(cell.reportDate()) + "): se cambia en su parte");
                    link.getElement().setAttribute("aria-label", what + ": " + (state == Marks.Mark.DRAFT ? "en un borrador" : "hecha") + ", parte " + cell.reportCode());
                    yield link;
                }
            };
        }

        /** La casilla de un canton: sus metros. Tocarla marca lo que le falta; si ya esta entero y algo se puso a mano, lo quita. */
        private Component runCell(Marks.Row row, TrackProgressDto.Activity activity) {
            Marks.RunCell cell = Marks.runCell(row.run(), activity.code());
            if (cell == null) {
                return new Span();
            }
            String text = ProductionFormats.doneOfTotal(cell.done(), cell.length(), activity.unit());
            String what = activity.name() + " en " + row.name() + ": " + text + ". ";
            Span detail = new Span(ProductionFormats.join(
                    cell.manual().signum() == 0 ? null : ProductionFormats.quantity(cell.manual(), activity.unit()) + " a mano",
                    cell.draft().signum() == 0 ? null : ProductionFormats.quantity(cell.draft(), activity.unit()) + " en borrador"));
            detail.addClassName("mto-line-details");
            Div lines = new Div(new Span(text), detail);
            lines.addClassName("mto-line-text");
            return switch (cell.mark()) {
                case PENDING -> touchable(row, activity, Marks.Mark.PENDING, what + "Marcar lo que falta",
                        "Tocala para marcar lo que falta: " + ProductionFormats.quantity(cell.missing(), activity.unit()), lines);
                case MANUAL -> touchable(row, activity, Marks.Mark.MANUAL, what + "Quitar lo puesto a mano", "Tocala para quitar lo puesto a mano", lines);
                default -> {
                    lines.addClassNames("mto-mark", "mto-mark-run");
                    lines.setId(cellId(row, activity));
                    lines.getElement().setAttribute("data-mark", cell.mark().name());
                    lines.getElement().setAttribute("title", "De partes diarios: se cambia en su parte");
                    yield lines;
                }
            };
        }

        private Component touchable(Marks.Row row, TrackProgressDto.Activity activity, Marks.Mark state, String label, String tooltip, Component lines) {
            NativeButton button = new NativeButton();
            button.addClassName("mto-mark");
            if (lines != null) {
                button.addClassName("mto-mark-run");
                button.add(lines);
            } else if (state == Marks.Mark.MANUAL) {
                button.add(VaadinIcon.HAND.create());
            }
            button.setId(cellId(row, activity));
            button.getElement().setAttribute("type", "button");
            button.getElement().setAttribute("data-mark", state.name());
            button.getElement().setAttribute("aria-label", label);
            button.getElement().setAttribute("title", tooltip);
            // Dos toques seguidos son uno: tras el primero la casilla es otra, y el segundo le llega a la que ya no esta.
            button.addClickListener(click -> {
                List<String> codes = List.of(activity.code());
                if (state == Marks.Mark.MANUAL) {
                    scope.clear(MarkOneByOnePanel.this, request(codes, List.of(row.id()), null, null), true);
                } else {
                    scope.mark(MarkOneByOnePanel.this, request(codes, List.of(row.id()), null, null), true);
                }
                afterWriting();
                refocus(cellId(row, activity));
            });
            return button;
        }

        /** La casilla se repinta entera: a quien la toco con el teclado se le devuelve el foco, para seguir desde donde estaba. */
        private static void refocus(String id) {
            UI.getCurrent().getPage().executeJs("""
                    setTimeout(() => {
                        const active = document.activeElement;
                        if (!active || active === document.body) {
                            document.getElementById($0)?.focus({preventScroll: true});
                        }
                    }, 60);
                    """, id);
        }

        private static String cellId(Marks.Row row, TrackProgressDto.Activity activity) {
            return "mark-" + activity.code() + "-" + row.id();
        }

        private MarkingRequest request(List<String> codes, List<UUID> ids, BigDecimal start, BigDecimal end) {
            Long trackId = track.getValue().id();
            return onRuns ? MarkingRequest.onWireRuns(scope.packageId(), trackId, codes, ids, start, end, scope.notes().get())
                    : MarkingRequest.onElements(scope.packageId(), trackId, codes, ids, scope.notes().get());
        }

        /** Pone lo recien leido en las filas que siguen estando; falso si han cambiado las filas o las columnas. */
        private boolean repaint() {
            List<Marks.Row> read = Marks.rowsOf(progress, of);
            if (!read.equals(rows) || !Marks.activitiesOf(progress, of).stream().map(TrackProgressDto.Activity::code).toList()
                    .equals(activities.stream().map(TrackProgressDto.Activity::code).toList())) {
                return false;
            }
            for (int index = 0; index < read.size(); index++) {
                Marks.Row before = rows.get(index);
                Marks.Row now = read.get(index);
                if (!Objects.equals(before.element(), now.element()) || !Objects.equals(before.run(), now.run())) {
                    rows.set(index, now);
                    grid.getListDataView().refreshItem(now);
                }
            }
            return true;
        }

        /** Varios de una vez: lo elegido en la tabla y las actividades; en los cantones, tambien un tramo entre dos KP. */
        private Component bar() {
            selected.setId("mark-selected");
            selected.getElement().setAttribute("role", "status");
            unselect.setId("mark-unselect");
            unselect.addThemeVariants(ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_SMALL);
            unselect.addClickListener(click -> grid.asMultiSelect().clear());

            List<TrackProgressDto.Activity> offered = Marks.bulkActivitiesOf(progress, of);
            chosen.setId("mark-activities-chosen");
            chosen.setPlaceholder("Que actividades");
            chosen.setAriaLabel("Actividades");
            chosen.setItemLabelGenerator(TrackProgressDto.Activity::name);
            chosen.setItems(offered);
            chosen.setValue(Set.copyOf(offered.stream().filter(activity -> activity.code().equals(pickedCode)).toList()));
            chosen.addValueChangeListener(change -> paintSelection());
            chosen.addClassName("mto-marks-activities");
            fromKp.setId("mark-from-kp");
            fromKp.setPlaceholder("Desde KP, en metros");
            fromKp.setAriaLabel("Desde KP");
            toKp.setId("mark-to-kp");
            toKp.setPlaceholder("Hasta KP");
            toKp.setAriaLabel("Hasta KP");
            for (BigDecimalField field : List.of(fromKp, toKp)) {
                field.setVisible(onRuns);
                field.setValueChangeMode(ValueChangeMode.LAZY);
                field.addValueChangeListener(change -> paintSelection());
            }
            mark.setId("mark-selection");
            mark.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
            mark.addClickListener(click -> {
                if (scope.mark(MarkOneByOnePanel.this, request(codes(), selectedIds(), fromKp.getValue(), toKp.getValue()), false)) {
                    grid.asMultiSelect().clear();
                }
                afterWriting();
            });
            clear.setId("mark-clear-selection");
            clear.addClickListener(click -> Screens.confirm("Desmarcar " + of.count(selectedIds().size()),
                    "Vuelve a quedar pendiente lo que se puso a mano en " + (codes().size() == 1 ? "1 actividad" : codes().size() + " actividades")
                            + " de lo elegido" + (onRuns ? ", cada canton entero" : "") + ". Lo de los partes diarios no se toca.",
                    "Desmarcar", () -> {
                        if (scope.clear(MarkOneByOnePanel.this, request(codes(), selectedIds(), null, null), false)) {
                            grid.asMultiSelect().clear();
                        }
                        afterWriting();
                    }));
            Div status = new Div(selected, unselect);
            status.addClassName("mto-marks-toolbar");
            Div fields = new Div(fromKp, toKp, chosen, mark, clear);
            fields.addClassName("mto-marks-toolbar");
            Div bar = new Div(status, fields);
            bar.setId("mark-bar");
            bar.addClassName("mto-marks-bar");
            if (onRuns) {
                Span hint = new Span("Sin KP, el canton entero. Con los dos, solo ese tramo, y no hace falta elegir ninguno.");
                hint.addClassName("mto-line-details");
                bar.add(hint);
            }
            return bar;
        }

        private List<String> codes() {
            return chosen.getValue().stream().map(TrackProgressDto.Activity::code).toList();
        }

        private List<UUID> selectedIds() {
            // En el orden de la via, no en el que se eligieron.
            Set<Marks.Row> picked = grid.getSelectedItems();
            return rows.stream().filter(picked::contains).map(Marks.Row::id).toList();
        }

        /** El tramo, como al registrar avance: los dos KP o ninguno, y distintos. Dice si vale. */
        private boolean checkStretch() {
            BigDecimal start = fromKp.getValue();
            BigDecimal end = toKp.getValue();
            boolean valid = Numbers.check(fromKp, Numbers.kp()) & Numbers.check(toKp, Numbers.kp());
            if (!valid) {
                return false;
            }
            if ((start == null) != (end == null)) {
                return invalid(start == null ? fromKp : toKp, "Con un KP va tambien el otro");
            }
            return start == null || start.compareTo(end) != 0 || invalid(toKp, "Tiene que ser otro KP");
        }

        private static boolean invalid(BigDecimalField field, String message) {
            field.setInvalid(true);
            field.setErrorMessage(message);
            return false;
        }

        private void paintSelection() {
            int count = grid.getSelectedItems().size();
            int most = onRuns ? MarkingRequest.MAX_WIRE_RUNS : MarkingRequest.MAX_ELEMENTS;
            boolean valid = !onRuns || checkStretch();
            boolean stretch = onRuns && valid && fromKp.getValue() != null;
            selected.setText(count > most ? of.count(count) + " en la seleccion, y como mucho son " + most + " de una vez: usa «Al 100 %»"
                    : count > 0 ? of.count(count) + " en la seleccion"
                    : stretch ? "De " + KpFormat.format(fromKp.getValue()) + " a " + KpFormat.format(toKp.getValue()) + ", en los cantones que caen ahi"
                    : "Para varios a la vez, elige " + of.many() + " en la tabla");
            unselect.setVisible(count > 0);
            boolean ready = valid && !chosen.getValue().isEmpty() && count <= most;
            mark.setEnabled(ready && (count > 0 || stretch));
            clear.setEnabled(ready && count > 0);
        }
    }
}
