package com.alejandro.mtobackoffice.ui.production;

/**
 * Las rutas del modulo de produccion (el avance de la obra y los partes diarios de mto-production), las
 * mismas que en mto-frontend: mto-notification enlaza a ellas en sus avisos. La ruta que es el propio
 * prefijo ({@code produccion}, el panel de avance) es el nodo del grupo en el menu.
 */
public final class ProductionRoutes {

    public static final String PREFIX = "produccion";
    public static final String TRACKS = PREFIX + "/vias";
    public static final String REPORTS = PREFIX + "/partes";
    public static final String WIRE_RUNS = PREFIX + "/cantones";
    public static final String TARGETS = PREFIX + "/planificacion";
    public static final String PERFORMANCE = PREFIX + "/rendimientos";
    public static final String ACTIVITIES = PREFIX + "/actividades";

    private ProductionRoutes() {
    }
}
