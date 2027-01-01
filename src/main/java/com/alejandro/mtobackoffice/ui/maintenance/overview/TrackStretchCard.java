package com.alejandro.mtobackoffice.ui.maintenance.overview;

import com.alejandro.mtobackoffice.client.dto.maintenance.overview.CheckState;
import com.alejandro.mtobackoffice.client.dto.maintenance.overview.MaintenanceMapDto.Equipment;
import com.alejandro.mtobackoffice.client.dto.maintenance.overview.MaintenanceMapDto.Track;
import com.alejandro.mtobackoffice.client.dto.master.TrackSchematicDto;
import com.alejandro.mtobackoffice.ui.dashboard.DashboardTexts;
import com.alejandro.mtobackoffice.ui.dashboard.chart.ChartCard;
import com.alejandro.mtobackoffice.ui.dashboard.chart.ChartLegend;
import com.alejandro.mtobackoffice.ui.dashboard.chart.ChartLegend.Shape;
import com.alejandro.mtobackoffice.ui.dashboard.chart.Series;
import com.alejandro.mtobackoffice.ui.master.SchematicDrawing;
import com.alejandro.mtobackoffice.ui.master.SchematicOverlay;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.Svg;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.dom.DomListenerRegistration;

import java.util.List;
import java.util.UUID;
import java.util.function.DoubleConsumer;

/**
 * Un trozo de una via dibujado como en su esquema: sus postes con sus mensulas hasta el hilo, sus seccionadores, sus
 * aisladores y sus estaciones, cada cosa del color de su estado y con sus defectos encima ({@link StretchOverlay}). Debajo, lo
 * que se sabe de lo que se pulse.
 */
class TrackStretchCard extends ChartCard {

    /** Algo que se puede pulsar; con el teclado, solo las marcas, que son botones. */
    private static final String IS_PICK = SchematicOverlay.PICKED + " !== ''";
    private static final String IS_PRESS = "(event.key === 'Enter' || event.key === ' ') && " + IS_PICK;
    private static final Series RESOLVED = new Series("Resuelto", "#5f6f67");

    private final Track track;
    private final TrackSchematicDto schematic;
    private final DoubleConsumer onMove;
    private final Button previous = new Button(VaadinIcon.CHEVRON_LEFT.create(), click -> moveBy(-Stretch.STEP));
    private final Button next = new Button(VaadinIcon.CHEVRON_RIGHT.create(), click -> moveBy(Stretch.STEP));
    private final Button zoomOut = new Button("−", click -> zoomBy(-1));
    private final Button zoomIn = new Button("+", click -> zoomBy(1));
    private final Span zoomLabel = new Span();
    private final Svg drawing = new Svg();
    private final Div scroller = new Div(drawing);
    private final Div details = new Div();

    private Stretch stretch = new Stretch(0, 0);
    private double position;
    private UUID selected;
    private double zoom = 1;

    /**
     * @param schematic el de mto-configuration; nulo si no se ha podido leer: entonces el dibujo es mas sencillo
     * @param onMove    se quiere ver otro sitio de la via
     */
    TrackStretchCard(Track track, TrackSchematicDto schematic, DoubleConsumer onMove) {
        super(OverviewTexts.trackOfPackage(track), null, Width.FULL);
        this.track = track;
        this.schematic = schematic;
        this.onMove = onMove;
        setId("map-stretch");
        withActions(toolbar());
        add(legend());
        if (track.poles().isEmpty()) {
            setHint("Esta via no tiene postes");
        } else {
            drawing.setId("map-stretch-drawing");
            listen("click", IS_PICK, false);
            listen("keydown", IS_PRESS, true).preventDefault();
            scroller.addClassName("mto-ov-stretch");
            add(scroller);
        }
        List<Equipment> unplaced = TrackAssets.unplaced(track);
        if (!unplaced.isEmpty()) {
            add(unplaced(unplaced));
        }
        add(details);
    }

    private DomListenerRegistration listen(String event, String filter, boolean withKeyboard) {
        return drawing.getElement()
                .addEventListener(event, fired -> pick(UUID.fromString(fired.getEventData().get(SchematicOverlay.PICKED).asString()), withKeyboard))
                .addEventData(SchematicOverlay.PICKED).setFilter(filter);
    }

