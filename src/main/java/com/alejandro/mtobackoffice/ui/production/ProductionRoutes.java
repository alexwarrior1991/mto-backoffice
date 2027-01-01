package com.alejandro.mtobackoffice.ui.production;

/**
 * Las rutas del modulo de produccion (el avance de la obra y los partes diarios de mto-production), las
 * mismas que en mto-frontend: mto-notification enlaza a ellas en sus avisos. La ruta que es el propio
 * prefijo ({@code produccion}, el avance) es el nodo del grupo en el menu.
 */
public final class ProductionRoutes {

    public static final String PREFIX = "produccion";
    /** El panel de la obra; el paquete, la via y el periodo viajan en la query. */
    public static final String DASHBOARD = PREFIX + "/panel";
    /** El mapa de produccion; el paquete y la via viajan en la query, como en mto-frontend. */
    public static final String MAP = PREFIX + "/mapa";
    public static final String PACKAGE_PARAMETER = "executionPackageId";
    public static final String TRACK_PARAMETER = "trackId";
    public static final String STATION_PARAMETER = "stationId";
    /** {@code align=kp}: las vias, alineadas por su KP y a la misma escala. */
    public static final String ALIGN_PARAMETER = "align";
    public static final String ALIGN_BY_KP = "kp";
    /** Marcar avance a mano; el paquete, las vias y el apartado ({@code view}) viajan en la query. */
    public static final String MARK = PREFIX + "/marcar";
    public static final String VIEW_PARAMETER = "view";
    public static final String TRACKS = PREFIX + "/vias";
    public static final String REPORTS = PREFIX + "/partes";
    public static final String WIRE_RUNS = PREFIX + "/cantones";
    public static final String TARGETS = PREFIX + "/planificacion";
    public static final String PERFORMANCE = PREFIX + "/rendimientos";
    public static final String ACTIVITIES = PREFIX + "/actividades";

    private ProductionRoutes() {
    }
}
