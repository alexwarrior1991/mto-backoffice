package com.alejandro.mtobackoffice.ui.master;

import com.alejandro.mtobackoffice.client.configuration.ProfileClient;
import com.alejandro.mtobackoffice.client.dto.master.CantileverDto;
import com.alejandro.mtobackoffice.client.dto.master.DisconnectorDto;
import com.alejandro.mtobackoffice.client.dto.master.KpFormat;
import com.alejandro.mtobackoffice.client.dto.master.LovRef;
import com.alejandro.mtobackoffice.client.dto.master.ProfileDto;
import com.alejandro.mtobackoffice.client.dto.master.ProfileSheetDto;
import com.alejandro.mtobackoffice.client.dto.master.ProfileSheetDto.Neighbour;
import com.alejandro.mtobackoffice.client.dto.master.SteadyArmDto;
import com.alejandro.mtobackoffice.client.error.BackofficeApiException;
import com.alejandro.mtobackoffice.client.error.NotFoundApiException;
import com.alejandro.mtobackoffice.ui.support.UiErrors;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.Key;
import com.vaadin.flow.component.Shortcuts;
import com.vaadin.flow.component.Svg;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H4;
import com.vaadin.flow.component.html.NativeTable;
import com.vaadin.flow.component.html.NativeTableCell;
import com.vaadin.flow.component.html.NativeTableHeaderCell;
import com.vaadin.flow.component.html.NativeTableRow;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.FlexLayout;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;

import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * La ficha de un perfil ({@code GET /profiles/{id}/sheet}): su seccion dibujada a escala con sus cotas
 * ({@link ProfileDrawing}), sus datos, sus medidas y sus mensulas, en las unidades del maestro (README_API.md §4 bis de
 * mto-configuration). Lo que no viene se dice con una raya. Como {@code ProfileSheetModal} de mto-frontend.
 *
 * <p>Las flechas (y ← y → del teclado) pasan al perfil anterior o al siguiente de su via, en el orden fisico: cada paso
 * pide la ficha de ese perfil y, si no llega, se avisa y se sigue viendo la de antes. En el primero no hay anterior, y en
 * el ultimo, siguiente. Ocupa casi toda la pantalla; en una estrecha el dibujo va encima de los datos (las dos columnas
 * se parten en linea) y, si no cabe, se desplaza en horizontal.</p>
 */
public class ProfileSheetDialog extends Dialog {

    public static final String WHERE_ID = "profile-sheet-where";
    public static final String PREVIOUS_ID = "profile-sheet-previous";
    public static final String NEXT_ID = "profile-sheet-next";
    public static final String POSITION_ID = "profile-sheet-position";
    public static final String DRAWING_ID = "profile-sheet-drawing";
    public static final String LEGEND_ID = "profile-sheet-legend";
    public static final String FACTS_ID = "profile-sheet-facts";
    public static final String MEASURES_ID = "profile-sheet-measures";
    public static final String CANTILEVERS_ID = "profile-sheet-cantilevers";
    public static final String NO_CANTILEVERS_ID = "profile-sheet-no-cantilevers";
    public static final String FAILURE_ID = "profile-sheet-failure";

    static final String TITLE = "Ficha del perfil";
    static final String NONE = "—";
    static final String MISSING = "Ese perfil ya no existe.";
    static final String UNREADABLE = "No se ha podido leer la ficha del perfil.";
    static final List<String> CANTILEVER_HEADERS = List.of("No", "Tipo", "Altura hilo", "Altura sistema", "Elevacion", "Viento",
            "Descentr.", "Angulo", "Brazo");

    /** Una fila de una tabla de datos: su etiqueta y su valor. */
    public record Fact(String label, String value) {
    }

    private final ProfileClient client;
    private final ReferenceCatalog catalog;
    private final VerticalLayout content = new VerticalLayout();
    private ProfileSheetDto sheet;

    public ProfileSheetDialog(ProfileClient client, ReferenceCatalog catalog, Long profileId) {
        this.client = client;
        this.catalog = catalog;
        setHeaderTitle(TITLE);
        setWidth("min(96vw, 80rem)");
        setMaxHeight("94vh");
        setResizable(true);
        setDraggable(true);
        content.setPadding(false);
        add(content);
        getFooter().add(new Button("Cerrar", click -> close()));
        Shortcuts.addShortcutListener(this, () -> go(sheet == null ? null : sheet.previous()), Key.ARROW_LEFT).listenOn(this);
        Shortcuts.addShortcutListener(this, () -> go(sheet == null ? null : sheet.next()), Key.ARROW_RIGHT).listenOn(this);
        load(profileId);
    }

    /** El perfil que se ve, o {@code null} si la ficha no se pudo leer. */
    public ProfileSheetDto sheet() {
        return sheet;
    }

