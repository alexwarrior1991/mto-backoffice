package com.alejandro.mtobackoffice.ui.jobs;

import java.util.Locale;

/** Lo que se puede republicar: el parametro {@code entity} del servicio, su etiqueta y por que se acota. */
public enum RepublishTarget {

    PROFILE("profile", "Perfiles", Scope.TRACK),
    DISCONNECTOR("disconnector", "Seccionadores", Scope.STATION),
    SECTION_INSULATOR("section-insulator", "Aisladores de seccion", Scope.STATION),
    TRACK_ACCESS_POINT("track-access-point", "Puntos de acceso a via", Scope.TRACK),
    EXECUTION_PACKAGE("execution-package", "Paquetes de ejecucion", Scope.NONE),
    STATION("station", "Estaciones", Scope.NONE),
    TRACK("track", "Vias", Scope.NONE),
    /** Todos, enteros. */
    ALL("all", "Todo", Scope.NONE);

    private enum Scope {
        NONE,
        TRACK,
        STATION
    }

    private final String entity;
    private final String label;
    private final Scope scope;

    RepublishTarget(String entity, String label, Scope scope) {
        this.entity = entity;
        this.label = label;
        this.scope = scope;
    }

    public String entity() {
        return entity;
    }

    public String label() {
        return label;
    }

    boolean isScopedByTrack() {
        return scope == Scope.TRACK;
    }

    boolean isScopedByStation() {
        return scope == Scope.STATION;
    }

    /** Como se llama su trabajo en la lista. */
    String jobLabel() {
        return "Republicado de " + label.toLowerCase(Locale.ROOT);
    }
}
