package com.alejandro.mtobackoffice.ui.production;

import com.alejandro.mtobackoffice.client.dto.production.MarkingRequest;
import com.alejandro.mtobackoffice.client.dto.production.TrackProgressSummaryDto;
import com.alejandro.mtobackoffice.client.error.BackofficeApiException;
import com.alejandro.mtobackoffice.configuration.security.ProductionRoles;
import com.alejandro.mtobackoffice.ui.MainLayout;
import com.alejandro.mtobackoffice.ui.master.Pickers;
import com.alejandro.mtobackoffice.ui.master.RefItem;
import com.alejandro.mtobackoffice.ui.support.LazyPanel;
import com.alejandro.mtobackoffice.ui.support.RequiresAllRoles;
import com.alejandro.mtobackoffice.ui.support.UiErrors;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.combobox.MultiSelectComboBox;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.tabs.Tab;
import com.vaadin.flow.component.tabs.Tabs;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.AccessDeniedException;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.Menu;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.QueryParameters;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.security.AuthenticationContext;
import com.vaadin.flow.theme.lumo.LumoUtility;
import jakarta.annotation.security.RolesAllowed;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Poner a mano el avance de lo que ya estaba hecho antes de usar la aplicacion, sin parte diario, como en mto-frontend.
 * Se elige el paquete y una, varias o todas sus vias, y se marca de dos formas: por actividad, al 100 %
 * ({@link MarkByActivityPanel}), o uno a uno, tocando postes, mensulas, equipos o cantones sueltos
 * ({@link MarkOneByOnePanel}). Todo lo marcado queda en «Lo marcado» ({@link MarkingHistoryPanel}), con quien y cuando, y
 * se deshace.
 *
 * <p>Es de quien aprueba los partes ({@code production-supervise} y {@code production-write}): aqui no hay nadie detras que
 * lo revise. El paquete, las vias y el apartado viajan en la URL
 * ({@code ?executionPackageId=4&trackId=7,8&view=elements}), para que el enlace lleve a lo mismo en las dos
 * aplicaciones.</p>
 */
@Route(value = ProductionRoutes.MARK, layout = MainLayout.class)
@PageTitle(MarkProgressView.TITLE)
@Menu(title = MarkProgressView.TITLE, order = 79.07, icon = "vaadin:check-square-o")
@RolesAllowed(ProductionRoles.PRODUCTION_SUPERVISE)
@RequiresAllRoles({ProductionRoles.PRODUCTION_READ, ProductionRoles.PRODUCTION_SUPERVISE, ProductionRoles.PRODUCTION_WRITE})
public class MarkProgressView extends VerticalLayout implements BeforeEnterObserver {

    public static final String TITLE = "Marcar avance";
    public static final String HISTORY_TAB = "Lo marcado";

    /** Los apartados, en su orden, con lo que dicen en la URL. */
    enum Section {
        ACTIVITIES("activities", "Por actividad"), ELEMENTS("elements", "Uno a uno"), HISTORY("history", HISTORY_TAB);

        private final String parameter;
        private final String label;

        Section(String parameter, String label) {
            this.parameter = parameter;
            this.label = label;
        }

        static Section of(String value) {
            return Stream.of(values()).filter(section -> section.parameter.equals(value)).findFirst().orElse(ACTIVITIES);
        }
    }

    private final ProductionClients clients;
    private final ProductionNames names;
    private final AuthenticationContext authentication;
    private final ComboBox<RefItem> executionPackage;
    private final MultiSelectComboBox<RefItem> tracks = new MultiSelectComboBox<>("Vias");
    private final TextField notes = new TextField("Nota");
    private final Button refresh = new Button("Actualizar", VaadinIcon.REFRESH.create());
    private final Div content = new Div();
    /** Mientras se ponen los valores que llegaron en la URL, los controles no navegan. */
    private boolean applying;
    private Long packageId;
    private List<Long> trackIds = List.of();
    private Section section = Section.ACTIVITIES;
    /** Sueltas y no un {@code TabSheet}: el suyo se desplaza por su cuenta, y la barra de lo elegido no se quedaria a la vista. */
    private Tabs tabs;
    private List<LazyPanel> panels = List.of();
    /** Los apartados abiertos que otro ha dejado viejos: se releen al volver a ellos. */
    private final Set<LazyPanel> stale = new HashSet<>();