    /** Pasa a un vecino; sin vecino (el primero o el ultimo de la via), nada. */
    void go(Neighbour neighbour) {
        if (neighbour != null) {
            load(neighbour.id());
        }
    }

    /**
     * Pide la ficha de un perfil y la pinta. Si no llega se avisa (un 404 es que ese perfil ya no existe) y se sigue
     * viendo la de antes; si no habia ninguna, la ventana lo dice.
     */
    private void load(Long profileId) {
        try {
            show(client.sheet(profileId));
        } catch (NotFoundApiException missing) {
            UiErrors.show(missing, MISSING);
            failed();
        } catch (BackofficeApiException failure) {
            UiErrors.show(failure);
            failed();
        }
    }

    private void failed() {
        if (sheet == null) {
            content.removeAll();
            Span failure = new Span(UNREADABLE);
            failure.setId(FAILURE_ID);
            content.add(failure);
        }
    }

    private void show(ProfileSheetDto read) {
        this.sheet = read;
        ProfileDto profile = read.profile();
        setHeaderTitle(title(profile));
        content.removeAll();

        Span where = new Span(where(read, catalog));
        where.setId(WHERE_ID);
        HorizontalLayout toolbar = new HorizontalLayout(neighbourButton(PREVIOUS_ID, read.previous(), true), position(read),
                neighbourButton(NEXT_ID, read.next(), false));
        toolbar.setAlignItems(FlexComponent.Alignment.CENTER);
        toolbar.setSpacing(true);
        toolbar.getElement().setAttribute("role", "toolbar");
        toolbar.getElement().setAttribute("aria-label", "Perfiles de la via");
        FlexLayout header = new FlexLayout(where, toolbar);
        header.setWidthFull();
        header.setFlexWrap(FlexLayout.FlexWrap.WRAP);
        header.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);
        header.setAlignItems(FlexComponent.Alignment.CENTER);
        header.getStyle().set("gap", "var(--lumo-space-s)");

        Svg drawing = new Svg(ProfileDrawing.svg(profile));
        drawing.setId(DRAWING_ID);
        drawing.getStyle().set("background", "#fff");
        Div frame = new Div(drawing);
        frame.getStyle().set("overflow", "auto").set("border", "1px solid var(--lumo-contrast-20pct)")
                .set("border-radius", "var(--lumo-border-radius-m)").set("padding", "var(--lumo-space-xs)").set("background", "#fff");
        Span legend = new Span(ProfileDrawing.legend(profile));
        legend.setId(LEGEND_ID);
        legend.getStyle().set("font-size", "var(--lumo-font-size-xs)").set("color", "var(--lumo-secondary-text-color)");
        Div left = column(frame, legend);

        Div right = column(new H4("Datos del perfil"), table(FACTS_ID, "Datos del perfil", facts(profile, catalog)),
                new H4("Medidas"), table(MEASURES_ID, "Medidas", measures(profile)), new H4("Mensulas"), cantilevers(profile));

