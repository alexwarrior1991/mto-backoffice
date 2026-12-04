package com.alejandro.mtobackoffice.client.dto.production;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Una linea de material de un parte: un material de un almacen de mto-stock, por sus ids, con la copia de su
 * codigo, su nombre y su unidad, y como fue su salida del almacen ({@code stockError}, el motivo si dijo que no).
 */
public record MaterialUsageDto(UUID id, UUID materialId, String materialCode, String materialName, String unitOfMeasure, UUID warehouseId,
                               BigDecimal quantity, String notes, MaterialSyncStatus stockStatus, String stockErrorCode, String stockError,
                               Long version) {

    /** El material como se reconoce: su codigo y su nombre, o lo que haya. */
    public String materialLabel() {
        if (materialCode == null || materialCode.isBlank()) {
            return materialName == null ? "" : materialName;
        }
        return materialName == null || materialName.isBlank() ? materialCode : materialCode + " · " + materialName;
    }

    public boolean isRemovable() {
        return stockStatus != null && stockStatus.isRemovable();
    }

    public boolean isOutstanding() {
        return stockStatus != null && stockStatus.isOutstanding();
    }
}
