package com.alejandro.mtobackoffice.ui;

import com.alejandro.mtobackoffice.client.configuration.LovResource;
import com.alejandro.mtobackoffice.client.notification.NotificationClient;
import com.alejandro.mtobackoffice.configuration.security.NotificationRoles;
import com.alejandro.mtobackoffice.configuration.vaadin.FrontendProperties;
import com.alejandro.mtobackoffice.ui.lov.LovCrudView;
import com.alejandro.mtobackoffice.ui.maintenance.MaintenanceRoutes;
import com.alejandro.mtobackoffice.ui.master.MasterView;
import com.alejandro.mtobackoffice.ui.notification.InboxBell;
import com.alejandro.mtobackoffice.ui.notification.NotificationRoutes;
import com.alejandro.mtobackoffice.ui.production.ProductionRoutes;
import com.alejandro.mtobackoffice.ui.resources.ResourcesRoutes;
import com.alejandro.mtobackoffice.ui.stock.StockRoutes;
import com.alejandro.mtobackoffice.ui.support.RequiresAllRoles;
import com.alejandro.mtobackoffice.ui.support.SharedPolling;
import com.alejandro.mtobackoffice.ui.users.UsersView;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.applayout.DrawerToggle;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.AnchorTarget;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.sidenav.SideNav;
import com.vaadin.flow.component.sidenav.SideNavItem;
import com.vaadin.flow.router.AfterNavigationEvent;
import com.vaadin.flow.router.AfterNavigationObserver;
import com.vaadin.flow.router.Location;
import com.vaadin.flow.server.auth.AccessAnnotationChecker;
import com.vaadin.flow.server.menu.MenuConfiguration;
import com.vaadin.flow.server.menu.MenuEntry;
import com.vaadin.flow.spring.security.AuthenticationContext;
import com.vaadin.flow.theme.lumo.LumoUtility;
import jakarta.annotation.security.PermitAll;

import org.springframework.security.core.GrantedAuthority;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Marco de todas las pantallas: barra con la persona, la campana de notificaciones y «Salir», y
 * menu lateral con las vistas anotadas con {@code @Menu} <b>a las que esta persona puede entrar</b>.
 *
 * <p>El filtro del menu es el mismo que aplica el control de navegacion ({@code @RolesAllowed} de
 * cada vista, comprobado por {@link AccessAnnotationChecker}): una pantalla que el servicio
 * respondera con 403 no se ofrece. Es solo cortesia: la guarda real esta en la vista y en el
 * servicio.</p>
 *
 * <p>La campana ({@link InboxBell}) solo la tiene quien puede leer su bandeja
 * ({@code notification-inbox}): cuantas notificaciones tiene sin leer, refrescadas desde el hilo
 * compartido mientras hay una pantalla abierta, y el camino a la bandeja.</p>
 *
 * <p>«Abrir en mto-frontend» lleva a la misma pantalla en la SPA, que tiene las mismas rutas: las dos
 * aplicaciones se usan indistintamente. Sigue a cada navegacion con su query, se abre en otra pestana
 * para no perder lo que haya en esta, y solo sale si {@link FrontendProperties} tiene la direccion.</p>
 *
 * <p>Los permisos pueden cambiar con la pantalla abierta (siguen al access token renovado): el menu y
 * la barra se repintan en la siguiente navegacion si han cambiado.</p>
 *
 * <p>La barra es verde oscuro con la letra blanca y va a todo lo ancho, por encima del menu, como en
 * mto-frontend: su estilo es el de {@code styles.css} (las clases {@code mto-header},
 * {@code mto-brand-mark} y {@code mto-title}).</p>
 *
 * <p>{@code @PermitAll} porque Vaadin comprueba tambien el layout padre: basta con haber entrado,
 * y son las vistas las que piden un rol concreto.</p>
 */
@PermitAll
public class MainLayout extends AppLayout implements AfterNavigationObserver {

    /** El parametro con el que Spring Security marca la vuelta a una peticion guardada (HttpSessionRequestCache). */
    static final String SAVED_REQUEST_PARAMETER = "continue";

