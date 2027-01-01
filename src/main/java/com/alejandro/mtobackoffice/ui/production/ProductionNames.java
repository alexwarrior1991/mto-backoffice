package com.alejandro.mtobackoffice.ui.production;

import com.alejandro.mtobackoffice.client.error.BackofficeApiException;
import com.alejandro.mtobackoffice.client.stock.WarehouseClient;
import com.alejandro.mtobackoffice.configuration.security.SecurityRoles;
import com.alejandro.mtobackoffice.configuration.security.StockRoles;
import com.alejandro.mtobackoffice.ui.master.RefItem;
import com.alejandro.mtobackoffice.ui.master.ReferenceCatalog;
import com.vaadin.flow.spring.security.AuthenticationContext;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * Los nombres de lo que mto-production solo guarda como id: las vias y los paquetes de ejecucion de
 * mto-configuration, pedidos a su servicio con el token de la persona una vez por pantalla
 * ({@link ReferenceCatalog}), como {@code ResourcesNames}. Sin {@code config-read} no se llama (responderia
 * 403): se pinta {@code #id} y los desplegables quedan vacios.
 */
public final class ProductionNames {

    private final ReferenceCatalog configuration;
    /** Sin {@code stock-read} no se llama a mto-stock: el almacen de una linea de material se pinta como su id. */
    private final WarehouseClient warehouses;
    private final Map<UUID, String> warehouseNames = new HashMap<>();

    private ProductionNames(ReferenceCatalog configuration, WarehouseClient warehouses) {
        this.configuration = configuration;
        this.warehouses = warehouses;
    }

    public static ProductionNames of(ProductionClients clients, AuthenticationContext authentication) {
        return new ProductionNames(authentication.hasRole(SecurityRoles.CONFIG_READ)
                ? new ReferenceCatalog(clients.packages(), clients.stations(), clients.tracks(), clients.companies())
                : null, authentication.hasRole(StockRoles.STOCK_READ) ? clients.warehouses() : null);
    }

    /** Los maestros de mto-configuration, para quien los nombra a su manera (el panel); vacio sin {@code config-read}. */
    public Optional<ReferenceCatalog> configuration() {
        return Optional.ofNullable(configuration);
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

    /** Las estaciones: las de un paquete si se dice, o todas; vacio sin {@code config-read}. */
    public List<RefItem> stations(Long packageId) {
        if (configuration == null) {
            return List.of();
        }
        return packageId == null ? configuration.stations() : configuration.stationsIn(packageId);
    }

    /** Una estacion para un desplegable: con su nombre, o con el id si no se sabe nombrar. */
    public RefItem stationRef(Long id) {
        if (id == null) {
            return null;
        }
        return configuration == null ? new RefItem(id, idOf(id)) : configuration.stationRef(id).orElse(new RefItem(id, idOf(id)));
    }

    /** Las vias: las de un paquete si se dice, o todas; vacio sin {@code config-read}. */
    public List<RefItem> tracks(Long packageId) {
        if (configuration == null) {
            return List.of();
        }
        return packageId == null ? configuration.tracks() : configuration.tracksIn(packageId);
    }

    /** El almacen de una linea de material, pedido a mto-stock una vez por pantalla; sin poder leerlo, su id corto. */
    public String warehouseName(UUID id) {
        if (id == null) {
            return "";
        }
        String fallback = "#" + id.toString().substring(0, 8);
        if (warehouses == null) {
            return fallback;
        }
        return warehouseNames.computeIfAbsent(id, key -> {
            try {
                return warehouses.findById(key).summary().label();
            } catch (BackofficeApiException unreadable) {
                return fallback;
            }
        });
    }

    private static String idOf(Long id) {
        return id == null ? "" : "#" + id;
    }
}
