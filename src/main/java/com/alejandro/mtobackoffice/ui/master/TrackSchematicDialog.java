package com.alejandro.mtobackoffice.ui.master;

import com.alejandro.mtobackoffice.client.dto.master.TrackSchematicDto;
import com.alejandro.mtobackoffice.client.dto.master.TrackSchematicDto.ProfileNode;
import com.vaadin.flow.component.Svg;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.FlexLayout;
import com.vaadin.flow.component.orderedlayout.Scroller;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;

import java.util.List;
import java.util.Locale;

/**
 * La ventana con el esquema de una via: la cabecera (via y paquete), un resumen con los recuentos y las estaciones,
 * y el dibujo en planta de {@link SchematicDrawing} en un {@code Scroller} en las dos direcciones, porque una via de
 * 600 perfiles mide 600 pasos. Ocupa casi toda la pantalla, tambien en un movil, y el dibujo se ve a su tamano
 * real, de la mitad al doble ({@link SchematicDrawing#ZOOMS}) o ajustado al ancho de la ventana, como en
 * mto-frontend.
 *
 * <p>Recibe la proyeccion que devolvio el servicio y no vuelve a pedir nada: lo que se ve es lo que llego en esa
 * llamada, y cambiar la escala solo vuelve a escribir el mismo dibujo. Una via sin perfiles lo dice en vez de
 * dibujar una linea vacia.</p>
 */
public class TrackSchematicDialog extends Dialog {

    public static final String SUMMARY_ID = "schematic-summary";
    public static final String EMPTY_ID = "schematic-empty";
    public static final String LEGEND_ID = "schematic-legend";
    public static final String DRAWING_ID = "schematic-drawing";
    public static final String FIT_ID = "schematic-fit";
    public static final String ZOOM_OUT_ID = "schematic-zoom-out";
    public static final String ZOOM_ID = "schematic-zoom";
    public static final String ZOOM_IN_ID = "schematic-zoom-in";
    public static final String ZOOM_RESET_ID = "schematic-zoom-reset";

    static final String LEGEND = "En planta, como el layout: la via en horizontal con sus dos carriles y el hilo de contacto en azul, en "
            + "zigzag segun el descentramiento de cada mensula (hacia el poste el negativo). Cada poste es un cuadrado debajo de la via "
            + "(el maestro no dice a que lado esta), con sus mensulas hasta el hilo y, hacia fuera, sus seccionadores (el interruptor "
            + "naranja) y su bloque: codigo, KP (km+m), tipo, mensulas, la altura del hilo y el descentramiento de cada una, "
            + "seccionamientos, estado y seccionadores. Entre dos postes, en azul, el vano. Un aislador de seccion en via es una doble "
            + "barra roja sobre la via; uno de conexion de vias, la rama que sale de la via en su aguja hacia la otra, con el aislador "
            + "en rojo cortandola; los dos con su rotulo arriba; el que no es de esta via por su KP ni por sus agujas va, mas tenue, "
            + "detras del ultimo poste. La banda rosa es el tramo de una estacion, con su nombre arriba. El detalle de cada elemento "
            + "sale al pasar por encima.";

    private final TrackSchematicDto schematic;
    private Svg drawing;
    private Button fit;
    private Button zoomOut;
    private Button zoomIn;
    private Button zoomReset;
    private Span zoomLabel;
    private double zoom = 1;

    public TrackSchematicDialog(TrackSchematicDto schematic) {
        this.schematic = schematic;
        setHeaderTitle(title(schematic));
        setWidth("min(96vw, 110rem)");
        setHeight("min(92vh, 48rem)");
        setResizable(true);
        setDraggable(true);

        Span summary = new Span(summary(schematic));
        summary.setId(SUMMARY_ID);
        VerticalLayout content = new VerticalLayout(summary);
        content.setPadding(false);
        content.setSizeFull();

        if (schematic.profiles().isEmpty()) {
            Span empty = new Span("Esta via no tiene perfiles: no hay nada que dibujar.");
            empty.setId(EMPTY_ID);
            content.add(empty);
        } else {
            drawing = new Svg();
            drawing.setId(DRAWING_ID);
            Scroller scroller = new Scroller(drawing, Scroller.ScrollDirection.BOTH);
            scroller.setSizeFull();
            Span legend = new Span(LEGEND);
            legend.setId(LEGEND_ID);
            legend.getStyle().set("font-size", "var(--lumo-font-size-s)").set("color", "var(--lumo-secondary-text-color)");
            content.add(zoomBar(), scroller, legend);
            content.expand(scroller);
            zoomTo(1);
        }
        add(content);
        getFooter().add(new Button("Cerrar", click -> close()));
    }

