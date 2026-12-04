package com.alejandro.mtobackoffice.ui.production;

import com.alejandro.mtobackoffice.configuration.security.SecurityRoles;
import com.alejandro.mtobackoffice.ui.master.RefItem;
import com.alejandro.mtobackoffice.ui.master.ReferenceCatalog;
import com.vaadin.flow.spring.security.AuthenticationContext;

import java.util.List;

/**
 * Los nombres de lo que mto-production solo guarda como id: las vias y los paquetes de ejecucion de
 * mto-configuration, pedidos a su servicio con el token de la persona una vez por pantalla
 * ({@link ReferenceCatalog}), como {@code ResourcesNames}. Sin {@code config-read} no se llama (responderia
 * 403): se pinta {@code #id} y los desplegables quedan vacios.
 */
public final class ProductionNames {

    private final ReferenceCatalog configuration;

    private ProductionNames(ReferenceCatalog configuration) {
        this.configuration = configuration;
    }

    public static ProductionNames of(ProductionClients clients, AuthenticationContext authentication) {
        return new ProductionNames(authentication.hasRole(SecurityRoles.CONFIG_READ)
                ? new ReferenceCatalog(clients.packages(), clients.stations(), clients.tracks(), clients.companies())
                : null);
    }

    public String packageName(Long id) {
        return configuration == null ? idOf(id) : configuration.packageName(id);
    }

    public String trackName(Long id) {
        return configuration == null ? idOf(id) : configuration.trackName(id);
    }

    /** Para un desplegable; vacio sin {@code config-read}. */
    public List<RefItem> packages() {
        return configuration == null ? List.of() : configuration.packages();
    }

    /** Un paquete para un desplegable: con su nombre, o con el id si no se sabe nombrar. */
    public RefItem packageRef(Long id) {
        if (id == null) {
            return null;
        }
        return configuration == null ? new RefItem(id, idOf(id)) : configuration.packageRef(id).orElse(new RefItem(id, idOf(id)));
    }

    /** Las vias: las de un paquete si se dice, o todas; vacio sin {@code config-read}. */
    public List<RefItem> tracks(Long packageId) {
        if (configuration == null) {
            return List.of();
        }
        return packageId == null ? configuration.tracks() : configuration.tracksIn(packageId);
    }

    private static String idOf(Long id) {
        return id == null ? "" : "#" + id;
    }
}
