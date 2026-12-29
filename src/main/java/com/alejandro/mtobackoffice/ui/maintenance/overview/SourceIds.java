package com.alejandro.mtobackoffice.ui.maintenance.overview;

import com.alejandro.mtobackoffice.client.dto.maintenance.overview.MaintenanceMapDto.Asset;

/** El id de un activo en mto-configuration, con el que se casa con su esquema. */
final class SourceIds {

    private SourceIds() {
    }

    /** Nulo si no es un numero: entonces no es de mto-configuration, y no casa con nada. */
    static Long of(Asset asset) {
        String id = asset.sourceEntityId();
        return id != null && id.matches("\\d{1,18}") ? Long.valueOf(id) : null;
    }
}
