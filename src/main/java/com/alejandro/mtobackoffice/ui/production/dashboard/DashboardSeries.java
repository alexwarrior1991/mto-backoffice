package com.alejandro.mtobackoffice.ui.production.dashboard;

import com.alejandro.mtobackoffice.client.dto.production.ActivitySituation;
import com.alejandro.mtobackoffice.ui.dashboard.chart.Series;

/**
 * Las partes de las graficas del panel de produccion, con su nombre y su color: los de sus informes ({@code ReportTone} de
 * mto-production) y los de mto-frontend ({@code dashboardColors.js}). Un cambio aqui se lleva a los tres. Un color nunca va solo,
 * y un texto no lleva nunca el de un dato.
 */
final class DashboardSeries {

    private static final String GREEN = "#17804a";
    private static final String ORANGE = "#e2510f";
    private static final String LIGHT_GREY = "#c5cfc9";
    private static final String DARK_GREY = "#7b8a82";

    static final Series DONE = new Series("Hecho", GREEN);
    static final Series PLANNED = new Series("Previsto", "#9aaaa1");
    /** Lo que falta: el fondo de la barra. */
    static final Series PENDING = new Series("Pendiente", "#e3eae6");
    /** La marca de lo que deberia llevar. */
    static final Series EXPECTED = new Series("Previsto", "#263238");
    static final Series DELAY = new Series("Retraso", ORANGE);

    /** Las dos lineas de la curva; la de lo previsto, mas oscura que su barra, para que se lea. */
    static final Series ACTUAL_LINE = new Series("Real", GREEN);
    static final Series PLANNED_LINE = new Series("Previsto", DARK_GREY);

    static final Series APPROVED = new Series("Aprobados", GREEN);
    static final Series SUBMITTED = new Series("Por aprobar", "#e8a400");
    static final Series DRAFT = new Series("En borrador", LIGHT_GREY);

    static final Series HOURS = new Series("Horas", GREEN);

    private DashboardSeries() {
    }

    static Series of(ActivitySituation situation) {
        return new Series(situation.label(), switch (situation) {
            case FINISHED -> GREEN;
            case AHEAD -> "#80cf9e";
            case ON_TRACK -> "#3b82c4";
            case BEHIND -> ORANGE;
            case NOT_DUE -> LIGHT_GREY;
            case UNPLANNED -> DARK_GREY;
            case UNKNOWN -> "#adb5bd";
        });
    }
}
