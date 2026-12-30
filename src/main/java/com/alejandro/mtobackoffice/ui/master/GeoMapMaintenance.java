package com.alejandro.mtobackoffice.ui.master;

import com.alejandro.mtobackoffice.client.dto.maintenance.overview.MaintenanceMapDto;

import java.util.Map;

/**
 * El mantenimiento que se pinta sobre un {@link GeoMap}: lo que respondio mto-maintenance, tal cual, y como se dice. Los
 * colores y los nombres los pone quien lo pinta; el nucleo ({@code geoMapMaintenance.js}) solo los reparte.
 *
 * @param states     por estado de la revision, su nombre y su color, en el orden de la leyenda
 * @param severities por gravedad, de la mas grave a la mas leve
 * @param kinds      el nombre de cada tipo de activo
 * @param defectPath la ruta de la ficha de un defecto, a la que solo le falta su id
 * @param texts      los textos del nucleo ({@code GEO_MAINTENANCE_TEXTS}), sin tildes
 * @param dayText    «dia», y {@code daysText}, «dias»
 */
public record GeoMapMaintenance(MaintenanceMapDto map, Map<String, GeoMap.State> states, Map<String, Severity> severities,
                                Map<String, String> kinds, String defectPath, Map<String, String> texts, String dayText, String daysText) {

    /** Una gravedad: su nombre, su color y el del texto que va encima. */
    public record Severity(String label, String color, String ink) {
    }
}