    public MarkProgressView(ProductionClients clients, AuthenticationContext authentication) {
        this.clients = clients;
        this.authentication = authentication;
        this.names = ProductionNames.of(clients, authentication);
        setSizeFull();

        executionPackage = Pickers.reference("Paquete de ejecucion", names.packages());
        executionPackage.setId("mark-package");
        executionPackage.setPlaceholder("Elige un paquete");
        executionPackage.addValueChangeListener(change -> {
            if (!applying) {
                go(change.getValue() == null ? null : change.getValue().id(), List.of(), section);
            }
        });
        tracks.setId("mark-tracks");
        tracks.setItemLabelGenerator(RefItem::label);
        tracks.setPlaceholder("Todas las del paquete");
        tracks.setClearButtonVisible(true);
        tracks.setWidth("min(100%, 28rem)");
        tracks.addValueChangeListener(change -> {
            if (!applying) {
                // En el orden en que estaban, y las nuevas detras.
                List<Long> chosen = change.getValue().stream().map(RefItem::id).toList();
                go(packageId, Stream.concat(trackIds.stream().filter(chosen::contains), chosen.stream()).distinct().toList(), section);
            }
        });
        notes.setId("mark-notes");
        notes.setPlaceholder("Por ejemplo: hecho antes de 2026");
        notes.setMaxLength(MarkingRequest.NOTES_LENGTH);
        notes.setWidth("min(100%, 20rem)");
        refresh.setId("mark-refresh");
        refresh.addClickListener(click -> show(packageId, trackIds, section, true));
        Div toolbar = new Div(executionPackage, tracks, notes, refresh);
        toolbar.addClassName("mto-marks-toolbar");
        content.setId("mark-content");
        content.setWidthFull();
        add(new H2(TITLE), new Span("Para lo que ya estaba hecho antes de usar la aplicacion. Lo que se haga desde ahora se registra en los partes diarios."),
                toolbar, content);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        if (!authentication.hasAllRoles(MarkProgressView.class.getAnnotation(RequiresAllRoles.class).value())) {
            event.rerouteToError(AccessDeniedException.class);
            return;
        }
        QueryParameters query = event.getLocation().getQueryParameters();
        List<Long> packages = idsOf(query.getSingleParameter(ProductionRoutes.PACKAGE_PARAMETER).orElse(null));
        show(packages.size() == 1 ? packages.getFirst() : null, idsOf(query.getSingleParameter(ProductionRoutes.TRACK_PARAMETER).orElse(null)),
                Section.of(query.getSingleParameter(ProductionRoutes.VIEW_PARAMETER).orElse(null)), false);
    }

    /** La query de la pantalla con una via, en el apartado uno a uno: a lo que lleva la tira de una via. */
    static QueryParameters oneByOne(Long packageId, Long trackId) {
        return query(packageId, trackId == null ? List.of() : List.of(trackId), Section.ELEMENTS);
    }

    /** Lo que no se dice no viaja; el primer apartado, tampoco. */
    static QueryParameters query(Long packageId, List<Long> trackIds, Section section) {
        Map<String, String> parameters = new LinkedHashMap<>();
        if (packageId != null) {
            parameters.put(ProductionRoutes.PACKAGE_PARAMETER, String.valueOf(packageId));
        }
        if (!trackIds.isEmpty()) {
            parameters.put(ProductionRoutes.TRACK_PARAMETER, trackIds.stream().map(String::valueOf).collect(Collectors.joining(",")));
        }
        if (section != Section.ACTIVITIES) {
            parameters.put(ProductionRoutes.VIEW_PARAMETER, section.parameter);
        }
        return QueryParameters.simple(parameters);
    }

    private static void go(Long packageId, List<Long> trackIds, Section section) {
        UI.getCurrent().navigate(MarkProgressView.class, query(packageId, trackIds, section));
    }