    private final AuthenticationContext authenticationContext;
    private final AccessAnnotationChecker accessChecker;
    private final NotificationClient notifications;
    private final SharedPolling polling;
    private final FrontendProperties frontend;
    private Anchor frontendLink;
    private Component header;
    private Component menu;
    private Set<String> paintedFor;

    public MainLayout(AuthenticationContext authenticationContext, AccessAnnotationChecker accessChecker,
                      NotificationClient notifications, SharedPolling polling, FrontendProperties frontend) {
        this.authenticationContext = authenticationContext;
        this.accessChecker = accessChecker;
        this.notifications = notifications;
        this.polling = polling;
        this.frontend = frontend;
        // La barra va a todo lo ancho, por encima del menu, como en mto-frontend.
        setPrimarySection(Section.NAVBAR);
        paint();
    }

    /** La barra y el menu, para los permisos que la persona tiene ahora. */
    private void paint() {
        if (header != null) {
            remove(header, menu);
            frontendLink = null;
        }
        paintedFor = grantedAuthorities();
        header = header();
        menu = menu();
        addToNavbar(header);
        addToDrawer(menu);
    }

    private Set<String> grantedAuthorities() {
        return authenticationContext.getGrantedAuthorities().stream()
                .map(GrantedAuthority::getAuthority).collect(Collectors.toSet());
    }

    private Component header() {
        H1 title = new H1("MTO Backoffice");
        title.addClassNames(LumoUtility.FontSize.LARGE, LumoUtility.Margin.NONE, "mto-title");
        // La marca: el poste con su catenaria, en blanco sobre la barra verde (styles.css).
        Span mark = new Span();
        mark.addClassName("mto-brand-mark");
        mark.getElement().setAttribute("aria-hidden", "true");

        Span user = new Span(authenticationContext.getPrincipalName().orElse("sin sesion"));
        user.addClassNames(LumoUtility.FontSize.SMALL, LumoUtility.TextColor.SECONDARY);

        Button logout = new Button("Salir", new Icon("vaadin", "sign-out"), event -> authenticationContext.logout());
        logout.addThemeVariants(ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_SMALL);

        HorizontalLayout header = new HorizontalLayout(new DrawerToggle(), mark, title, user);
        frontend.linkTo("").ifPresent(href -> {
            frontendLink = new Anchor(href, "Abrir en mto-frontend");
            frontendLink.setTarget(AnchorTarget.BLANK);
            frontendLink.getElement().setAttribute("rel", "noopener noreferrer");
            frontendLink.addClassNames(LumoUtility.FontSize.SMALL);
            header.add(frontendLink);
        });
        if (authenticationContext.hasRole(NotificationRoles.NOTIFICATION_INBOX)) {
            header.add(new InboxBell(notifications, polling, authenticationContext.getPrincipalName().orElse(null)));
        }
        header.add(logout);
        header.setWidthFull();
        header.setAlignItems(FlexComponent.Alignment.CENTER);
        header.expand(title);
        header.addClassNames(LumoUtility.Padding.Horizontal.MEDIUM, "mto-header");
        return header;
    }

    /**
     * El enlace a la SPA sigue a la pantalla en la que se esta, con su query, menos el "continue" con
     * el que Spring Security vuelve del login a la URL pedida: es suyo, no de la pantalla.
     *
     * <p>El marco vive mientras vive la pestana, y los permisos siguen al access token renovado
     * ({@code LiveAuthorities}): si han cambiado desde que se pinto, el menu y la barra (la campana) se
     * vuelven a pintar en esta navegacion.</p>
     */
    @Override
    public void afterNavigation(AfterNavigationEvent event) {
        if (!paintedFor.equals(grantedAuthorities())) {
            paint();
        }
        if (frontendLink != null) {
            Location location = event.getLocation();
            Location screen = new Location(location.getSegments(), location.getQueryParameters().excluding(SAVED_REQUEST_PARAMETER));
            frontend.linkTo(screen.getPathWithQueryParameters()).ifPresent(frontendLink::setHref);
        }
    }

    /** Un grupo del menu: las vistas cuya ruta empieza por su prefijo cuelgan de el. */
    private record MenuGroup(String label, String icon) {
    }

