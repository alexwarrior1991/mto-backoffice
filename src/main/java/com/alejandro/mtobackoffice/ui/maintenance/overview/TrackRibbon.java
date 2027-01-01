package com.alejandro.mtobackoffice.ui.maintenance.overview;

import com.alejandro.mtobackoffice.client.dto.maintenance.overview.CheckState;
import com.alejandro.mtobackoffice.client.dto.maintenance.overview.MaintenanceMapDto.Pole;
import com.alejandro.mtobackoffice.client.dto.maintenance.overview.MaintenanceMapDto.Track;
import com.alejandro.mtobackoffice.ui.dashboard.DashboardTexts;
import com.vaadin.flow.component.Svg;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.NativeButton;
import com.vaadin.flow.component.html.Span;
import org.springframework.web.util.HtmlUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Una via de un vistazo: un trozo por poste con el color de su estado y, encima, sus defectos. Lo que no casa con lo que se
 * busca se atenua, y una ventana dice que trozo se dibuja abajo. Se pulsa donde se quiera mirar; su nombre lleva a lo primero
 * que merece mirarse.
 */
class TrackRibbon extends Div {

    private static final int BAR_TOP = 18;
    private static final int BAR_HEIGHT = 14;
    private static final int WINDOW_MARGIN = 3;
    private static final int PIN_Y = 8;
    /** Donde se ha pulsado, como parte del ancho de la cinta. */
    private static final String CLICKED_AT = "(event.clientX - element.getBoundingClientRect().left) / element.clientWidth";

    /** Se quiere ver una via por un sitio. */
    @FunctionalInterface
    interface PickListener {

        /** @param position nula si no se dice cual */
        void pick(Track track, Double position);
    }

    /** Los postes seguidos que se pintan igual, para que una via de 600 no sean 600 rectangulos. */
    record Run(int from, int count, CheckState state, boolean matches) {

        static List<Run> of(List<Pole> poles) {
            List<Run> runs = new ArrayList<>();
            for (int index = 0; index < poles.size(); index++) {
                Pole pole = poles.get(index);
                Run last = runs.isEmpty() ? null : runs.getLast();
                if (last != null && last.state == pole.state() && last.matches == pole.matches()) {
                    runs.set(runs.size() - 1, new Run(last.from, last.count + 1, last.state, last.matches));
                } else {
                    runs.add(new Run(index, 1, pole.state(), pole.matches()));
                }
            }
            return List.copyOf(runs);
        }
    }

    private final Track track;
    private final String name;
    private final Svg bar = new Svg();

    TrackRibbon(Track track, PickListener onPick) {
        this.track = track;
        this.name = OverviewTexts.trackOfPackage(track);
        addClassName("mto-ov-ribbon");
        getElement().setAttribute("role", "listitem");
        NativeButton title = new NativeButton(name, click -> onPick.pick(track, null));
        title.addClassName("mto-ov-ribbon-name");
        title.getElement().setAttribute("type", "button");
        title.getElement().setAttribute("title", name);
        title.setAriaLabel("Ver " + name);
        bar.addClassName("mto-ov-ribbon-bar");
        bar.getElement().addEventListener("click", click -> onPick.pick(track, (double) poleAt(click.getEventData().path(CLICKED_AT).asDouble(0))))
                .addEventData(CLICKED_AT);
        Span note = new Span(DashboardTexts.percent(track.ratio()) + " · " + DashboardTexts.count(track.figures().openDefects(), "abierto", "abiertos"));
        note.addClassName("mto-ov-ribbon-note");
        add(title, bar, note);
        showWindow(null);
    }

    Track track() {
        return track;
    }

    /** Marca el trozo que se dibuja abajo; nulo si es de otra via. */
    final void showWindow(Stretch stretch) {
        getElement().setAttribute("data-selected", stretch != null);
        bar.setSvg(svg(stretch));
    }

    /** El poste que hay bajo un punto de la cinta. */
    private int poleAt(double fraction) {
        return Math.clamp((int) Math.floor(fraction * track.poles().size()), 0, Math.max(0, track.poles().size() - 1));
    }

    private String svg(Stretch stretch) {
        StringBuilder svg = new StringBuilder("<svg role=\"img\" aria-label=\"").append(esc(name + ": " + DashboardTexts.percent(track.ratio()) + " revisado, "
                + DashboardTexts.count(track.figures().openDefects(), "defecto abierto", "defectos abiertos"))).append("\">");
        for (Run run : Run.of(track.poles())) {
            svg.append("<rect data-run=\"").append(run.state().name()).append('"').append(span(run.from(), run.count())).append(" y=\"").append(BAR_TOP)
                    .append("\" height=\"").append(BAR_HEIGHT).append("\" fill=\"").append(OverviewColors.of(run.state())).append('"')
                    .append(run.matches() ? "" : " opacity=\"0.3\"").append("><title>").append(run.state().label()).append(": ").append(run.count())
                    .append("</title></rect>");
        }
        if (stretch != null) {
            svg.append("<rect data-kind=\"window\"").append(span(stretch.from(), stretch.to() - stretch.from())).append(" y=\"").append(BAR_TOP - WINDOW_MARGIN)
                    .append("\" height=\"").append(BAR_HEIGHT + 2 * WINDOW_MARGIN).append("\" rx=\"4\" fill=\"none\" stroke=\"#0a5531\" stroke-width=\"2\"/>");
        }
        for (DefectPin pin : DefectPin.of(track)) {
            // El poste i ocupa de i a i + 1, y lo suyo va en su centro.
            svg.append("<circle data-kind=\"pin\" cx=\"").append(percent(Math.clamp(pin.position() + 0.5, 0, track.poles().size()))).append("\" cy=\"")
                    .append(PIN_Y).append("\" r=\"4.5\" fill=\"").append(pin.open() ? pin.color() : "#fff").append("\" stroke=\"").append(pin.color())
                    .append("\" stroke-width=\"1.8\"").append(pin.matches() ? "" : " opacity=\"0.25\"").append("><title>").append(esc(pin.label()))
                    .append("</title></circle>");
        }
        return svg.append("</svg>").toString();
    }

    private String span(int from, int count) {
        return " x=\"" + percent(from) + "\" width=\"" + percent(count) + "\"";
    }

    private String percent(double poles) {
        return track.poles().isEmpty() ? "0%" : String.format(Locale.ROOT, "%.3f%%", 100 * poles / track.poles().size());
    }

    private static String esc(String text) {
        return HtmlUtils.htmlEscape(text, "UTF-8");
    }
}