    /** Los ids de la URL, «7,8»: enteros de hasta 15 cifras (lo que la SPA guarda exacto), sin repetir y en su orden. */
    private static List<Long> idsOf(String value) {
        return value == null ? List.of() : Stream.of(value.split(",")).map(String::trim).filter(part -> part.matches("\\d{1,15}")).map(Long::valueOf)
                .distinct().toList();
    }

    private void show(Long requestedPackage, List<Long> requestedTracks, Section requestedSection, boolean again) {
        boolean sameThing = !again && tabs != null && Objects.equals(packageId, requestedPackage) && trackIds.equals(requestedTracks);
        packageId = requestedPackage;
        trackIds = List.copyOf(requestedTracks);
        section = requestedSection;
        if (!sameThing) {
            rebuild();
        }
        if (tabs != null) {
            open();
        }
    }

    private void rebuild() {
        content.removeAll();
        tabs = null;
        panels = List.of();
        stale.clear();
        List<TrackProgressSummaryDto> rows = List.of();
        if (packageId != null) {
            try {
                rows = clients.progress().byTrack(packageId);
            } catch (BackofficeApiException failure) {
                UiErrors.show(failure);
            }
        }
        paintFilters(rows);
        if (packageId == null) {
            Span choose = new Span("Elige el paquete de ejecucion de lo que quieres marcar.");
            choose.setId("mark-choose");
            content.add(choose);
            return;
        }
        MarkingScope scope = new MarkingScope(clients, names, packageId, trackIds, rows.stream().map(TrackProgressSummaryDto::trackId).toList(),
                notes::getValue, this::changedBy);
        MarkOneByOnePanel oneByOne = new MarkOneByOnePanel(scope);
        MarkByActivityPanel byActivity = new MarkByActivityPanel(scope, activity -> {
            oneByOne.pick(Marks.Kind.of(activity.scope()), activity.code());
            go(packageId, trackIds, Section.ELEMENTS);
        });
        panels = List.of(byActivity, oneByOne, new MarkingHistoryPanel(scope));
        tabs = new Tabs();
        tabs.setId("mark-tabs");
        tabs.setWidthFull();
        content.add(tabs);
        for (Section each : Section.values()) {
            Tab tab = new Tab(each.label);
            tab.setId("mark-tab-" + each.parameter);
            tabs.add(tab);
            LazyPanel panel = panels.get(each.ordinal());
            panel.getElement().setAttribute("role", "tabpanel").setAttribute("aria-labelledby", "mark-tab-" + each.parameter);
            panel.addClassName(LumoUtility.Padding.Top.SMALL);
            content.add(panel);
        }
        tabs.setSelectedIndex(section.ordinal());
        // El apartado tambien viaja en la URL.
        tabs.addSelectedChangeListener(change -> {
            Section chosen = Section.values()[tabs.getSelectedIndex()];
            if (chosen != section) {
                go(packageId, trackIds, chosen);
            }
        });
    }

    private void paintFilters(List<TrackProgressSummaryDto> rows) {
        List<RefItem> options = new ArrayList<>(rows.stream().map(row -> new RefItem(row.trackId(),
                ProductionFormats.join(names.trackName(row.trackId()), ProductionFormats.percent(row.ratio())))).toList());
        trackIds.stream().filter(id -> options.stream().noneMatch(option -> id.equals(option.id())))
                .forEach(id -> options.add(new RefItem(id, names.trackName(id))));
        applying = true;
        try {
            executionPackage.setValue(names.packageRef(packageId));
            tracks.setItems(options);
            tracks.setValue(options.stream().filter(option -> trackIds.contains(option.id())).collect(Collectors.toCollection(LinkedHashSet::new)));
            tracks.setEnabled(packageId != null);
            refresh.setEnabled(packageId != null);
        } finally {
            applying = false;
        }
    }

    /** Abre el apartado pedido, que lee lo suyo la primera vez o si otro lo ha dejado viejo. */
    private void open() {
        tabs.setSelectedIndex(section.ordinal());
        LazyPanel panel = panels.get(section.ordinal());
        panels.forEach(each -> each.setVisible(each == panel));
        if (stale.remove(panel)) {
            panel.reloadIfLoaded();
        }
        panel.ensureLoaded();
    }

    private void changedBy(Object source) {
        panels.stream().filter(panel -> panel != source).forEach(stale::add);
    }
}