    /** Dibuja un sitio de la via, con algo elegido o sin nada. */
    void show(double newPosition, UUID newSelected) {
        position = newPosition;
        selected = newSelected;
        stretch = Stretch.around(position, track.poles().size());
        if (!track.poles().isEmpty()) {
            setHint("Postes " + (stretch.from() + 1) + " a " + stretch.to() + " de " + track.poles().size() + " · KP "
                    + OverviewTexts.kp(track.poles().get(stretch.from()).kp()) + " a " + OverviewTexts.kp(track.poles().get(stretch.to() - 1).kp()));
            draw();
            centre();
        }
        previous.setEnabled(stretch.from() > 0);
        next.setEnabled(stretch.to() < track.poles().size());
        describe();
    }

    Stretch stretch() {
        return stretch;
    }

    private void draw() {
        drawing.setSvg(SchematicDrawing.svg(StretchSchematic.of(track, schematic, stretch), zoom, new StretchOverlay(track, stretch, selected)));
        int index = SchematicDrawing.ZOOMS.indexOf(zoom);
        zoomLabel.setText(Math.round(zoom * 100) + " %");
        zoomOut.setEnabled(index > 0);
        zoomIn.setEnabled(index < SchematicDrawing.ZOOMS.size() - 1);
    }

    /** Si el dibujo no cabe, se abre por lo que se mira. */
    private void centre() {
        scroller.getElement().executeJs("requestAnimationFrame(() => { this.scrollLeft = $0 * this.scrollWidth - this.clientWidth / 2 })",
                stretch.fractionOf(position));
    }

    private void describe() {
        details.removeAll();
        details.add(selected == null ? hint() : TrackAssets.details(track, selected).<Component>map(AssetDetails::new).orElseGet(TrackStretchCard::hint));
    }

    private static Component hint() {
        Paragraph hint = new Paragraph("Pulsa un poste, un seccionador, un aislador o una marca para ver lo suyo.");
        hint.addClassName("mto-ov-hint");
        return hint;
    }

    private void pick(UUID assetId, boolean withKeyboard) {
        select(assetId);
        if (withKeyboard) {
            // El dibujo se ha vuelto a escribir: el foco vuelve a la misma marca.
            drawing.getElement().executeJs("this.querySelector(`[role=button][" + SchematicOverlay.PICK_ATTRIBUTE + "=\"${$0}\"]`)?.focus()", assetId.toString());
        }
    }

    private void select(UUID assetId) {
        selected = assetId;
        if (!track.poles().isEmpty()) {
            draw();
        }
        describe();
    }

    private void moveBy(int poles) {
        onMove.accept(stretch.middle() + poles);
    }

    private void zoomBy(int steps) {
        zoom = SchematicDrawing.ZOOMS.get(SchematicDrawing.ZOOMS.indexOf(zoom) + steps);
        draw();
        centre();
    }

    UUID selected() {
        return selected;
    }

    private Component toolbar() {
        previous.setId("map-stretch-previous");
        previous.setAriaLabel("Tramo anterior");
        next.setId("map-stretch-next");
        next.setAriaLabel("Tramo siguiente");
        zoomOut.setId("map-stretch-zoom-out");
        zoomOut.setAriaLabel("Alejar");
        zoomIn.setId("map-stretch-zoom-in");
        zoomIn.setAriaLabel("Acercar");
        zoomLabel.setId("map-stretch-zoom");
        zoomLabel.addClassName("mto-ov-zoom");
        for (Button button : List.of(previous, next, zoomOut, zoomIn)) {
            button.addThemeVariants(ButtonVariant.LUMO_SMALL);
        }
        Div toolbar = new Div(previous, next, zoomOut, zoomLabel, zoomIn);
        toolbar.addClassName("mto-ov-actions");
        toolbar.getElement().setAttribute("role", "toolbar");
        toolbar.getElement().setAttribute("aria-label", "Moverse por la via");
        return toolbar;
    }

    private static ChartLegend legend() {
        ChartLegend legend = new ChartLegend();
        CheckState.selectable().forEach(state -> legend.add(OverviewSeries.of(state), Shape.SQUARE));
        MapFilters.SEVERITIES.forEach(severity -> legend.add(OverviewSeries.of(severity), Shape.DOT));
        return legend.add(RESOLVED, Shape.RING);
    }

    private Component unplaced(List<Equipment> items) {
        Span text = new Span(DashboardTexts.count(items.size(), "equipo de esta via no se sabe", "equipos de esta via no se sabe") + " donde va:");
        text.addClassName("mto-ov-hint");
        Div list = new Div(text);
        list.addClassName("mto-ov-actions");
        for (Equipment item : items) {
            Button button = new Button(item.name(), click -> select(item.id()));
            button.addThemeVariants(ButtonVariant.LUMO_SMALL);
            list.add(button);
        }
        return list;
    }
}