    /**
     * Prefijo de ruta (primer segmento) → grupo. La lista de usuarios, la de existencias, la de
     * ordenes, la bandeja y el registro de actividad son a la vez el nodo de su grupo.
     */
    private static final Map<String, MenuGroup> GROUPS = Map.of(
            MasterView.ROUTE_PREFIX, new MenuGroup("Infraestructura", "train"),
            UsersView.ROUTE_PREFIX, new MenuGroup("Usuarios", "users"),
            StockRoutes.PREFIX, new MenuGroup("Almacen", "storage"),
            MaintenanceRoutes.PREFIX, new MenuGroup("Mantenimiento", "wrench"),
            ResourcesRoutes.PREFIX, new MenuGroup("Recursos", "group"),
            ProductionRoutes.PREFIX, new MenuGroup("Produccion", "factory"),
            NotificationRoutes.INBOX, new MenuGroup("Notificaciones", "bell"),
            NotificationRoutes.ACTIVITY, new MenuGroup("Actividad", "records"));

    private Component menu() {
        SideNav nav = new SideNav();
        // Las vistas con @Menu cuya ruta empieza por un prefijo conocido cuelgan de su grupo, y asi
        // el menu no se hace una lista plana. Una entrada cuya ruta ES el prefijo (la lista de
        // usuarios, en "usuarios") es el propio nodo del grupo: se navega a ella y de ella cuelgan
        // las demas; si no hay tal entrada, el nodo es solo una etiqueta (Infraestructura).
        List<MenuEntry> entries = visibleMenuEntries();
        Map<String, SideNavItem> groups = new LinkedHashMap<>();
        for (MenuEntry entry : entries) {
            String path = pathOf(entry);
            if (GROUPS.containsKey(path)) {
                groups.put(path, navItem(entry));
            }
        }
        for (MenuEntry entry : entries) {
            String path = pathOf(entry);
            String prefix = path.contains("/") ? path.substring(0, path.indexOf('/')) : path;
            MenuGroup definition = GROUPS.get(prefix);
            if (definition == null) {
                nav.addItem(navItem(entry));
                continue;
            }
            SideNavItem group = groups.get(prefix);
            if (group == null) {
                group = new SideNavItem(definition.label());
                group.setPrefixComponent(new Icon("vaadin", definition.icon()));
                groups.put(prefix, group);
            }
            if (group.getParent().isEmpty()) {
                group.setExpanded(true);
                nav.addItem(group);
            }
            if (!path.equals(prefix)) {
                group.addItem(navItem(entry));
            }
        }
        // Los catalogos son una sola vista con el recurso en la ruta, asi que no pueden anotarse
        // con @Menu: se listan a mano, y solo si la persona puede abrir la vista.
        if (accessChecker.hasAccess(LovCrudView.class)) {
            SideNavItem catalogues = new SideNavItem("Catalogos");
            catalogues.setPrefixComponent(new Icon("vaadin", "list"));
            for (LovResource resource : LovResource.values()) {
                catalogues.addItem(new SideNavItem(resource.title(), LovCrudView.pathOf(resource)));
            }
            nav.addItem(catalogues);
        }
        return nav;
    }

    private static SideNavItem navItem(MenuEntry entry) {
        SideNavItem item = new SideNavItem(entry.title(), entry.path());
        if (entry.icon() != null && entry.icon().contains(":")) {
            String[] icon = entry.icon().split(":", 2);
            item.setPrefixComponent(new Icon(icon[0], icon[1]));
        }
        return item;
    }

    private static String pathOf(MenuEntry entry) {
        return entry.path().startsWith("/") ? entry.path().substring(1) : entry.path();
    }

    /** Las entradas de menu registradas por Vaadin, filtradas por lo que esta persona puede abrir. */
    List<MenuEntry> visibleMenuEntries() {
        return MenuConfiguration.getMenuEntries().stream()
                .filter(entry -> entry.menuClass() == null || accessChecker.hasAccess(entry.menuClass()) && hasAllRolesOf(entry.menuClass()))
                .toList();
    }

    /** Una vista que pide varios permisos a la vez no se ofrece con uno solo. */
    private boolean hasAllRolesOf(Class<?> view) {
        RequiresAllRoles required = view.getAnnotation(RequiresAllRoles.class);
        return required == null || authenticationContext.hasAllRoles(required.value());
    }
}
