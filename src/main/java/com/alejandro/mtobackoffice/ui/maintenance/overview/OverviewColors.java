package com.alejandro.mtobackoffice.ui.maintenance.overview;

import com.alejandro.mtobackoffice.client.dto.maintenance.DefectSeverity;
import com.alejandro.mtobackoffice.client.dto.maintenance.overview.CheckState;
import com.alejandro.mtobackoffice.client.dto.maintenance.overview.DefectAge;

/**
 * Los colores del panel y del mapa de mantenimiento, los mismos que los de sus informes ({@code ReportTone} de
 * mto-maintenance) y los de mto-frontend ({@code overviewColors.js}): un cambio aqui se lleva a los tres. Nunca van solos:
 * cada uno lleva su nombre o su cifra al lado, y un texto no lleva nunca el color de un dato.
 */
final class OverviewColors {

    static final String DETECTED = "#9aaaa1";
    static final String RESOLVED = "#17804a";
    /** Lo que llega con un valor que esta aplicacion no conoce. */
    static final String UNKNOWN = "#adb5bd";

    private OverviewColors() {
    }

    static String of(CheckState state) {
        return switch (state) {
            case CHECKED -> "#17804a";
            case IN_PROGRESS -> "#80cf9e";
            case PENDING -> "#c5cfc9";
            case null, default -> UNKNOWN;
        };
    }

    static String of(DefectSeverity severity) {
        return switch (severity) {
            case CRITICAL -> "#93164a";
            case HIGH -> "#e2510f";
            case MEDIUM -> "#e8a400";
            case LOW -> "#3b82c4";
            case null, default -> UNKNOWN;
        };
    }

    /** Lo que se lee encima de una gravedad: el ambar no admite letra blanca. */
    static String inkOn(DefectSeverity severity) {
        return severity == DefectSeverity.MEDIUM ? "#2f2300" : "#ffffff";
    }

    static String of(DefectAge age) {
        return switch (age) {
            case UNDER_ONE_WEEK -> "#f6c3a6";
            case UNDER_ONE_MONTH -> "#f09a6c";
            case UNDER_THREE_MONTHS -> "#e2510f";
            case OVER_THREE_MONTHS -> "#a83605";
            case null, default -> UNKNOWN;
        };
    }
}
