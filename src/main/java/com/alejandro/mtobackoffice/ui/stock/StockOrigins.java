package com.alejandro.mtobackoffice.ui.stock;

import com.alejandro.mtobackoffice.client.dto.stock.OriginDto;
import com.alejandro.mtobackoffice.configuration.security.MaintenanceRoles;
import com.alejandro.mtobackoffice.configuration.security.ProductionRoles;
import com.alejandro.mtobackoffice.ui.maintenance.OrderDetailView;
import com.alejandro.mtobackoffice.ui.production.DailyReportDetailView;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.router.RouterLink;
import com.vaadin.flow.spring.security.AuthenticationContext;

import java.util.UUID;

/**
 * La celda «Origen» de una reserva o de un movimiento: el codigo de la orden de mantenimiento o del parte
 * de produccion del que viene. Con el permiso de leer su ficha ({@code maintenance-read} la de una orden,
 * {@code production-read} la de un parte) es un enlace a ella; sin el, el codigo como texto, porque la
 * ficha no se abriria. Sin origen no se pinta nada, y uno de un tipo que esta aplicacion no conoce (o sin
 * un id que sirva) ensena su codigo, sin enlace: nunca rompe la lista. Como en mto-frontend.
 */
public final class StockOrigins {

    public static final String HEADER = "Origen";
    public static final String COLUMN = "origin";
    public static final String FILTER_HELP = "El codigo entero y exacto (p. ej. MO-000012)";
    public static final String FILTER_PLACEHOLDER = "MO-000012";

    private final boolean readsOrders;
    private final boolean readsReports;

    public StockOrigins(AuthenticationContext authentication) {
        this.readsOrders = authentication.hasRole(MaintenanceRoles.MAINTENANCE_READ);
        this.readsReports = authentication.hasRole(ProductionRoles.PRODUCTION_READ);
    }

    public Component cell(OriginDto origin) {
        String code = code(origin);
        if (code.isEmpty()) {
            return new Span();
        }
        UUID id = origin.uuid();
        if (id != null && origin.type() != null) {
            switch (origin.type()) {
                case MAINTENANCE_ORDER -> {
                    if (readsOrders) {
                        return link(new RouterLink(code, OrderDetailView.class, OrderDetailView.parametersOf(id)), origin);
                    }
                }
                case PRODUCTION_REPORT -> {
                    if (readsReports) {
                        return link(new RouterLink(code, DailyReportDetailView.class, DailyReportDetailView.parametersOf(id)), origin);
                    }
                }
                case UNKNOWN -> {
                    // Un tipo que no se conoce no tiene ficha a la que ir: solo su codigo.
                }
            }
        }
        return new Span(code);
    }

    private static Component link(RouterLink link, OriginDto origin) {
        link.getElement().setAttribute("title", origin.type().label() + " " + origin.label());
        return link;
    }

    /** El codigo del origen, o vacio si no hay. */
    public static String code(OriginDto origin) {
        return origin == null ? "" : origin.label();
    }

    /** Lo que viaja como {@code originCode}: recortado, y en blanco no viaja. */
    public static String filter(String typed) {
        return typed == null || typed.isBlank() ? null : typed.trim();
    }
}