    /** Las escalas: ajustada al ancho, mas pequeña, mas grande o a su tamano real. Se parte en linea si no cabe. */
    private FlexLayout zoomBar() {
        fit = new Button("Ajustar al ancho", click -> zoomTo(SchematicDrawing.FIT));
        fit.setId(FIT_ID);
        zoomOut = new Button("−", click -> step(-1));
        zoomOut.setId(ZOOM_OUT_ID);
        zoomOut.setAriaLabel("Alejar");
        zoomLabel = new Span();
        zoomLabel.setId(ZOOM_ID);
        zoomLabel.getStyle().set("min-width", "4.5rem").set("text-align", "center");
        zoomIn = new Button("+", click -> step(1));
        zoomIn.setId(ZOOM_IN_ID);
        zoomIn.setAriaLabel("Acercar");
        zoomReset = new Button("Tamano real", click -> zoomTo(1));
        zoomReset.setId(ZOOM_RESET_ID);
        for (Button button : List.of(fit, zoomOut, zoomIn, zoomReset)) {
            button.addThemeVariants(ButtonVariant.LUMO_SMALL);
        }
        FlexLayout bar = new FlexLayout(fit, zoomOut, zoomLabel, zoomIn, zoomReset);
        bar.setFlexWrap(FlexLayout.FlexWrap.WRAP);
        bar.setAlignItems(FlexComponent.Alignment.CENTER);
        bar.getStyle().set("gap", "var(--lumo-space-s)");
        bar.getElement().setAttribute("role", "toolbar");
        bar.getElement().setAttribute("aria-label", "Escala del esquema");
        return bar;
    }

    private void step(int direction) {
        List<Double> zooms = SchematicDrawing.ZOOMS;
        int index = zoom == SchematicDrawing.FIT ? zooms.indexOf(1.0) : zooms.indexOf(zoom);
        zoomTo(zooms.get(Math.min(zooms.size() - 1, Math.max(0, index + direction))));
    }

    /** Vuelve a escribir el mismo dibujo a otra escala, o ajustado al ancho ({@link SchematicDrawing#FIT}). */
    void zoomTo(double value) {
        zoom = value;
        boolean fitted = value == SchematicDrawing.FIT;
        drawing.setSvg(SchematicDrawing.svg(schematic, value));
        drawing.getStyle().set("width", fitted ? "100%" : "max-content");
        int index = SchematicDrawing.ZOOMS.indexOf(value);
        zoomLabel.setText(fitted ? "Ajustado" : String.format(Locale.ROOT, "%d %%", Math.round(value * 100)));
        fit.removeThemeVariants(ButtonVariant.LUMO_PRIMARY);
        if (fitted) {
            fit.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        }
        zoomOut.setEnabled(index != 0);
        zoomIn.setEnabled(index != SchematicDrawing.ZOOMS.size() - 1);
        zoomReset.setEnabled(value != 1);
    }

    static String title(TrackSchematicDto schematic) {
        String name = schematic.trackName() == null ? "#" + schematic.trackId() : schematic.trackName();
        return "Esquema · " + name
                + (schematic.executionPackageName() == null ? "" : " (" + schematic.executionPackageName() + ")");
    }

    /**
     * Los recuentos y las estaciones: las que el servicio situa (con su nombre completo), o las de la via si no situa
     * ninguna. Se cuentan los seccionadores, no los postes que llevan alguno: un poste puede llevar varios.
     */
    static String summary(TrackSchematicDto schematic) {
        List<ProfileNode> profiles = schematic.profiles();
        long cantilevers = profiles.stream().mapToLong(profile -> profile.cantilevers().size()).sum();
        long disconnectors = profiles.stream().mapToLong(profile -> profile.disconnectors().size()).sum();
        List<String> names = schematic.stationZones().isEmpty()
                ? schematic.stations()
                : schematic.stationZones().stream()
                .map(zone -> zone.fullName() == null ? zone.name() : zone.name() + " (" + zone.fullName() + ")").toList();
        String stations = names.isEmpty() ? "sin estaciones" : "Estaciones: " + String.join(", ", names);
        return count(profiles.size(), "perfil", "perfiles")
                + " · " + count(cantilevers, "mensula", "mensulas")
                + " · " + count(disconnectors, "seccionador", "seccionadores")
                + " · " + count(schematic.sectionInsulators().size(), "aislador", "aisladores")
                + " · " + stations
                + (Boolean.FALSE.equals(schematic.enabled()) ? " · via inactiva" : "");
    }

    private static String count(long n, String singular, String plural) {
        return n + " " + (n == 1 ? singular : plural);
    }
}