        FlexLayout body = new FlexLayout(left, right);
        body.setWidthFull();
        body.setFlexWrap(FlexLayout.FlexWrap.WRAP);
        body.getStyle().set("gap", "var(--lumo-space-l)");
        content.add(header, body);
    }

    /** Una de las dos columnas: crecen por igual y, si no caben las dos de 26rem, se parten en linea. */
    private static Div column(Component... children) {
        Div column = new Div(children);
        column.getStyle().set("flex", "1 1 26rem").set("min-width", "0").set("display", "flex").set("flex-direction", "column")
                .set("gap", "var(--lumo-space-xs)");
        return column;
    }

    private Button neighbourButton(String id, Neighbour neighbour, boolean previous) {
        String label = previous ? "Perfil anterior" : "Perfil siguiente";
        Button button = new Button((previous ? VaadinIcon.ANGLE_LEFT : VaadinIcon.ANGLE_RIGHT).create(), click -> go(neighbour));
        button.setId(id);
        button.addThemeVariants(ButtonVariant.LUMO_CONTRAST);
        button.setEnabled(neighbour != null);
        button.setAriaLabel(neighbour == null ? label : label + ": " + neighbour.label());
        button.setTooltipText(neighbour == null ? (previous ? "Es el primero de la via" : "Es el ultimo de la via")
                : label + ": " + neighbour.label());
        return button;
    }

    private static Span position(ProfileSheetDto read) {
        Span position = new Span(read.position() + " / " + read.count());
        position.setId(POSITION_ID);
        position.getStyle().set("min-width", "5rem").set("text-align", "center");
        position.getElement().setAttribute("aria-live", "polite");
        return position;
    }

    private static NativeTable table(String id, String name, List<Fact> facts) {
        NativeTable table = new NativeTable();
        table.setId(id);
        table.getElement().setAttribute("aria-label", name);
        table.getStyle().set("width", "100%").set("border-collapse", "collapse").set("font-size", "var(--lumo-font-size-s)");
        for (int i = 0; i < facts.size(); i++) {
            Fact fact = facts.get(i);
            NativeTableRow row = table.getBody().addRow();
            if (i % 2 == 0) {
                row.getStyle().set("background", "var(--lumo-contrast-5pct)");
            }
            NativeTableHeaderCell header = row.addHeaderCell();
            header.setText(fact.label());
            header.getElement().setAttribute("scope", "row");
            header.getStyle().set("width", "45%").set("text-align", "left").set("font-weight", "500").set("padding", "4px 8px");
            NativeTableCell cell = row.addDataCell();
            cell.setText(fact.value());
            cell.getStyle().set("padding", "4px 8px");
        }
        return table;
    }

    /** Una tabla con una fila por mensula, con su numero en su color; se desplaza en horizontal si no cabe. */
    private static Component cantilevers(ProfileDto profile) {
        List<List<String>> rows = cantileverRows(profile);
        if (rows.isEmpty()) {
            Span none = new Span("Este perfil no tiene mensulas.");
            none.setId(NO_CANTILEVERS_ID);
            return none;
        }
        NativeTable table = new NativeTable();
        table.setId(CANTILEVERS_ID);
        table.getElement().setAttribute("aria-label", "Mensulas");
        table.getStyle().set("min-width", "40rem").set("width", "100%").set("border-collapse", "collapse")
                .set("font-size", "var(--lumo-font-size-s)");
        NativeTableRow head = new NativeTableRow();
        for (String text : CANTILEVER_HEADERS) {
            NativeTableHeaderCell header = head.addHeaderCell();
            header.setText(text);
            header.getStyle().set("text-align", "left").set("padding", "4px 8px").set("border-bottom", "1px solid var(--lumo-contrast-20pct)");
        }
        table.getHead().addRows(head);
        for (int i = 0; i < rows.size(); i++) {
            NativeTableRow row = table.getBody().addRow();
            List<String> values = rows.get(i);
            for (int c = 0; c < values.size(); c++) {
                NativeTableCell cell = row.addDataCell();
                cell.getStyle().set("padding", "4px 8px").set("border-bottom", "1px solid var(--lumo-contrast-10pct)");
                if (c == 0) {
                    Span badge = new Span(values.getFirst());
                    badge.getStyle().set("display", "inline-block").set("min-width", "1.5em").set("text-align", "center")
                            .set("border-radius", "999px").set("color", "#fff").set("font-weight", "700")
                            .set("background", ProfileDrawing.ARM_COLORS.get(i % ProfileDrawing.ARM_COLORS.size()));
                    cell.add(badge);
                } else {
                    cell.setText(values.get(c));
                }
            }
        }
        Div scroller = new Div(table);
        scroller.getStyle().set("overflow-x", "auto");
        return scroller;
    }

    /** «Perfil 17-1.20 · KP 17+525». */
    public static String title(ProfileDto profile) {
        String name = profile.getProfileId() == null ? "#" + profile.getId() : profile.getProfileId();
        String kp = KpFormat.format(profile.getKp());
        return kp.isEmpty() ? "Perfil " + name : "Perfil " + name + " · KP " + kp;
    }

    /** «Via VIA 1 (EP4) · Perfil 2 de 3 de la via». */
    public static String where(ProfileSheetDto read, ReferenceCatalog catalog) {
        String position = "Perfil " + read.position() + " de " + read.count() + " de la via";
        Long trackId = read.profile().getTrackId();
        return trackId == null ? position : "Via " + catalog.trackName(trackId) + " · " + position;
    }

    /** Una entrada de catalogo: su codigo y, si dice algo mas, su descripcion; sin ella, la raya. */
    public static String entry(LovRef ref) {
        if (ref == null || ref.code() == null) {
            return NONE;
        }
        return ref.description() != null && !ref.description().isBlank() && !ref.description().equals(ref.code())
                ? ref.code() + " · " + ref.description() : ref.code();
    }

    /** Varias entradas de catalogo, por codigo, «A/S, MP»; ninguna, la raya. */
    public static String entries(List<LovRef> refs) {
        String codes = codes(refs);
        return codes.isEmpty() ? NONE : codes;
    }

    /** Los codigos de varias entradas de catalogo; ninguna, la cadena vacia. */
    public static String codes(List<LovRef> refs) {
        return refs == null ? "" : refs.stream().filter(Objects::nonNull).map(LovRef::code).filter(Objects::nonNull)
                .collect(Collectors.joining(", "));
    }

    /** Una medida con su unidad, sin ceros de mas; sin valor, la raya. */
    public static String measure(Object value, String unit) {
        String text = ProfileDrawing.quantity(value);
        return text.isEmpty() ? NONE : text + " " + unit;
    }

    /** Los datos del perfil, en el orden de su editor. */
    public static List<Fact> facts(ProfileDto profile, ReferenceCatalog catalog) {
        String kp = KpFormat.format(profile.getKp());
        List<String> disconnectors = profile.disconnectorsOnThePole().stream().filter(Objects::nonNull).map(DisconnectorDto::getName)
                .filter(Objects::nonNull).toList();
        return List.of(
                new Fact("Identificador", profile.getProfileId() == null ? NONE : profile.getProfileId()),
                new Fact("KP", kp.isEmpty() ? NONE : kp),
                new Fact("Via", profile.getTrackId() == null ? NONE : catalog.trackName(profile.getTrackId())),
                new Fact("Orden en la via", profile.getOrderInTrack() == null ? NONE : String.valueOf(profile.getOrderInTrack())),
                new Fact("Estado", entry(profile.getProfileStatus())),
                new Fact("Tipo de poste", entry(profile.getPoleType())),
                new Fact("Tipo de soporte", entry(profile.getSupportType())),
                new Fact("Cimentacion", entry(profile.getFoundation())),
                new Fact("Cimentacion de anclaje", entry(profile.getAnchorageFoundation())),
                new Fact("Portico", entry(profile.getPortal())),
                new Fact("Soporte de retorno", entry(profile.getReturnSupport())),
                new Fact("Configuracion de montaje", entry(profile.getAssemblyConfiguration())),
                new Fact("Seccionamientos", entries(profile.getSectionings())),
                new Fact("Anclajes", entries(profile.getAnchorages())),
                new Fact("Aparatos de seccionamiento y alimentacion", entries(profile.getSectioningFeedings())),
                new Fact("Seccionadores en el poste", disconnectors.isEmpty() ? "Ninguno" : String.join(", ", disconnectors)),
                new Fact("Coordenadas", coordinates(profile)));
    }

    /** «41.160812, -8.628512»: la latitud y la longitud del poste con seis decimales; sin las dos, la raya. */
    public static String coordinates(ProfileDto profile) {
        if (profile.getLatitude() == null || profile.getLongitude() == null) {
            return NONE;
        }
        return profile.getLatitude().setScale(6, RoundingMode.HALF_UP).toPlainString() + ", "
                + profile.getLongitude().setScale(6, RoundingMode.HALF_UP).toPlainString();
    }

    /** Las medidas del perfil, con sus unidades. */
    public static List<Fact> measures(ProfileDto profile) {
        return List.of(
                new Fact("Vano hasta el siguiente", measure(profile.getSpan(), "m")),
                new Fact("Distancia del eje de la via al poste", measure(profile.getPoleGaugeLocation(), "mm")),
                new Fact("Desnivel del carril a la base del soporte", measure(profile.getRailPoleDistance(), "mm")),
                new Fact("Altura del soporte de la mensula", measure(profile.getHeightCantileverSupport(), "mm")));
    }

    /** Una fila por mensula (tres como mucho): su numero, su tipo, sus medidas y su brazo. */
    public static List<List<String>> cantileverRows(ProfileDto profile) {
        List<CantileverDto> cantilevers = profile.getCantilevers() == null ? List.of() : profile.getCantilevers();
        List<List<String>> rows = new ArrayList<>();
        for (int i = 0; i < Math.min(3, cantilevers.size()); i++) {
            CantileverDto cantilever = cantilevers.get(i);
            rows.add(List.of(String.valueOf(i + 1), entry(cantilever.getCantileverType()), measure(cantilever.getCwHeight(), "m"),
                    measure(cantilever.getCatenaryHeight(), "m"), measure(cantilever.getCwElevation(), "m"),
                    measure(cantilever.getWindDeflection(), "m"), measure(cantilever.getStagger(), "cm"),
                    measure(cantilever.getArmAngle(), "°"), steadyArm(cantilever.getSteadyArm())));
        }
        return rows;
    }

    private static String steadyArm(SteadyArmDto arm) {
        if (arm == null) {
            return "Sin brazo";
        }
        List<String> parts = new ArrayList<>();
        if (arm.getSteadyArmType() != null && arm.getSteadyArmType().code() != null) {
            parts.add(arm.getSteadyArmType().code());
        }
        if (arm.getLength() != null) {
            parts.add(arm.getLength() + " mm");
        }
        return parts.isEmpty() ? "Si" : String.join(" · ", parts);
    }
}
